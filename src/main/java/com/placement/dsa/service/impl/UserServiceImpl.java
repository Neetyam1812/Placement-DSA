package com.placement.dsa.service.impl;

import com.placement.dsa.dto.AccountPreferencesDto;
import com.placement.dsa.dto.AccountProfileDto;
import com.placement.dsa.dto.AdminProfileDto;
import com.placement.dsa.dto.UserRegistrationDto;
import com.placement.dsa.entity.Portfolio;
import com.placement.dsa.entity.Role;
import com.placement.dsa.entity.StudentProgress;
import com.placement.dsa.entity.TokenType;
import com.placement.dsa.entity.User;
import com.placement.dsa.repository.*;
import com.placement.dsa.service.ActivityService;
import com.placement.dsa.service.EmailSendResult;
import com.placement.dsa.service.EmailService;
import com.placement.dsa.service.OtpService;
import com.placement.dsa.service.OtpValidationResult;
import com.placement.dsa.service.SystemSettingService;
import com.placement.dsa.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentProgressRepository progressRepository;
    private final PortfolioRepository portfolioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityService activityService;
    private final OtpService otpService;
    private final EmailService emailService;
    private final VerificationTokenRepository tokenRepository;
    private final UserActivityRepository userActivityRepository;
    private final SubmissionRepository submissionRepository;
    private final AptitudeResultRepository aptitudeResultRepository;
    private final MockInterviewRepository mockInterviewRepository;
    private final PaperGenerationRequestRepository paperGenerationRequestRepository;
    private final AcademicPaperRepository academicPaperRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final UserQuestionHistoryRepository userQuestionHistoryRepository;
    private final SystemSettingService systemSettingService;
    private final AiConversationRepository aiConversationRepository;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           StudentProgressRepository progressRepository,
                           PortfolioRepository portfolioRepository,
                           PasswordEncoder passwordEncoder,
                           ActivityService activityService,
                           OtpService otpService,
                           EmailService emailService,
                           VerificationTokenRepository tokenRepository,
                           UserActivityRepository userActivityRepository,
                           SubmissionRepository submissionRepository,
                           AptitudeResultRepository aptitudeResultRepository,
                           MockInterviewRepository mockInterviewRepository,
                           PaperGenerationRequestRepository paperGenerationRequestRepository,
                           AcademicPaperRepository academicPaperRepository,
                           UserBadgeRepository userBadgeRepository,
                           UserQuestionHistoryRepository userQuestionHistoryRepository,
                           @Nullable SystemSettingService systemSettingService,
                           @Nullable AiConversationRepository aiConversationRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.progressRepository = progressRepository;
        this.portfolioRepository = portfolioRepository;
        this.passwordEncoder = passwordEncoder;
        this.activityService = activityService;
        this.otpService = otpService;
        this.emailService = emailService;
        this.tokenRepository = tokenRepository;
        this.userActivityRepository = userActivityRepository;
        this.submissionRepository = submissionRepository;
        this.aptitudeResultRepository = aptitudeResultRepository;
        this.mockInterviewRepository = mockInterviewRepository;
        this.paperGenerationRequestRepository = paperGenerationRequestRepository;
        this.academicPaperRepository = academicPaperRepository;
        this.userBadgeRepository = userBadgeRepository;
        this.userQuestionHistoryRepository = userQuestionHistoryRepository;
        this.systemSettingService = systemSettingService;
        this.aiConversationRepository = aiConversationRepository;
    }

    @Override
    @Transactional
    public User registerUser(UserRegistrationDto dto) {
        if (!isRegistrationEnabled()) {
            throw new IllegalArgumentException("New student registrations are currently paused by an administrator.");
        }
        if (dto.getFullName() == null || dto.getFullName().isBlank()) {
            throw new IllegalArgumentException("Full Name is required.");
        }
        String requestedUsername = dto.getUsername() != null ? dto.getUsername().trim() : "";
        if (requestedUsername.length() < 3 || requestedUsername.length() > 50 || !requestedUsername.matches("^[a-zA-Z0-9._-]+$")) {
            throw new IllegalArgumentException("Username must be 3–50 characters and may only contain letters, numbers, dots (.), underscores (_), and hyphens (-).");
        }
        String normalizedEmail = dto.getEmail() != null ? dto.getEmail().trim().toLowerCase() : "";
        if (normalizedEmail.isEmpty() || !normalizedEmail.contains("@")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (dto.getPassword() == null || dto.getPassword().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        // Check if email already exists
        Optional<User> existingUserByEmail = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (existingUserByEmail.isPresent()) {
            User existing = existingUserByEmail.get();
            if (existing.isEmailVerified()) {
                throw new IllegalArgumentException("An account with email '" + normalizedEmail + "' is already registered. Please sign in or use Forgot Password.");
            } else {
                // Pending unverified account: verify requested username doesn't collide with a different account
                userRepository.findByUsernameIgnoreCase(requestedUsername)
                        .filter(other -> !other.getId().equals(existing.getId()))
                        .ifPresent(other -> {
                            throw new IllegalArgumentException("Username '" + requestedUsername + "' is already taken. Please choose a different username.");
                        });
                existing.setUsername(requestedUsername);
                existing.setFullName(dto.getFullName().trim());
                existing.setPassword(passwordEncoder.encode(dto.getPassword()));
                if (dto.getCollege() != null) existing.setCollege(dto.getCollege());
                if (dto.getDegree() != null) existing.setDegree(dto.getDegree());
                if (dto.getGraduationYear() != null) existing.setGraduationYear(dto.getGraduationYear());
                if (dto.getPreferredLanguage() != null) existing.setPreferredLanguage(dto.getPreferredLanguage());
                if (!isEmailVerificationRequired()) {
                    existing.setEmailVerified(true);
                    existing.setEnabled(true);
                }
                return userRepository.save(existing);
            }
        }

        if (Boolean.TRUE.equals(userRepository.existsByUsernameIgnoreCase(requestedUsername))) {
            throw new IllegalArgumentException("Username '" + requestedUsername + "' is already taken. Please choose a different username.");
        }

        Role studentRole = roleRepository.findByName("ROLE_STUDENT")
                .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_STUDENT")));

        boolean requireVerification = isEmailVerificationRequired();
        User user = User.builder()
                .username(requestedUsername)
                .email(normalizedEmail)
                .fullName(dto.getFullName().trim())
                .password(passwordEncoder.encode(dto.getPassword()))
                .college(dto.getCollege())
                .degree(dto.getDegree())
                .graduationYear(dto.getGraduationYear())
                .preferredLanguage(dto.getPreferredLanguage() != null ? dto.getPreferredLanguage() : "Java")
                .streak(0)
                .xp(0)
                .enabled(!requireVerification) // Enabled immediately only if admin disabled email verification
                .emailVerified(!requireVerification)
                .build();

        user.getRoles().add(studentRole);
        User savedUser = userRepository.save(user);

        // Initialize progress & portfolio records (strict zero baselines)
        StudentProgress progress = StudentProgress.builder()
                .user(savedUser)
                .problemsSolved(0)
                .problemsAttempted(0)
                .streakDays(0)
                .accuracyPercent(0.0)
                .codingScore(0.0)
                .aptitudeScore(0.0)
                .mockInterviewScore(0.0)
                .placementReadiness(0.0)
                .strongTopics("")
                .weakTopics("")
                .weeklyActivityJson("[]")
                .build();
        progressRepository.save(progress);

        Portfolio portfolio = Portfolio.builder()
                .user(savedUser)
                .dsaScore(0.0)
                .aptitudeScore(0.0)
                .mockInterviewScore(0.0)
                .placementReadinessScore(0.0)
                .profileStrength("Getting Started")
                .topSkills("")
                .weakTopics("")
                .resumeSuggestions("")
                .build();
        portfolioRepository.save(portfolio);

        log.info("Registered new user '{}' with pending email verification.", savedUser.getUsername());
        return savedUser;
    }

    @Override
    @Transactional
    public boolean sendVerificationOtp(String email) {
        return sendVerificationOtpWithResult(email).sent();
    }

    @Override
    @Transactional
    public EmailSendResult sendVerificationOtpWithResult(String email) {
        String normalizedEmail = email != null ? email.trim().toLowerCase() : "";
        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (optionalUser.isEmpty()) {
            return EmailSendResult.failure(emailService.isMailConfigured(), "Account record was not found.");
        }
        User user = optionalUser.get();
        if (user.isEmailVerified()) {
            return EmailSendResult.failure(emailService.isMailConfigured(), "This email address is already verified.");
        }

        String otp = otpService.generateAndSaveOtp(normalizedEmail, TokenType.EMAIL_VERIFICATION);
        return emailService.sendVerificationEmailWithResult(normalizedEmail, otp, user.getFullName());
    }

    @Override
    @Transactional
    public boolean verifyEmail(String email, String otp) {
        return verifyEmailWithResult(email, otp).isSuccess();
    }

    @Override
    @Transactional
    public OtpValidationResult verifyEmailWithResult(String email, String otp) {
        if (email == null || otp == null) return OtpValidationResult.INVALID;
        String normalizedEmail = email.trim().toLowerCase();

        OtpValidationResult result = otpService.validateOtp(normalizedEmail, otp.trim(), TokenType.EMAIL_VERIFICATION);
        if (!result.isSuccess()) {
            log.warn("Email verification failed for domain @{}: {}", getDomain(normalizedEmail), result.getMessage());
            return result;
        }

        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (optionalUser.isEmpty()) {
            return OtpValidationResult.NOT_FOUND;
        }

        User user = optionalUser.get();
        user.setEmailVerified(true);
        user.setEnabled(true);
        userRepository.save(user);

        try {
            activityService.recordActivity(user, "EMAIL_VERIFIED",
                    "Email Verified Successfully",
                    "Your account has been verified and fully activated.",
                    "bi-check-circle-fill", "VERIFIED", user.getId());
        } catch (Exception e) {
            log.debug("Activity recording skipped for verification: {}", e.getMessage());
        }

        log.info("User '{}' successfully verified email address.", user.getUsername());
        return OtpValidationResult.SUCCESS;
    }

    @Override
    @Transactional
    public boolean resendVerificationOtp(String email) {
        return resendVerificationOtpWithResult(email).sent();
    }

    @Override
    @Transactional
    public EmailSendResult resendVerificationOtpWithResult(String email) {
        if (email == null || email.trim().isEmpty()) {
            return EmailSendResult.failure(emailService.isMailConfigured(), "Email address is required.");
        }
        String normalizedIdentifier = email.trim().toLowerCase();

        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(normalizedIdentifier)
                .or(() -> userRepository.findByUsernameIgnoreCase(normalizedIdentifier));
        if (optionalUser.isEmpty()) {
            return EmailSendResult.failure(emailService.isMailConfigured(), "Pending account not found.");
        }

        User user = optionalUser.get();
        if (user.isEmailVerified()) {
            return EmailSendResult.failure(emailService.isMailConfigured(), "This account is already verified. Please sign in.");
        }

        String targetEmail = user.getEmail() != null ? user.getEmail().trim().toLowerCase() : normalizedIdentifier;
        return otpService.resendOtpWithResult(targetEmail, TokenType.EMAIL_VERIFICATION, user.getFullName());
    }

    @Override
    @Transactional
    public boolean initiatePasswordReset(String email) {
        return initiatePasswordResetWithResult(email).sent();
    }

    @Override
    @Transactional
    public EmailSendResult initiatePasswordResetWithResult(String email) {
        if (email == null || email.isBlank()) {
            return EmailSendResult.failure(emailService.isMailConfigured(), null);
        }
        String normalizedEmail = email.trim().toLowerCase();

        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .or(() -> userRepository.findByUsernameIgnoreCase(normalizedEmail));
        if (optionalUser.isEmpty()) {
            log.info("Password reset requested for non-existing identifier in domain @{}", getDomain(normalizedEmail));
            return EmailSendResult.failure(emailService.isMailConfigured(), null);
        }

        User user = optionalUser.get();
        return otpService.resendOtpWithResult(user.getEmail(), TokenType.PASSWORD_RESET, user.getFullName());
    }

    @Override
    @Transactional
    public boolean verifyPasswordResetOtp(String email, String otp) {
        return verifyPasswordResetOtpWithResult(email, otp).isSuccess();
    }

    @Override
    @Transactional
    public OtpValidationResult verifyPasswordResetOtpWithResult(String email, String otp) {
        if (email == null || otp == null) return OtpValidationResult.INVALID;
        String normalizedEmail = email.trim().toLowerCase();

        return otpService.validateOtp(normalizedEmail, otp.trim(), TokenType.PASSWORD_RESET);
    }

    @Override
    @Transactional
    public boolean resetPassword(String email, String newPassword) {
        if (email == null || newPassword == null || newPassword.length() < 6) return false;
        String normalizedEmail = email.trim().toLowerCase();

        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (optionalUser.isEmpty()) {
            return false;
        }

        User user = optionalUser.get();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        otpService.invalidateTokens(normalizedEmail, TokenType.PASSWORD_RESET);

        try {
            activityService.recordActivity(user, "PASSWORD_RESET",
                    "Password Changed",
                    "Your account password was successfully reset.",
                    "bi-shield-lock-fill", "SECURITY", user.getId());
        } catch (Exception e) {
            log.debug("Activity recording skipped for password reset: {}", e.getMessage());
        }

        log.info("Password successfully reset for user '{}'", user.getUsername());
        return true;
    }

    @Override
    @Transactional
    public boolean resetPasswordWithToken(String email, String resetToken, String newPassword) {
        if (email == null || resetToken == null || newPassword == null || newPassword.length() < 6) {
            return false;
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (!otpService.consumeResetToken(normalizedEmail, resetToken)) {
            log.warn("Invalid or already consumed reset token for domain @{}", getDomain(normalizedEmail));
            return false;
        }
        return resetPassword(normalizedEmail, newPassword);
    }

    @Override
    @Transactional
    public void manualVerifyUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        user.setEmailVerified(true);
        user.setEnabled(true);
        userRepository.save(user);
        log.info("Administrator manually verified user #{}", userId);
    }

    @Override
    @Transactional
    public void deleteStudentAccount(Long targetUserId, String currentAdminUsername) {
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("User account not found with ID: " + targetUserId));

        // 1. Validate caller admin
        User currentAdmin = userRepository.findByUsername(currentAdminUsername)
                .or(() -> userRepository.findByEmail(currentAdminUsername))
                .orElseThrow(() -> new IllegalStateException("Authentication failed: Current administrator not found."));

        // 2. Prevent self-deletion
        if (targetUser.getId().equals(currentAdmin.getId())) {
            throw new IllegalStateException("Security Rule: You cannot delete your own administrator account.");
        }

        // 3. Prevent deleting any administrator account
        boolean isTargetAdmin = targetUser.getRoles().stream()
                .anyMatch(r -> "ROLE_ADMIN".equalsIgnoreCase(r.getName()));
        if (isTargetAdmin) {
            throw new IllegalStateException("Security Rule: Administrator accounts cannot be deleted. Only student accounts are eligible for deletion.");
        }

        // 4. Ensure at least one active administrator remains
        long activeAdminCount = userRepository.findAll().stream()
                .filter(u -> u.isEnabled() && u.getRoles().stream().anyMatch(r -> "ROLE_ADMIN".equalsIgnoreCase(r.getName())))
                .count();
        if (activeAdminCount <= 1 && isTargetAdmin) {
            throw new IllegalStateException("Security Rule: The last active administrator account cannot be deleted.");
        }

        // 5. Clean up associated account records safely within transaction without affecting other users or shared papers
        purgeStudentAccountData(targetUser);
        log.info("Administrator '{}' successfully deleted student account #{}", currentAdminUsername, targetUserId);
    }

    @Override
    @Transactional
    public void deleteOwnStudentAccount(Long userId, String currentPassword, String confirmationText) {
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User account not found with ID: " + userId));

        if (isAdminUser(targetUser)) {
            throw new IllegalStateException("Security Rule: Administrator accounts cannot be self-deleted.");
        }
        if (confirmationText == null || !"DELETE".equals(confirmationText.trim())) {
            throw new IllegalArgumentException("Confirmation failed: Please type DELETE in uppercase to confirm account deletion.");
        }
        if (currentPassword == null || currentPassword.isEmpty()
                || !passwordEncoder.matches(currentPassword, targetUser.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        purgeStudentAccountData(targetUser);
        log.info("Student '{}' (#{}) permanently deleted their own account.", targetUser.getUsername(), userId);
    }

    private void purgeStudentAccountData(User targetUser) {
        Long targetUserId = targetUser.getId();
        try {
            // Delete verification OTP tokens belonging to this account's email (case-insensitive)
            tokenRepository.deleteAllByEmailIgnoreCase(targetUser.getEmail());

            // Delete portfolio & progress belonging to this account
            portfolioRepository.findByUserId(targetUserId).ifPresent(portfolioRepository::delete);
            progressRepository.findByUserId(targetUserId).ifPresent(progressRepository::delete);

            // Delete user activities
            userActivityRepository.deleteByUserId(targetUserId);

            // Delete submissions belonging only to this student
            submissionRepository.deleteAll(submissionRepository.findByUserIdOrderBySubmittedAtDesc(targetUserId));

            // Delete aptitude results belonging only to this student
            aptitudeResultRepository.deleteAll(aptitudeResultRepository.findByUserIdOrderByCompletedAtDesc(targetUserId));

            // Delete mock interviews belonging only to this student
            mockInterviewRepository.deleteAll(mockInterviewRepository.findByUserIdOrderByDateDesc(targetUserId));

            // Preserve paper generation request audit rows by clearing user attribution
            List<com.placement.dsa.entity.PaperGenerationRequest> userPaperRequests =
                    paperGenerationRequestRepository.findByUserIdOrderByCreatedAtDesc(targetUserId);
            if (!userPaperRequests.isEmpty()) {
                userPaperRequests.forEach(req -> req.setUser(null));
                paperGenerationRequestRepository.saveAll(userPaperRequests);
            }

            // Preserve published or admin-curated academic papers by clearing createdBy; purge only unpublished private drafts
            List<com.placement.dsa.entity.AcademicPaper> userPapers =
                    academicPaperRepository.findByCreatedByIdOrderByCreatedAtDesc(targetUserId);
            if (!userPapers.isEmpty()) {
                List<com.placement.dsa.entity.AcademicPaper> papersToPreserve = new java.util.ArrayList<>();
                List<com.placement.dsa.entity.AcademicPaper> draftPapersToDelete = new java.util.ArrayList<>();
                for (com.placement.dsa.entity.AcademicPaper paper : userPapers) {
                    if (paper.isAdminPublished() || paper.isPublished()) {
                        paper.setCreatedBy(null);
                        papersToPreserve.add(paper);
                    } else {
                        draftPapersToDelete.add(paper);
                    }
                }
                if (!papersToPreserve.isEmpty()) {
                    academicPaperRepository.saveAll(papersToPreserve);
                }
                if (!draftPapersToDelete.isEmpty()) {
                    academicPaperRepository.deleteAll(draftPapersToDelete);
                }
            }

            // Delete user badges
            userBadgeRepository.deleteAll(userBadgeRepository.findByUserId(targetUserId));

            // Delete question history
            userQuestionHistoryRepository.deleteByUserId(targetUserId);

            // Delete AI assistant conversations belonging only to this student
            if (aiConversationRepository != null) {
                aiConversationRepository.deleteAll(aiConversationRepository.findByUserIdOrderByUpdatedAtDescIdDesc(targetUserId));
            }

            // Clear role mappings
            targetUser.getRoles().clear();
            userRepository.save(targetUser);

            // Delete user record (allows email/username re-registration cleanly)
            userRepository.delete(targetUser);
        } catch (Exception e) {
            log.error("Failed to purge student account #{}: {}", targetUserId, e.getMessage(), e);
            throw new RuntimeException("Could not delete student account: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> searchAndFilterUsers(String search, String verificationStatus, String accountStatus) {
        List<User> users = userRepository.findAllWithRolesOrderByIdDesc();

        return users.stream()
                .filter(u -> {
                    if (search == null || search.trim().isEmpty()) return true;
                    String q = search.trim().toLowerCase();
                    boolean matchName = u.getFullName() != null && u.getFullName().toLowerCase().contains(q);
                    boolean matchUser = u.getUsername() != null && u.getUsername().toLowerCase().contains(q);
                    boolean matchEmail = u.getEmail() != null && u.getEmail().toLowerCase().contains(q);
                    return matchName || matchUser || matchEmail;
                })
                .filter(u -> {
                    if (verificationStatus == null || verificationStatus.trim().isEmpty() || "ALL".equalsIgnoreCase(verificationStatus)) {
                        return true;
                    }
                    if ("VERIFIED".equalsIgnoreCase(verificationStatus)) {
                        return u.isEmailVerified();
                    }
                    if ("PENDING".equalsIgnoreCase(verificationStatus)) {
                        return !u.isEmailVerified();
                    }
                    return true;
                })
                .filter(u -> {
                    if (accountStatus == null || accountStatus.trim().isEmpty() || "ALL".equalsIgnoreCase(accountStatus)) {
                        return true;
                    }
                    if ("ACTIVE".equalsIgnoreCase(accountStatus)) {
                        return u.isEnabled();
                    }
                    if ("DISABLED".equalsIgnoreCase(accountStatus)) {
                        return !u.isEnabled();
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        if (username == null) return Optional.empty();
        String trimmed = username.trim();
        return userRepository.findByUsername(trimmed)
                .or(() -> userRepository.findByUsernameIgnoreCase(trimmed));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        String normalized = email != null ? email.trim().toLowerCase() : "";
        return userRepository.findByEmail(normalized)
                .or(() -> userRepository.findByEmailIgnoreCase(normalized));
    }

    @Override
    @Transactional(readOnly = true)
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return userRepository.findByUsername("student").orElseGet(() -> userRepository.findAll().stream().findFirst().orElse(null));
        }
        String name = auth.getName() != null ? auth.getName().trim() : "";
        if (name.isEmpty()) {
            return null;
        }
        List<User> matches = userRepository.findByUsernameOrEmailWithRoles(name);
        if (matches.isEmpty()) {
            return null;
        }
        if (matches.size() == 1) {
            return matches.get(0);
        }
        for (User candidate : matches) {
            if (name.equals(candidate.getUsername())) {
                return candidate;
            }
        }
        for (User candidate : matches) {
            if (name.equalsIgnoreCase(candidate.getUsername())) {
                return candidate;
            }
        }
        return matches.get(0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAllWithRolesOrderByIdDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getRecentUsers(int limit) {
        int safeLimit = Math.max(1, limit);
        if (safeLimit <= 5) {
            return userRepository.findTop5ByOrderByIdDesc();
        }
        return getAllUsers().stream().limit(safeLimit).toList();
    }

    @Override
    @Transactional
    public User updateUserProfile(Long userId, User updatedData) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        if (updatedData.getFullName() != null) user.setFullName(updatedData.getFullName());
        if (updatedData.getCollege() != null) user.setCollege(updatedData.getCollege());
        if (updatedData.getDegree() != null) user.setDegree(updatedData.getDegree());
        if (updatedData.getGraduationYear() != null) user.setGraduationYear(updatedData.getGraduationYear());
        if (updatedData.getPreferredLanguage() != null) user.setPreferredLanguage(updatedData.getPreferredLanguage());

        User savedUser = userRepository.save(user);

        activityService.recordActivity(savedUser, "PROFILE_UPDATED",
                "Updated Placement Profile",
                "Updated career details and technical preferences.",
                "bi-person-circle", "UPDATED", savedUser.getId());

        return savedUser;
    }

    @Override
    @Transactional
    public User updateStudentProfile(Long userId, AccountProfileDto profileDto) {
        return updateStudentProfileAndPreferences(userId, profileDto, null);
    }

    @Override
    @Transactional
    public User updateStudentPreferences(Long userId, AccountPreferencesDto preferencesDto) {
        return updateStudentProfileAndPreferences(userId, null, preferencesDto);
    }

    @Override
    @Transactional
    public User updateStudentProfileAndPreferences(Long userId, AccountProfileDto profileDto, AccountPreferencesDto preferencesDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        if (profileDto != null) {
            String fullName = trimToNull(profileDto.getFullName());
            if (fullName == null || fullName.length() < 2) {
                throw new IllegalArgumentException("Full Name must be at least 2 characters.");
            }
            user.setFullName(fullName);
            user.setCollege(trimToNull(profileDto.getCollege()));
            user.setDegree(trimToNull(profileDto.getDegree()));
            user.setGraduationYear(profileDto.getGraduationYear());
            user.setTargetRole(trimToNull(profileDto.getTargetRole()));
            user.setBio(trimToNull(profileDto.getBio()));
            user.setGithubUrl(sanitizeOptionalHttpUrl(profileDto.getGithubUrl(), "GitHub URL"));
            user.setLinkedinUrl(sanitizeOptionalHttpUrl(profileDto.getLinkedinUrl(), "LinkedIn URL"));
        }

        if (preferencesDto != null) {
            String lang = trimToNull(preferencesDto.getPreferredLanguage());
            if (lang != null && Set.of("Java", "Python", "C++", "C").contains(lang)) {
                user.setPreferredLanguage(lang);
            }
            Integer goal = preferencesDto.getDailyProblemGoal();
            if (goal != null) {
                user.setDailyProblemGoal(Math.min(20, Math.max(1, goal)));
            }
            String diff = trimToNull(preferencesDto.getDefaultDifficulty());
            if (diff != null && Set.of("Easy", "Medium", "Hard").contains(diff)) {
                user.setDefaultDifficulty(diff);
            }
            user.setEmailNotifications(preferencesDto.isEmailNotifications());
            user.setPortfolioPublic(preferencesDto.isPortfolioPublic());
        }

        User savedUser = userRepository.save(user);
        String title = (profileDto != null && preferencesDto == null) ? "Updated Profile Information"
                : (profileDto == null && preferencesDto != null) ? "Updated Practice Preferences"
                : "Updated Account Profile & Preferences";
        String desc = (profileDto != null && preferencesDto == null)
                ? "Updated personal profile, bio, and academic links."
                : "Updated study goals, coding preferences, and notifications.";
        activityService.recordActivity(savedUser, "PROFILE_UPDATED", title, desc,
                "bi-person-circle", "UPDATED", savedUser.getId());
        return savedUser;
    }

    @Override
    @Transactional
    public User updateAdminProfile(Long userId, AdminProfileDto adminProfileDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        if (!isAdminUser(user)) {
            throw new IllegalStateException("Administrator privileges required to update admin profile.");
        }
        String fullName = trimToNull(adminProfileDto.getFullName());
        if (fullName == null || fullName.length() < 2) {
            throw new IllegalArgumentException("Full Name must be at least 2 characters.");
        }
        user.setFullName(fullName);
        user.setDesignation(trimToNull(adminProfileDto.getDesignation()));
        user.setBio(trimToNull(adminProfileDto.getBio()));

        User saved = userRepository.save(user);
        activityService.recordActivity(saved, "ADMIN_PROFILE_UPDATED",
                "Updated Admin Profile",
                "Updated administrator profile details and designation.",
                "bi-shield-check", "UPDATED", saved.getId());
        return saved;
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword, String confirmPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        if (currentPassword == null || currentPassword.isEmpty()
                || !passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        int minLength = isAdminUser(user) ? 8 : 6;
        if (newPassword == null || newPassword.length() < minLength) {
            throw new IllegalArgumentException("New password must be at least " + minLength + " characters long.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("New password and confirm password do not match.");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("New password must be different from your current password.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        activityService.recordActivity(user, "PASSWORD_CHANGED",
                "Password Changed",
                "Updated account password securely from Account Settings.",
                "bi-shield-lock-fill", "SECURITY", user.getId());
        log.info("User '{}' updated account password.", user.getUsername());
    }

    @Override
    @Transactional
    public EmailSendResult initiateEmailChange(Long userId, String newEmail, String currentPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        if (currentPassword == null || currentPassword.isEmpty()
                || !passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        String normalizedEmail = newEmail != null ? newEmail.trim().toLowerCase() : "";
        if (normalizedEmail.isEmpty() || !normalizedEmail.contains("@") || normalizedEmail.contains(" ")) {
            throw new IllegalArgumentException("Please enter a valid new email address.");
        }
        if (normalizedEmail.equalsIgnoreCase(user.getEmail())) {
            throw new IllegalArgumentException("New email address must be different from your current email.");
        }
        if (userRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException("An account with email '" + normalizedEmail + "' is already registered.");
        }

        return otpService.resendOtpWithResult(normalizedEmail, TokenType.EMAIL_VERIFICATION, user.getFullName());
    }

    @Override
    @Transactional
    public OtpValidationResult confirmEmailChange(Long userId, String newEmail, String otp) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        String normalizedEmail = newEmail != null ? newEmail.trim().toLowerCase() : "";
        if (normalizedEmail.isEmpty() || !normalizedEmail.contains("@")) {
            return OtpValidationResult.INVALID;
        }
        Optional<User> collision = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (collision.isPresent() && !collision.get().getId().equals(userId)) {
            throw new IllegalArgumentException("An account with email '" + normalizedEmail + "' is already registered.");
        }

        OtpValidationResult result = otpService.validateOtp(normalizedEmail, otp != null ? otp.trim() : "", TokenType.EMAIL_VERIFICATION);
        if (result.isSuccess()) {
            user.setEmail(normalizedEmail);
            user.setEmailVerified(true);
            userRepository.save(user);
            activityService.recordActivity(user, "EMAIL_CHANGED",
                    "Email Address Updated",
                    "Verified and updated primary account email address.",
                    "bi-envelope-check-fill", "SECURITY", user.getId());
            log.info("User '{}' verified and switched primary email domain @{}.", user.getUsername(), getDomain(normalizedEmail));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveAdmins() {
        return userRepository.countActiveAdmins();
    }

    private boolean isAdminUser(User user) {
        return user != null && user.getRoles().stream()
                .anyMatch(r -> "ROLE_ADMIN".equalsIgnoreCase(r.getName()));
    }

    private boolean isRegistrationEnabled() {
        return systemSettingService == null || systemSettingService.isRegistrationEnabled();
    }

    private boolean isEmailVerificationRequired() {
        return systemSettingService == null || systemSettingService.isEmailVerificationRequired();
    }

    private String trimToNull(String val) {
        if (val == null) return null;
        String trimmed = val.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String sanitizeOptionalHttpUrl(String rawUrl, String fieldName) {
        String clean = trimToNull(rawUrl);
        if (clean == null) {
            return null;
        }
        String lower = clean.toLowerCase();
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            throw new IllegalArgumentException(fieldName + " must start with http:// or https://.");
        }
        return clean;
    }

    @Override
    @Transactional
    public void toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        boolean isAdmin = user.getRoles().stream()
                .anyMatch(r -> "ROLE_ADMIN".equalsIgnoreCase(r.getName()));
        if (isAdmin && user.isEnabled()) {
            throw new IllegalStateException("Security Rule: Administrator accounts cannot be disabled.");
        }
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void addXpAndStreak(Long userId, int xpAmount) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setXp((user.getXp() != null ? user.getXp() : 0) + xpAmount);
            userRepository.save(user);
        }
    }

    private String getDomain(String email) {
        if (email == null || !email.contains("@")) return "unknown";
        return email.substring(email.indexOf("@") + 1);
    }
}
