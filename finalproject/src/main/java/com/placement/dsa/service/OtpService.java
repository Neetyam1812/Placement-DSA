package com.placement.dsa.service;

import com.placement.dsa.entity.TokenType;
import com.placement.dsa.entity.VerificationToken;

import java.util.Optional;

public interface OtpService {
    String generateAndSaveOtp(String email, TokenType tokenType);
    OtpValidationResult validateOtp(String email, String token, TokenType tokenType);
    boolean resendOtp(String email, TokenType tokenType, String fullName);
    EmailSendResult resendOtpWithResult(String email, TokenType tokenType, String fullName);
    Optional<VerificationToken> getLatestToken(String email, TokenType tokenType);
    long getCooldownRemainingSeconds(String email, TokenType tokenType);
    long getExpiryRemainingSeconds(String email, TokenType tokenType);
    String createResetAuthorizationToken(String email);
    boolean isValidResetToken(String email, String token);
    boolean consumeResetToken(String email, String token);
    void invalidateTokens(String email, TokenType tokenType);
}
