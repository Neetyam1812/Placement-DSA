package com.placement.dsa.service;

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
    User updateUserProfile(Long userId, User updatedData);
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
