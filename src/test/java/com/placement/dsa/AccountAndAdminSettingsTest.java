package com.placement.dsa;

import com.placement.dsa.dto.UserRegistrationDto;
import com.placement.dsa.entity.User;
import com.placement.dsa.repository.UserRepository;
import com.placement.dsa.service.EmailSendResult;
import com.placement.dsa.service.EmailService;
import com.placement.dsa.service.SystemSettingService;
import com.placement.dsa.service.UserService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AccountAndAdminSettingsTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SystemSettingService systemSettingService;

    @MockitoSpyBean
    private EmailService emailService;

    @BeforeEach
    void stubEmailService() {
        doReturn(true).when(emailService).isMailConfigured();
        doReturn(EmailSendResult.success()).when(emailService)
                .sendVerificationEmailWithResult(anyString(), anyString(), anyString());
        doReturn(EmailSendResult.success()).when(emailService)
                .sendPasswordResetEmailWithResult(anyString(), anyString(), anyString());
        doReturn(EmailSendResult.success()).when(emailService)
                .sendTestEmailWithResult(anyString(), anyString());
    }

    @Test
    @DisplayName("1. Student /account renders 200 and updates profile, preferences, and legacy /account/update")
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void studentAccountRenderAndProfilePreferencesUpdate() throws Exception {
        mockMvc.perform(get("/account"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("My Account &amp; Settings")))
                .andExpect(content().string(Matchers.containsString("Profile")))
                .andExpect(content().string(Matchers.containsString("Preferences")))
                .andExpect(content().string(Matchers.containsString("Security")))
                .andExpect(content().string(Matchers.containsString("Danger Zone")));

        mockMvc.perform(post("/account/profile")
                        .param("fullName", "Aryan Sharma Pro")
                        .param("targetRole", "Backend SDE-1")
                        .param("college", "NIT Surat")
                        .param("degree", "B.Tech CSE")
                        .param("graduationYear", "2026")
                        .param("bio", "Focused on dynamic programming and system design.")
                        .param("githubUrl", "https://github.com/aryan-sde")
                        .param("linkedinUrl", "https://linkedin.com/in/aryan-sde"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account?tab=profile"))
                .andExpect(flash().attributeExists("successMessage"));

        User updated = userRepository.findByUsername("student").orElseThrow();
        assertThat(updated.getFullName()).isEqualTo("Aryan Sharma Pro");
        assertThat(updated.getTargetRole()).isEqualTo("Backend SDE-1");
        assertThat(updated.getGithubUrl()).isEqualTo("https://github.com/aryan-sde");

        mockMvc.perform(post("/account/preferences")
                        .param("preferredLanguage", "Python")
                        .param("dailyProblemGoal", "5")
                        .param("defaultDifficulty", "Hard")
                        .param("emailNotifications", "false")
                        .param("portfolioPublic", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account?tab=preferences"))
                .andExpect(flash().attributeExists("successMessage"));

        User withPrefs = userRepository.findByUsername("student").orElseThrow();
        assertThat(withPrefs.getPreferredLanguage()).isEqualTo("Python");
        assertThat(withPrefs.getDailyProblemGoal()).isEqualTo(5);
        assertThat(withPrefs.getDefaultDifficulty()).isEqualTo("Hard");
        assertThat(withPrefs.getEmailNotifications()).isFalse();
        assertThat(withPrefs.getPortfolioPublic()).isTrue();

        // Backwards compatible legacy endpoint still works
        mockMvc.perform(post("/account/update")
                        .param("fullName", "Aryan Sharma")
                        .param("college", "CET")
                        .param("degree", "B.Tech")
                        .param("graduationYear", "2026")
                        .param("preferredLanguage", "Java"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account"));
    }

    @Test
    @DisplayName("2. Student password change rejects wrong current password and updates BCrypt hash on valid input")
    void studentPasswordChangeValidationAndUpdate() throws Exception {
        User stu = createVerifiedStudent("pwd_stu", "pwd_stu@testuni.edu", "OldPass123!");

        mockMvc.perform(post("/account/password")
                        .with(user(stu.getUsername()).roles("STUDENT"))
                        .param("currentPassword", "WrongPass999")
                        .param("newPassword", "NewBrandPass123!")
                        .param("confirmPassword", "NewBrandPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account?tab=security"))
                .andExpect(flash().attributeExists("errorMessage"));

        User unchanged = userRepository.findById(stu.getId()).orElseThrow();
        assertThat(passwordEncoder.matches("OldPass123!", unchanged.getPassword())).isTrue();

        mockMvc.perform(post("/account/password")
                        .with(user(stu.getUsername()).roles("STUDENT"))
                        .param("currentPassword", "OldPass123!")
                        .param("newPassword", "NewBrandPass123!")
                        .param("confirmPassword", "NewBrandPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account?tab=security"))
                .andExpect(flash().attributeExists("successMessage"));

        User updated = userRepository.findById(stu.getId()).orElseThrow();
        assertThat(passwordEncoder.matches("NewBrandPass123!", updated.getPassword())).isTrue();

        mockMvc.perform(post("/login")
                        .param("username", stu.getUsername())
                        .param("password", "NewBrandPass123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    @DisplayName("3. Student email change requires OTP verification and preserves old email if SMTP fails")
    void studentEmailChangeWorkflow() throws Exception {
        User stu = createVerifiedStudent("mail_stu", "old_mail@testuni.edu", "Pass12345!");
        String blockedEmail = "blocked_new_" + System.nanoTime() + "@testuni.edu";
        String newEmail = "verified_new_" + System.nanoTime() + "@testuni.edu";

        // Failure case keeps old email untouched
        doReturn(EmailSendResult.failure(false, "SMTP blocked."))
                .when(emailService).sendVerificationEmailWithResult(eq(blockedEmail), anyString(), anyString());

        mockMvc.perform(post("/account/email/request")
                        .with(user(stu.getUsername()).roles("STUDENT"))
                        .param("newEmail", blockedEmail)
                        .param("currentPassword", "Pass12345!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account?tab=security"))
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(userRepository.findById(stu.getId()).orElseThrow().getEmail()).isEqualTo("old_mail@testuni.edu");

        // Success case dispatches OTP and verifies switch
        doReturn(EmailSendResult.success())
                .when(emailService).sendVerificationEmailWithResult(eq(newEmail), anyString(), anyString());

        var mvcResult = mockMvc.perform(post("/account/email/request")
                        .with(user(stu.getUsername()).roles("STUDENT"))
                        .param("newEmail", newEmail)
                        .param("currentPassword", "Pass12345!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account?tab=security"))
                .andExpect(flash().attributeExists("successMessage"))
                .andReturn();

        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).sendVerificationEmailWithResult(eq(newEmail), otpCaptor.capture(), anyString());
        String otp = otpCaptor.getValue();

        var session = Objects.requireNonNull(mvcResult.getRequest().getSession(false));
        mockMvc.perform(post("/account/email/verify")
                        .session((org.springframework.mock.web.MockHttpSession) session)
                        .with(user(stu.getUsername()).roles("STUDENT"))
                        .param("newEmail", newEmail)
                        .param("otp", otp))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account?tab=security"))
                .andExpect(flash().attributeExists("successMessage"));

        User updated = userRepository.findById(stu.getId()).orElseThrow();
        assertThat(updated.getEmail()).isEqualTo(newEmail);
        assertThat(updated.isEmailVerified()).isTrue();
    }

    @Test
    @DisplayName("4. Student cannot access /admin/account or /admin/settings (HTTP 403) and admin /account redirects")
    void rbacAndAdminRedirect() throws Exception {
        mockMvc.perform(get("/admin/account").with(user("student").roles("STUDENT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/settings").with(user("student").roles("STUDENT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/settings/save").with(user("student").roles("STUDENT")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/account").with(user("admin").roles("ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/account"));
    }

    @Test
    @DisplayName("5. Admin /admin/account and /admin/settings work, persist settings, toggle registration/banner, and mask secrets")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void adminAccountAndPlatformSettings() throws Exception {
        mockMvc.perform(get("/admin/account"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Administrator Account")))
                .andExpect(content().string(Matchers.containsString("Change Administrator Password")));

        mockMvc.perform(post("/admin/account/profile")
                        .param("fullName", "Dr. System Admin")
                        .param("designation", "Placement Coordinator")
                        .param("bio", "Department placement cell lead."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/account"))
                .andExpect(flash().attributeExists("successMessage"));

        User admin = userRepository.findByUsername("admin").orElseThrow();
        assertThat(admin.getFullName()).isEqualTo("Dr. System Admin");
        assertThat(admin.getDesignation()).isEqualTo("Placement Coordinator");

        mockMvc.perform(post("/admin/account/password")
                        .param("currentPassword", "admin123")
                        .param("newPassword", "short")
                        .param("confirmPassword", "short"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("errorMessage"));

        mockMvc.perform(get("/admin/settings"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Platform Settings")))
                .andExpect(content().string(Matchers.containsString("Runtime Diagnostics")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("GMAIL_APP_PASSWORD_SECRET"))));

        mockMvc.perform(post("/admin/settings/save")
                        .param("registrationEnabled", "false")
                        .param("requireEmailVerification", "true")
                        .param("bannerEnabled", "true")
                        .param("bannerMessage", "Campus placement mock test at 10 AM IST")
                        .param("bannerType", "warning")
                        .param("aiDefaultMode", "auto"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/settings"))
                .andExpect(flash().attributeExists("successMessage"));

        assertThat(systemSettingService.isRegistrationEnabled()).isFalse();
        assertThat(systemSettingService.getGlobalBanner().enabled()).isTrue();
        assertThat(systemSettingService.getGlobalBanner().message()).contains("Campus placement mock test");

        // Banner displays on student dashboard
        mockMvc.perform(get("/dashboard").with(user("student").roles("STUDENT")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Campus placement mock test at 10 AM IST")));

        // Registration pause rejects new signups cleanly
        mockMvc.perform(post("/register")
                        .param("fullName", "Paused Candidate")
                        .param("username", "paused_cand")
                        .param("email", "paused@testuni.edu")
                        .param("password", "Pass123456")
                        .param("confirmPassword", "Pass123456"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("paused by an administrator")));

        // Admin test email button dispatches without crashing
        mockMvc.perform(post("/admin/settings/test-email"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/settings"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @DisplayName("6. Student self-delete requires password + DELETE confirmation and blocks ROLE_ADMIN self-delete")
    void selfDeleteSecurityAndCleanup() throws Exception {
        User stu = createVerifiedStudent("selfdel_stu", "selfdel@testuni.edu", "DelPass123!");

        // Wrong confirmation word
        mockMvc.perform(post("/account/delete")
                        .with(user(stu.getUsername()).roles("STUDENT"))
                        .param("currentPassword", "DelPass123!")
                        .param("confirmationText", "delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account?tab=danger"))
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(userRepository.findById(stu.getId())).isPresent();

        // Wrong password
        mockMvc.perform(post("/account/delete")
                        .with(user(stu.getUsername()).roles("STUDENT"))
                        .param("currentPassword", "WrongPass")
                        .param("confirmationText", "DELETE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account?tab=danger"))
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(userRepository.findById(stu.getId())).isPresent();

        // Admin self-delete strictly blocked
        mockMvc.perform(post("/account/delete")
                        .with(user("admin").roles("ADMIN"))
                        .param("currentPassword", "admin123")
                        .param("confirmationText", "DELETE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/account?tab=danger"))
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(userRepository.findByUsername("admin")).isPresent();

        // Valid student self-delete removes user cleanly and logs out
        mockMvc.perform(post("/account/delete")
                        .with(user(stu.getUsername()).roles("STUDENT"))
                        .param("currentPassword", "DelPass123!")
                        .param("confirmationText", "DELETE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?accountDeleted=true"));
        assertThat(userRepository.findById(stu.getId())).isEmpty();
    }

    private User createVerifiedStudent(String username, String email, String rawPassword) {
        User created = userService.registerUser(UserRegistrationDto.builder()
                .fullName("Test Student " + username)
                .username(username)
                .email(email)
                .password(rawPassword)
                .confirmPassword(rawPassword)
                .build());
        userService.manualVerifyUser(created.getId());
        return userRepository.findById(created.getId()).orElseThrow();
    }
}
