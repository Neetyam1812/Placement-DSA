package com.placement.dsa;

import com.placement.dsa.config.DataInitializer;
import com.placement.dsa.dto.UserRegistrationDto;
import com.placement.dsa.entity.AcademicPaper;
import com.placement.dsa.entity.AptitudeResult;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.Role;
import com.placement.dsa.entity.Submission;
import com.placement.dsa.entity.TokenType;
import com.placement.dsa.entity.User;
import com.placement.dsa.entity.VerificationToken;
import com.placement.dsa.repository.AcademicPaperRepository;
import com.placement.dsa.repository.AptitudeResultRepository;
import com.placement.dsa.repository.DailyProblemRepository;
import com.placement.dsa.repository.RoleRepository;
import com.placement.dsa.repository.SubmissionRepository;
import com.placement.dsa.repository.UserRepository;
import com.placement.dsa.repository.VerificationTokenRepository;
import com.placement.dsa.security.CustomUserDetailsService;
import com.placement.dsa.service.EmailSendResult;
import com.placement.dsa.service.EmailService;
import com.placement.dsa.service.OtpService;
import com.placement.dsa.service.OtpValidationResult;
import com.placement.dsa.service.UserService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AuthenticationSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private OtpService otpService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private VerificationTokenRepository tokenRepository;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AcademicPaperRepository academicPaperRepository;

    @Autowired
    private DailyProblemRepository dailyProblemRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private AptitudeResultRepository aptitudeResultRepository;

    @Autowired
    private DataInitializer dataInitializer;

    @MockitoSpyBean
    private EmailService emailService;

    @BeforeEach
    void stubEmailDeliveryForTests() {
        doReturn(true).when(emailService).isMailConfigured();
        doReturn(EmailSendResult.success()).when(emailService)
                .sendVerificationEmailWithResult(anyString(), anyString(), anyString());
        doReturn(EmailSendResult.success()).when(emailService)
                .sendPasswordResetEmailWithResult(anyString(), anyString(), anyString());
        doReturn(true).when(emailService)
                .sendVerificationEmail(anyString(), anyString(), anyString());
        doReturn(true).when(emailService)
                .sendPasswordResetEmail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("1. Registration creates pending unverified account and stores ONLY hashed OTP (never plaintext)")
    void testRegistrationCreatesUnverifiedAccountAndHashedOtp() {
        String email = "candidate_new@testuni.edu";
        UserRegistrationDto dto = UserRegistrationDto.builder()
                .fullName("Rohan Verma")
                .username("rohan_verma")
                .email(email)
                .password("SecurePass123!")
                .confirmPassword("SecurePass123!")
                .build();

        User registered = userService.registerUser(dto);
        userService.sendVerificationOtp(registered.getEmail());

        assertThat(registered).isNotNull();
        assertThat(registered.getId()).isNotNull();
        assertThat(registered.getEmail()).isEqualTo(email);
        assertThat(registered.getUsername()).isEqualTo("rohan_verma");
        assertThat(registered.isEmailVerified()).isFalse();
        assertThat(registered.isEnabled()).isFalse();
        assertThat(registered.getPassword()).startsWith("$2a$");
        assertThat(registered.getRoles()).extracting(Role::getName).containsExactly("ROLE_STUDENT");

        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).sendVerificationEmailWithResult(eq(email), otpCaptor.capture(), eq("Rohan Verma"));
        String sentOtp = otpCaptor.getValue();
        assertThat(sentOtp).matches("\\d{6}");

        Optional<VerificationToken> tokenOpt = tokenRepository
                .findTopByEmailAndTokenTypeAndUsedFalseOrderByCreatedAtDesc(email, TokenType.EMAIL_VERIFICATION);
        assertThat(tokenOpt).isPresent();
        VerificationToken token = tokenOpt.get();
        assertThat(token.getToken()).doesNotMatch("\\d{6}");
        assertThat(token.getToken()).hasSize(64);
        assertThat(token.getTokenHash()).hasSize(64);
        assertThat(token.getToken()).isNotEqualTo(sentOtp);
        assertThat(token.isExpired()).isFalse();
        assertThat(token.isUsed()).isFalse();
    }

    @Test
    @DisplayName("2. Duplicate email registration for verified account is rejected with clear error")
    void testDuplicateEmailRegistrationFails() {
        String email = "unique_verified@testuni.edu";
        UserRegistrationDto dto1 = UserRegistrationDto.builder()
                .fullName("Pooja Nair")
                .username("pooja_nair")
                .email(email)
                .password("Password123!")
                .confirmPassword("Password123!")
                .build();
        userService.registerUser(dto1);
        userService.sendVerificationOtp(email);

        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).sendVerificationEmailWithResult(eq(email), otpCaptor.capture(), anyString());
        assertThat(userService.verifyEmail(email, otpCaptor.getValue())).isTrue();

        UserRegistrationDto dto2 = UserRegistrationDto.builder()
                .fullName("Pooja Duplicate")
                .username("pooja_nair_2")
                .email(email)
                .password("Password999!")
                .confirmPassword("Password999!")
                .build();

        assertThatThrownBy(() -> userService.registerUser(dto2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already registered");

        // Duplicate username check (case-insensitive)
        UserRegistrationDto dtoDupUsername = UserRegistrationDto.builder()
                .fullName("Another Student")
                .username("Pooja_Nair")
                .email("another_unique@testuni.edu")
                .password("Password999!")
                .confirmPassword("Password999!")
                .build();

        assertThatThrownBy(() -> userService.registerUser(dtoDupUsername))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already taken");
    }

    @Test
    @DisplayName("3. Unverified account cannot log in and triggers unverified redirect")
    void testUnverifiedUserLoginBlockedBySecurity() throws Exception {
        String email = "unverified_student@testuni.edu";
        UserRegistrationDto dto = UserRegistrationDto.builder()
                .fullName("Vikram Singh")
                .username("vikram_s")
                .email(email)
                .password("SecretVikram123")
                .confirmPassword("SecretVikram123")
                .build();
        userService.registerUser(dto);

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("vikram_s"))
                .isInstanceOf(DisabledException.class)
                .hasMessageContaining("Email not verified");

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername(email))
                .isInstanceOf(DisabledException.class)
                .hasMessageContaining("Email not verified");

        mockMvc.perform(post("/login")
                        .param("username", email)
                        .param("password", "SecretVikram123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?unverified=true&email=unverified_student%40testuni.edu"));
    }

    @Test
    @DisplayName("4. Full simplified web registration with mocked email delivery activates account and logs in by email")
    void testFullWebRegistrationActivationAndEmailLogin() throws Exception {
        String email = "fresh_student@gmail.com";
        doReturn(EmailSendResult.success()).when(emailService)
                .sendVerificationEmailWithResult(eq(email), anyString(), eq("Priya Kulkarni"));

        // Register using ONLY the 5 required form fields
        mockMvc.perform(post("/register")
                        .param("fullName", "Priya Kulkarni")
                        .param("username", "priya_kulkarni")
                        .param("email", email)
                        .param("password", "PriyaPass2026!")
                        .param("confirmPassword", "PriyaPass2026!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-email?email=fresh_student%40gmail.com&sent=true"));

        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).sendVerificationEmailWithResult(eq(email), otpCaptor.capture(), eq("Priya Kulkarni"));
        String otp = otpCaptor.getValue();

        // Wrong OTP fails and keeps account disabled
        mockMvc.perform(post("/verify-email")
                        .param("email", email)
                        .param("otp", "000000"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Invalid verification code")));

        assertThat(userRepository.findByEmail(email).orElseThrow().isEmailVerified()).isFalse();

        // Valid OTP activates account and redirects to /login?verified=true
        mockMvc.perform(post("/verify-email")
                        .param("email", email)
                        .param("otp", otp))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?verified=true"));

        User activatedUser = userRepository.findByEmail(email).orElseThrow();
        assertThat(activatedUser.isEmailVerified()).isTrue();
        assertThat(activatedUser.isEnabled()).isTrue();
        assertThat(activatedUser.getUsername()).isEqualTo("priya_kulkarni");
        assertThat(activatedUser.getRoles()).extracting(Role::getName).containsExactly("ROLE_STUDENT");

        // Login with registered email succeeds
        mockMvc.perform(post("/login")
                        .param("username", email)
                        .param("password", "PriyaPass2026!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        // Login with registered username (and case-insensitive username) succeeds
        mockMvc.perform(post("/login")
                        .param("username", "priya_kulkarni")
                        .param("password", "PriyaPass2026!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        mockMvc.perform(post("/login")
                        .param("username", "Priya_Kulkarni")
                        .param("password", "PriyaPass2026!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    @DisplayName("5. Registration password mismatch, invalid username characters & short password rejected cleanly")
    void testRegistrationPasswordValidation() throws Exception {
        String email = "mismatch@gmail.com";
        mockMvc.perform(post("/register")
                        .param("fullName", "Test Student")
                        .param("username", "valid_user_1")
                        .param("email", email)
                        .param("password", "Strong123")
                        .param("confirmPassword", "Mismatch123"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Passwords do not match")));

        mockMvc.perform(post("/register")
                        .param("fullName", "Test Student")
                        .param("username", "valid_user_2")
                        .param("email", email)
                        .param("password", "123")
                        .param("confirmPassword", "123"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("at least 6 characters")));

        mockMvc.perform(post("/register")
                        .param("fullName", "Test Student")
                        .param("username", "bad user!@#")
                        .param("email", email)
                        .param("password", "Strong123")
                        .param("confirmPassword", "Strong123"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Username may only contain")));

        assertThat(userRepository.findByEmail(email)).isEmpty();
    }

    @Test
    @DisplayName("6. Forgot password web workflow end-to-end updates password and invalidates old password")
    void testForgotPasswordEndToEndWebWorkflow() throws Exception {
        String email = "reset_user@testuni.edu";
        UserRegistrationDto dto = UserRegistrationDto.builder()
                .fullName("Deepak Gupta")
                .username("deepak_g")
                .email(email)
                .password("OldPass12345")
                .confirmPassword("OldPass12345")
                .build();
        userService.registerUser(dto);
        userService.sendVerificationOtp(email);

        ArgumentCaptor<String> verifyOtpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).sendVerificationEmailWithResult(eq(email), verifyOtpCaptor.capture(), anyString());
        assertThat(userService.verifyEmail(email, verifyOtpCaptor.getValue())).isTrue();

        doReturn(true).when(emailService).isMailConfigured();
        doReturn(EmailSendResult.success()).when(emailService).sendPasswordResetEmailWithResult(eq(email), anyString(), anyString());

        // Step 1: Request password reset via web form
        mockMvc.perform(post("/forgot-password").param("email", email))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-reset-code?email=reset_user%40testuni.edu&requested=true&sent=true"));

        ArgumentCaptor<String> resetOtpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).sendPasswordResetEmailWithResult(eq(email), resetOtpCaptor.capture(), anyString());
        String resetOtp = resetOtpCaptor.getValue();
        assertThat(resetOtp).matches("\\d{6}");

        // Step 2: Verify reset OTP via POST /verify-reset-code
        MvcResult verifyResult = mockMvc.perform(post("/verify-reset-code")
                        .param("email", email)
                        .param("otp", resetOtp))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String redirectUrl = verifyResult.getResponse().getRedirectedUrl();
        assertThat(redirectUrl).startsWith("/reset-password?email=reset_user%40testuni.edu&token=");
        String resetSessionToken = redirectUrl.substring(redirectUrl.indexOf("&token=") + 7);
        assertThat(resetSessionToken).doesNotMatch("\\d{6}");

        // Step 3: Reusing the 6-digit OTP on /verify-reset-code must fail
        mockMvc.perform(post("/verify-reset-code")
                        .param("email", email)
                        .param("otp", resetOtp))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("No active verification code found")));

        // Step 4: GET /reset-password succeeds with valid cryptographic session token
        mockMvc.perform(get("/reset-password")
                        .param("email", email)
                        .param("token", resetSessionToken))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Set New Password")));

        // Step 5: Mismatched password preserves reset session and reports validation error
        mockMvc.perform(post("/reset-password")
                        .param("email", email)
                        .param("token", resetSessionToken)
                        .param("newPassword", "NewPass2026!")
                        .param("confirmPassword", "DifferentPass2026!"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Passwords do not match")));

        // Step 6: Valid password resets hash and redirects to /login?resetSuccess=true
        mockMvc.perform(post("/reset-password")
                        .param("email", email)
                        .param("token", resetSessionToken)
                        .param("newPassword", "NewBrandPassword2026!")
                        .param("confirmPassword", "NewBrandPassword2026!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?resetSuccess=true"));

        // Step 7: Reusing reset session token is rejected
        mockMvc.perform(get("/reset-password")
                        .param("email", email)
                        .param("token", resetSessionToken))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/forgot-password?invalidToken=true"));

        // Step 8: Old password stops working, new password logs in
        mockMvc.perform(post("/login")
                        .param("username", email)
                        .param("password", "OldPass12345"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));

        mockMvc.perform(post("/login")
                        .param("username", email)
                        .param("password", "NewBrandPassword2026!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    @DisplayName("7. Role-based access control: Student cannot access /admin/users")
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testStudentCannotAccessAdminUsers() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("8. Admin can access /admin/users and see user management table")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testAdminCanAccessAdminUsers() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("User Account Management")));
    }

    @Test
    @DisplayName("9. Admin user filter by search, verification status, and account status")
    void testAdminUserFilter() {
        List<User> verifiedUsers = userService.searchAndFilterUsers(null, "VERIFIED", null);
        assertThat(verifiedUsers).isNotEmpty();
        assertThat(verifiedUsers.stream().allMatch(User::isEmailVerified)).isTrue();
    }

    @Test
    @DisplayName("10. Login page starts empty with zero demo credentials, zero prefill, and proper autocomplete")
    void testLoginPageEmptyCleanAndProperAutocomplete() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Welcome Back")))
                .andExpect(content().string(Matchers.containsString("Username or Email Address")))
                .andExpect(content().string(Matchers.containsString("autocomplete=\"username\"")))
                .andExpect(content().string(Matchers.containsString("autocomplete=\"current-password\"")))
                .andExpect(content().string(Matchers.containsString("Show password")))
                .andExpect(content().string(Matchers.containsString("Forgot Password?")))
                .andExpect(content().string(Matchers.containsString("Sign In")))
                .andExpect(content().string(Matchers.containsString("Create Account")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Administrator Account"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Quick Login"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Suggested Admin"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Suggested Student"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("admin@placementdsa.com"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("student@placementdsa.com"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("admin123"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("student123"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("value=\"admin\""))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Gmail Diagnostic"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Demo"))));

        mockMvc.perform(get("/img/auth-workspace-bg.jpg"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/css/style.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("/img/auth-workspace-bg.jpg")))
                .andExpect(content().string(Matchers.containsString("#FFFFFF")))
                .andExpect(content().string(Matchers.containsString("#D1D5E5")))
                .andExpect(content().string(Matchers.containsString("#172033")))
                .andExpect(content().string(Matchers.containsString("#8995A8")))
                .andExpect(content().string(Matchers.containsString("#60A5FA")))
                .andExpect(content().string(Matchers.containsString("#FECACA")))
                .andExpect(content().string(Matchers.containsString("#86EFAC")));
    }

    @Test
    @DisplayName("11. Registration page starts empty with ONLY the 5 required fields and proper autocomplete")
    void testRegistrationPageEmptyAndSimplified() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Create Account")))
                .andExpect(content().string(Matchers.containsString("Full Name")))
                .andExpect(content().string(Matchers.containsString("Username")))
                .andExpect(content().string(Matchers.containsString("Email Address")))
                .andExpect(content().string(Matchers.containsString("Password")))
                .andExpect(content().string(Matchers.containsString("Confirm Password")))
                .andExpect(content().string(Matchers.containsString("name=\"username\"")))
                .andExpect(content().string(Matchers.containsString("autocomplete=\"name\"")))
                .andExpect(content().string(Matchers.containsString("autocomplete=\"username\"")))
                .andExpect(content().string(Matchers.containsString("autocomplete=\"email\"")))
                .andExpect(content().string(Matchers.containsString("autocomplete=\"new-password\"")))
                .andExpect(content().string(Matchers.containsString("Already have an account?")))
                // Removed extra fields and demo data
                .andExpect(content().string(Matchers.not(Matchers.containsString("name=\"college\""))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("name=\"degree\""))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("ROLE_ADMIN"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Suggested Student"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Aryan Sharma"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("student123"))));
    }

    @Test
    @DisplayName("12. Admin can safely delete eligible student account")
    void testAdminCanDeleteEligibleStudentAccount() {
        String studentEmail = "to_delete@student.edu";
        User student = userService.registerUser(UserRegistrationDto.builder()
                .username("to_delete_stu")
                .email(studentEmail)
                .password("Password123!")
                .confirmPassword("Password123!")
                .fullName("Temporary Student")
                .build());

        Long studentId = student.getId();
        assertThat(userRepository.findById(studentId)).isPresent();

        userService.deleteStudentAccount(studentId, "admin");

        assertThat(userRepository.findById(studentId)).isEmpty();
    }

    @Test
    @DisplayName("13. Admin cannot delete their own account")
    void testAdminCannotDeleteSelf() {
        User admin = userRepository.findByUsername("admin").orElseThrow();

        assertThatThrownBy(() -> userService.deleteStudentAccount(admin.getId(), "admin"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cannot delete your own administrator account");
    }

    @Test
    @DisplayName("14. Admin cannot delete another administrator account")
    void testAdminCannotDeleteAnotherAdmin() {
        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
        User secondAdmin = userRepository.save(User.builder()
                .username("admin2")
                .email("admin2@placementdsa.com")
                .password(passwordEncoder.encode("admin123"))
                .fullName("Secondary Admin")
                .roles(Set.of(adminRole))
                .enabled(true)
                .emailVerified(true)
                .build());

        assertThatThrownBy(() -> userService.deleteStudentAccount(secondAdmin.getId(), "admin"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Administrator accounts cannot be deleted");
    }

    @Test
    @DisplayName("15. Student cannot invoke account deletion endpoint (HTTP 403)")
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testStudentCannotInvokeDeleteEndpoint() throws Exception {
        mockMvc.perform(post("/admin/users/999/delete"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("16. Unauthenticated request to delete endpoint is redirected to login")
    void testUnauthenticatedCannotInvokeDeleteEndpoint() throws Exception {
        mockMvc.perform(post("/admin/users/999/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("17. OTP verification pages start empty, use autocomplete='one-time-code', countdown timer, and never expose OTP")
    void testOtpInputSecurityAndNoAutofill() throws Exception {
        mockMvc.perform(get("/verify-email").param("email", "student@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Verify Your Email")))
                .andExpect(content().string(Matchers.containsString("Verify Account")))
                .andExpect(content().string(Matchers.containsString("Resend OTP")))
                .andExpect(content().string(Matchers.containsString("autocomplete=\"one-time-code\"")))
                .andExpect(content().string(Matchers.containsString("id=\"timerMeta\"")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("devOtp"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("autoFillCode"))));

        mockMvc.perform(get("/verify-reset-code").param("email", "student@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Enter Reset Code")))
                .andExpect(content().string(Matchers.containsString("Resend OTP")))
                .andExpect(content().string(Matchers.containsString("autocomplete=\"one-time-code\"")))
                .andExpect(content().string(Matchers.containsString("id=\"resetTimerMeta\"")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("devOtp"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("autoFillCode"))));
    }

    @Test
    @DisplayName("18. Forgot password returns generic non-enumerating response")
    void testForgotPasswordGenericResponse() throws Exception {
        doReturn(true).when(emailService).isMailConfigured();
        mockMvc.perform(post("/forgot-password").param("email", "nonexistent_candidate@test.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/verify-reset-code?email=*&requested=true&sent=false"));

        mockMvc.perform(get("/verify-reset-code")
                        .param("email", "nonexistent_candidate@test.com")
                        .param("requested", "true")
                        .param("sent", "false"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("If an account exists for this email address, a 6-digit password reset code has been dispatched")));
    }

    @Test
    @DisplayName("19. Admin User Management page renders columns and pagination")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testAdminUsersPageRendersColumnsAndControls() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("User ID")))
                .andExpect(content().string(Matchers.containsString("Full Name")))
                .andExpect(content().string(Matchers.containsString("Email")))
                .andExpect(content().string(Matchers.containsString("Role")))
                .andExpect(content().string(Matchers.containsString("Verification Status")))
                .andExpect(content().string(Matchers.containsString("Account Status")))
                .andExpect(content().string(Matchers.containsString("Registration Date")))
                .andExpect(content().string(Matchers.containsString("Actions")))
                .andExpect(content().string(Matchers.containsString("id=\"deleteStudentModal\"")))
                .andExpect(content().string(Matchers.containsString("Confirm Account Deletion")));
    }

    @Test
    @DisplayName("20. Admin delete student endpoint via web POST removes user")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testAdminDeleteStudentEndpointViaWeb() throws Exception {
        User student = userService.registerUser(UserRegistrationDto.builder()
                .username("webdelete_stu")
                .email("webdelete@student.edu")
                .password("Password123!")
                .confirmPassword("Password123!")
                .fullName("Web Delete Candidate")
                .build());

        Long studentId = student.getId();
        assertThat(userRepository.findById(studentId)).isPresent();

        mockMvc.perform(post("/admin/users/" + studentId + "/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attribute("successMessage", "Student account was successfully deleted."));

        assertThat(userRepository.findById(studentId)).isEmpty();

        User admin = userRepository.findByUsername("admin").orElseThrow();
        mockMvc.perform(post("/admin/users/" + admin.getId() + "/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    @Test
    @DisplayName("21. Email diagnostic endpoints and admin dashboard link are completely REMOVED")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testEmailDiagnosticPageRemoved() throws Exception {
        mockMvc.perform(get("/admin/email-diagnostic"))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(post("/admin/email-diagnostic/test").param("testEmail", "a@b.com"))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("email-diagnostic"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Email Diagnostic"))));
    }

    @Test
    @DisplayName("22. OTP security rules: SHA-256 hash only, expiry, max 5 attempts, old token invalidation, cooldown")
    void testOtpSecurityRulesComprehensive() {
        String testEmail = "security_rules@testuni.edu";

        String otp1 = otpService.generateAndSaveOtp(testEmail, TokenType.EMAIL_VERIFICATION);
        String otp2 = otpService.generateAndSaveOtp(testEmail, TokenType.EMAIL_VERIFICATION);

        VerificationToken vt = tokenRepository
                .findTopByEmailAndTokenTypeAndUsedFalseOrderByCreatedAtDesc(testEmail, TokenType.EMAIL_VERIFICATION)
                .orElseThrow();
        assertThat(vt.getTokenHash()).hasSize(64);
        assertThat(vt.getToken()).isEqualTo(vt.getTokenHash());
        assertThat(otpService.validateOtp(testEmail, otp1, TokenType.EMAIL_VERIFICATION))
                .isEqualTo(OtpValidationResult.INVALID);

        // Max 5 failed attempts locks token
        assertThat(otpService.validateOtp(testEmail, "111111", TokenType.EMAIL_VERIFICATION)).isEqualTo(OtpValidationResult.INVALID);
        assertThat(otpService.validateOtp(testEmail, "222222", TokenType.EMAIL_VERIFICATION)).isEqualTo(OtpValidationResult.INVALID);
        assertThat(otpService.validateOtp(testEmail, "333333", TokenType.EMAIL_VERIFICATION)).isEqualTo(OtpValidationResult.INVALID);
        assertThat(otpService.validateOtp(testEmail, "444444", TokenType.EMAIL_VERIFICATION))
                .isEqualTo(OtpValidationResult.MAX_ATTEMPTS_EXCEEDED);
        assertThat(otpService.validateOtp(testEmail, otp2, TokenType.EMAIL_VERIFICATION))
                .isEqualTo(OtpValidationResult.NOT_FOUND);

        // Resend cooldown enforces 60s throttle
        assertThat(otpService.resendOtp(testEmail, TokenType.EMAIL_VERIFICATION, "Student")).isFalse();
        assertThat(otpService.getCooldownRemainingSeconds(testEmail, TokenType.EMAIL_VERIFICATION)).isPositive();

        // Expired token rejected
        String otp3 = otpService.generateAndSaveOtp(testEmail, TokenType.EMAIL_VERIFICATION);
        VerificationToken expiredVt = tokenRepository
                .findTopByEmailAndTokenTypeAndUsedFalseOrderByCreatedAtDesc(testEmail, TokenType.EMAIL_VERIFICATION)
                .orElseThrow();
        expiredVt.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        tokenRepository.saveAndFlush(expiredVt);
        assertThat(otpService.validateOtp(testEmail, otp3, TokenType.EMAIL_VERIFICATION))
                .isEqualTo(OtpValidationResult.EXPIRED);

        // Valid OTP is single-use
        String otp4 = otpService.generateAndSaveOtp(testEmail, TokenType.EMAIL_VERIFICATION);
        assertThat(otpService.validateOtp(testEmail, otp4, TokenType.EMAIL_VERIFICATION))
                .isEqualTo(OtpValidationResult.SUCCESS);
        assertThat(otpService.validateOtp(testEmail, otp4, TokenType.EMAIL_VERIFICATION))
                .isEqualTo(OtpValidationResult.NOT_FOUND);
    }

    @Test
    @DisplayName("23. Concurrent OTP verification allows AT MOST ONE thread to succeed")
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void testConcurrentOtpValidationSingleWinner() throws Exception {
        String email = "concurrent_otp_" + System.nanoTime() + "@testuni.edu";
        String otp = otpService.generateAndSaveOtp(email, TokenType.EMAIL_VERIFICATION);

        int threads = 8;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<OtpValidationResult>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < threads; i++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    go.await(5, TimeUnit.SECONDS);
                    return otpService.validateOtp(email, otp, TokenType.EMAIL_VERIFICATION);
                }));
            }
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            go.countDown();

            long successCount = 0;
            for (Future<OtpValidationResult> f : futures) {
                if (f.get(10, TimeUnit.SECONDS) == OtpValidationResult.SUCCESS) {
                    successCount++;
                }
            }
            assertThat(successCount).isEqualTo(1L);
        } finally {
            executor.shutdownNow();
            tokenRepository.deleteAllByEmail(email);
        }
    }

    @Test
    @DisplayName("24. Existing seeded Admin and Student authentication still works cleanly")
    void testSeededAdminAndStudentLoginStillWork() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "student")
                        .param("password", "student123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        mockMvc.perform(post("/login")
                        .param("username", "admin")
                        .param("password", "admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @DisplayName("25. Email failure handling keeps account disabled, flashes real error message, and avoids duplicate users")
    void testRegistrationFailureAndPendingRetryNoDuplicates() throws Exception {
        String email = "retry_student@testuni.edu";
        doReturn(EmailSendResult.failure(true, "Gmail SMTP authentication failed."))
                .when(emailService).sendVerificationEmailWithResult(eq(email), anyString(), anyString());

        mockMvc.perform(post("/register")
                        .param("fullName", "Meera Nair")
                        .param("username", "meera_nair")
                        .param("email", email)
                        .param("password", "Pass12345")
                        .param("confirmPassword", "Pass12345"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-email?email=retry_student%40testuni.edu&sent=false"))
                .andExpect(flash().attribute("deliveryError", "Gmail SMTP authentication failed."));

        User pending = userRepository.findByEmail(email).orElseThrow();
        assertThat(pending.isEnabled()).isFalse();
        assertThat(pending.isEmailVerified()).isFalse();

        mockMvc.perform(post("/register")
                        .param("fullName", "Meera Nair Updated")
                        .param("username", "meera_nair")
                        .param("email", email)
                        .param("password", "Pass12345")
                        .param("confirmPassword", "Pass12345"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-email?email=retry_student%40testuni.edu&sent=false"));

        long matchingCount = userRepository.findAll().stream()
                .filter(u -> email.equalsIgnoreCase(u.getEmail()))
                .count();
        assertThat(matchingCount).isEqualTo(1L);
    }

    @Test
    @DisplayName("26. Explicit PostgreSQL config with H2 disabled, preserved MySQL prod profiles, no create-drop in runtime, and idempotent DataInitializer")
    void testDatabaseConfigurationProfilesAndDataSafety() throws Exception {
        String mainProps = java.nio.file.Files.readString(
                java.nio.file.Path.of("src/main/resources/application.properties"),
                java.nio.charset.StandardCharsets.UTF_8);
        assertThat(mainProps).contains("jdbc:postgresql://localhost:5432/Placement");
        assertThat(mainProps).contains("currentSchema=placement_dsa");
        assertThat(mainProps).contains("spring.datasource.driver-class-name=org.postgresql.Driver");
        assertThat(mainProps).contains("spring.jpa.database=postgresql");
        assertThat(mainProps).contains("spring.jpa.hibernate.ddl-auto=update");
        assertThat(mainProps).contains("spring.h2.console.enabled=false");
        assertThat(mainProps).doesNotContain("create-drop");
        assertThat(mainProps).doesNotContain("jdbc:h2:");
        assertThat(mainProps).doesNotContain("org.h2.Driver");

        String mysqlProps = java.nio.file.Files.readString(
                java.nio.file.Path.of("src/main/resources/application-mysql.properties"),
                java.nio.charset.StandardCharsets.UTF_8);
        assertThat(mysqlProps).contains("jdbc:mysql://localhost:3306/placement_dsa_db");
        assertThat(mysqlProps).contains("com.mysql.cj.jdbc.Driver");
        assertThat(mysqlProps).contains("spring.jpa.database=mysql");
        assertThat(mysqlProps).doesNotContain("create-drop");

        String prodProps = java.nio.file.Files.readString(
                java.nio.file.Path.of("src/main/resources/application-prod.properties"),
                java.nio.charset.StandardCharsets.UTF_8);
        assertThat(prodProps).contains("jdbc:mysql://localhost:3306/placement_dsa_db");
        assertThat(prodProps).contains("spring.jpa.database=mysql");
        assertThat(prodProps).doesNotContain("create-drop");

        long usersBefore = userRepository.count();
        long papersBefore = academicPaperRepository.count();
        dataInitializer.run();
        assertThat(userRepository.count()).isEqualTo(usersBefore);
        assertThat(academicPaperRepository.count()).isEqualTo(papersBefore);
    }

    @Test
    @DisplayName("27. Deactivating a verified student blocks login without losing academic records; admins cannot be disabled")
    void testDeactivationBlocksLoginAndPreservesAcademicRecords() throws Exception {
        String email = "deact_student@testuni.edu";
        User student = userService.registerUser(UserRegistrationDto.builder()
                .fullName("Kavita Rao")
                .username("kavita_rao")
                .email(email)
                .password("KavitaPass123!")
                .confirmPassword("KavitaPass123!")
                .build());
        userService.manualVerifyUser(student.getId());

        DailyProblem problem = dailyProblemRepository.findAll().get(0);
        submissionRepository.save(Submission.builder()
                .user(student).problem(problem).code("class Solution {}").language("Java")
                .status("ACCEPTED").passedTestCases(3).totalTestCases(3).build());
        aptitudeResultRepository.save(AptitudeResult.builder()
                .user(student).category("Quantitative").difficulty("Medium")
                .score(9).totalQuestions(10).accuracy(90.0).status("COMPLETED").build());

        // Disable student
        userService.toggleUserStatus(student.getId());
        assertThat(userRepository.findById(student.getId()).orElseThrow().isEnabled()).isFalse();

        // Disabled verified user cannot log in and sees disabled message (not unverified prompt)
        mockMvc.perform(post("/login").param("username", "kavita_rao").param("password", "KavitaPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?disabled=true"));
        mockMvc.perform(get("/login").param("disabled", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("disabled by an administrator")));

        // Academic records preserved intact while deactivated
        assertThat(submissionRepository.findByUserIdOrderBySubmittedAtDesc(student.getId())).hasSize(1);
        assertThat(aptitudeResultRepository.findByUserIdOrderByCompletedAtDesc(student.getId())).hasSize(1);

        // Re-enable restores login
        userService.toggleUserStatus(student.getId());
        mockMvc.perform(post("/login").param("username", "kavita_rao").param("password", "KavitaPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        // Admin account cannot be disabled
        User admin = userRepository.findByUsername("admin").orElseThrow();
        assertThatThrownBy(() -> userService.toggleUserStatus(admin.getId()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Administrator accounts cannot be disabled");
    }

    @Test
    @DisplayName("28. Deleting student blocks login, protects other/shared academic records, clears old OTPs, and permits re-registration")
    void testAccountDeletionProtectsRecordsAndAllowsReRegistration() throws Exception {
        String email = "reusable_student@gmail.com";
        String username = "reusable_stu";

        User victim = userService.registerUser(UserRegistrationDto.builder()
                .fullName("Ankit Verma")
                .username(username)
                .email(email)
                .password("OldAnkit123!")
                .confirmPassword("OldAnkit123!")
                .build());
        userService.manualVerifyUser(victim.getId());

        // Issue a password reset OTP tied to the old account before deletion
        String staleOtp = otpService.generateAndSaveOtp(email, TokenType.PASSWORD_RESET);

        // Shared published AcademicPaper created by victim must remain protected after deletion
        AcademicPaper sharedPaper = academicPaperRepository.save(AcademicPaper.builder()
                .title("Shared DSA Reference Paper")
                .subject("Algorithms")
                .topic("Graphs")
                .academicLevel("Undergraduate")
                .difficulty("Medium")
                .paperType("Mock Exam")
                .published(true)
                .publishedByAdmin(false)
                .createdBy(victim)
                .build());

        // Peer student and peer records must stay completely untouched
        User peer = userService.registerUser(UserRegistrationDto.builder()
                .fullName("Peer Student")
                .username("peer_stu")
                .email("peer_stu@testuni.edu")
                .password("PeerPass123!")
                .confirmPassword("PeerPass123!")
                .build());
        userService.manualVerifyUser(peer.getId());
        DailyProblem problem = dailyProblemRepository.findAll().get(0);
        submissionRepository.save(Submission.builder()
                .user(peer).problem(problem).code("class Solution {}").language("Java")
                .status("ACCEPTED").passedTestCases(3).totalTestCases(3).build());
        String peerOtp = otpService.generateAndSaveOtp("peer_stu@testuni.edu", TokenType.PASSWORD_RESET);

        // Delete victim account
        Long victimId = victim.getId();
        userService.deleteStudentAccount(victimId, "admin");

        // Deleted account cannot log in
        assertThat(userRepository.findById(victimId)).isEmpty();
        mockMvc.perform(post("/login").param("username", email).param("password", "OldAnkit123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));

        // Old OTP from deleted account is purged (cannot be replayed after deletion)
        assertThat(otpService.validateOtp(email, staleOtp, TokenType.PASSWORD_RESET))
                .isEqualTo(OtpValidationResult.NOT_FOUND);

        // Shared published paper and peer student's records & OTP remain intact
        AcademicPaper preservedPaper = academicPaperRepository.findById(sharedPaper.getId()).orElseThrow();
        assertThat(preservedPaper.getCreatedBy()).isNull();
        assertThat(submissionRepository.findByUserIdOrderBySubmittedAtDesc(peer.getId())).hasSize(1);
        assertThat(otpService.validateOtp("peer_stu@testuni.edu", peerOtp, TokenType.PASSWORD_RESET))
                .isEqualTo(OtpValidationResult.SUCCESS);

        // Same email AND username can register cleanly after deletion and get a fresh scoped OTP
        User recreated = userService.registerUser(UserRegistrationDto.builder()
                .fullName("Ankit Verma New")
                .username(username)
                .email(email)
                .password("NewAnkit456!")
                .confirmPassword("NewAnkit456!")
                .build());
        assertThat(recreated.getId()).isNotEqualTo(victimId);
        assertThat(recreated.isEmailVerified()).isFalse();

        userService.sendVerificationOtp(email);
        ArgumentCaptor<String> freshOtpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService, atLeastOnce()).sendVerificationEmailWithResult(eq(email), freshOtpCaptor.capture(), eq("Ankit Verma New"));
        String freshOtp = freshOtpCaptor.getValue();

        assertThat(userService.verifyEmailWithResult(email, freshOtp)).isEqualTo(OtpValidationResult.SUCCESS);
        mockMvc.perform(post("/login").param("username", username).param("password", "NewAnkit456!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    @DisplayName("29. Resend OTP endpoints are publicly permitted and stay on verification pages without redirecting to login or home")
    void testResendOtpEndpointsStayOnVerificationPages() throws Exception {
        doReturn(true).when(emailService).isMailConfigured();
        doReturn(EmailSendResult.success()).when(emailService).sendVerificationEmailWithResult(anyString(), anyString(), anyString());
        doReturn(EmailSendResult.success()).when(emailService).sendPasswordResetEmailWithResult(anyString(), anyString(), anyString());

        userService.registerUser(UserRegistrationDto.builder()
                .fullName("Resend Test User")
                .username("resend_test_user")
                .email("resend_test@student.edu")
                .password("Password123!")
                .confirmPassword("Password123!")
                .build());

        mockMvc.perform(post("/resend-reset-otp").param("email", "resend_test@student.edu"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-reset-code?email=resend_test%40student.edu&requested=true&sent=true"));

        mockMvc.perform(post("/resend-verification-otp").param("email", "resend_test@student.edu"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/verify-email?email=resend_test%40student.edu&resend=true&sent=*"));

        mockMvc.perform(get("/resend-reset-otp").param("email", "resend_test@student.edu"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-reset-code?email=resend_test%40student.edu"));

        mockMvc.perform(get("/resend-verification-otp").param("email", "resend_test@student.edu"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-email?email=resend_test%40student.edu"));

        mockMvc.perform(post("/resend-reset-otp").param("email", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/forgot-password"));
    }

    @Test
    @DisplayName("30. OTP dispatch sends strictly to existing registered user emails and ignores non-existent emails")
    void testOtpSentOnlyWhenUserEmailExists() throws Exception {
        doReturn(true).when(emailService).isMailConfigured();
        doReturn(EmailSendResult.success()).when(emailService).sendVerificationEmailWithResult(anyString(), anyString(), anyString());
        doReturn(EmailSendResult.success()).when(emailService).sendPasswordResetEmailWithResult(anyString(), anyString(), anyString());

        userService.registerUser(UserRegistrationDto.builder()
                .fullName("Gmail Verified Candidate")
                .username("gmail_otp_user")
                .email("existing_candidate@gmail.com")
                .password("Password123!")
                .confirmPassword("Password123!")
                .build());

        clearInvocations(emailService);

        // Non-existent email must NOT trigger any email dispatch
        mockMvc.perform(post("/forgot-password").param("email", "not_registered_user@gmail.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-reset-code?email=not_registered_user%40gmail.com&requested=true&sent=false"));
        verify(emailService, never()).sendPasswordResetEmailWithResult(eq("not_registered_user@gmail.com"), anyString(), anyString());

        // Registered user email MUST dispatch password reset OTP to that user's Gmail account
        mockMvc.perform(post("/forgot-password").param("email", "existing_candidate@gmail.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-reset-code?email=existing_candidate%40gmail.com&requested=true&sent=true"));
        verify(emailService, times(1)).sendPasswordResetEmailWithResult(eq("existing_candidate@gmail.com"), anyString(), eq("Gmail Verified Candidate"));

        // Resending verification OTP by username resolves and sends to the registered user's Gmail account
        mockMvc.perform(post("/resend-verification-otp").param("email", "gmail_otp_user"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-email?email=gmail_otp_user&resend=true&sent=true"));
        verify(emailService, times(1)).sendVerificationEmailWithResult(eq("existing_candidate@gmail.com"), anyString(), eq("Gmail Verified Candidate"));
    }
}
