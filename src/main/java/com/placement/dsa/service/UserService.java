package com.placement.dsa.service;

import com.placement.dsa.dto.AccountPreferencesDto;
import com.placement.dsa.dto.AccountProfileDto;
import com.placement.dsa.dto.AdminProfileDto;
import com.placement.dsa.dto.UserRegistrationDto;
import com.placement.dsa.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User registerUser(UserRegistrationDto registrationDto);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    User getCurrentUser();
    List<User> getAllUsers();
    List<User> getRecentUsers(int limit);
    User updateUserProfile(Long userId, User updatedData);
    User updateStudentProfile(Long userId, AccountProfileDto profileDto);
    User updateStudentPreferences(Long userId, AccountPreferencesDto preferencesDto);
    User updateStudentProfileAndPreferences(Long userId, AccountProfileDto profileDto, AccountPreferencesDto preferencesDto);
    User updateAdminProfile(Long userId, AdminProfileDto adminProfileDto);
    void changePassword(Long userId, String currentPassword, String newPassword, String confirmPassword);
    EmailSendResult initiateEmailChange(Long userId, String newEmail, String currentPassword);
    OtpValidationResult confirmEmailChange(Long userId, String newEmail, String otp);
    void deleteOwnStudentAccount(Long userId, String currentPassword, String confirmationText);
    long countActiveAdmins();
    void toggleUserStatus(Long userId);
    void addXpAndStreak(Long userId, int xpAmount);

    boolean sendVerificationOtp(String email);
    EmailSendResult sendVerificationOtpWithResult(String email);
    boolean verifyEmail(String email, String otp);
    OtpValidationResult verifyEmailWithResult(String email, String otp);
    boolean resendVerificationOtp(String email);
    EmailSendResult resendVerificationOtpWithResult(String email);
    boolean initiatePasswordReset(String email);
    EmailSendResult initiatePasswordResetWithResult(String email);
    boolean verifyPasswordResetOtp(String email, String otp);
    OtpValidationResult verifyPasswordResetOtpWithResult(String email, String otp);
    boolean resetPassword(String email, String newPassword);
    boolean resetPasswordWithToken(String email, String resetToken, String newPassword);
    void manualVerifyUser(Long userId);
    void deleteStudentAccount(Long targetUserId, String currentAdminUsername);
    List<User> searchAndFilterUsers(String search, String verificationStatus, String accountStatus);
}
