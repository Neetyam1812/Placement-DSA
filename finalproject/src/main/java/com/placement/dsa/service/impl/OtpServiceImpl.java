package com.placement.dsa.service.impl;

import com.placement.dsa.entity.TokenType;
import com.placement.dsa.entity.VerificationToken;
import com.placement.dsa.repository.VerificationTokenRepository;
import com.placement.dsa.service.EmailSendResult;
import com.placement.dsa.service.EmailService;
import com.placement.dsa.service.OtpService;
import com.placement.dsa.service.OtpValidationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class OtpServiceImpl implements OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpServiceImpl.class);
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final int MAX_ATTEMPTS = 5;
    private static final int RESEND_COOLDOWN_SECONDS = 60;
    private static final int RESET_SESSION_MARKER = -1;

    private final VerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final TransactionTemplate transactionTemplate;
    private final SecureRandom secureRandom = new SecureRandom();
    private final ConcurrentHashMap<String, ReentrantLock> locks = new ConcurrentHashMap<>();

    public OtpServiceImpl(VerificationTokenRepository tokenRepository,
                          EmailService emailService,
                          PlatformTransactionManager transactionManager) {
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    private ReentrantLock lockFor(String normalizedEmail, TokenType tokenType) {
        return locks.computeIfAbsent(normalizedEmail + ":" + tokenType.name(), k -> new ReentrantLock());
    }

    @Override
    public String generateAndSaveOtp(String email, TokenType tokenType) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email address is required.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        ReentrantLock lock = lockFor(normalizedEmail, tokenType);
        lock.lock();
        try {
            return transactionTemplate.execute(status -> generateAndSaveOtpTx(normalizedEmail, tokenType));
        } finally {
            lock.unlock();
        }
    }

    private String generateAndSaveOtpTx(String normalizedEmail, TokenType tokenType) {
        tokenRepository.invalidateAllUnused(normalizedEmail, tokenType);

        int code = 100000 + secureRandom.nextInt(900000);
        String otp = String.valueOf(code);
        String tokenHash = sha256Hex(otp);

        VerificationToken verificationToken = VerificationToken.builder()
                .email(normalizedEmail)
                .token(tokenHash)
                .tokenHash(tokenHash)
                .tokenType(tokenType)
                .expiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES))
                .used(false)
                .attempts(0)
                .createdAt(LocalDateTime.now())
                .build();

        tokenRepository.saveAndFlush(verificationToken);
        log.info("Generated hashed {} OTP token for recipient domain @{}", tokenType, getDomain(normalizedEmail));
        return otp;
    }

    @Override
    public OtpValidationResult validateOtp(String email, String token, TokenType tokenType) {
        if (email == null || email.isBlank() || token == null || token.isBlank()) {
            return OtpValidationResult.INVALID;
        }
        String normalizedEmail = email.trim().toLowerCase();
        String normalizedToken = token.trim();
        if (normalizedToken.length() > 12) {
            return OtpValidationResult.INVALID;
        }

        ReentrantLock lock = lockFor(normalizedEmail, tokenType);
        lock.lock();
        try {
            return transactionTemplate.execute(status -> validateOtpTx(normalizedEmail, normalizedToken, tokenType));
        } finally {
            lock.unlock();
        }
    }

    private OtpValidationResult validateOtpTx(String normalizedEmail, String normalizedToken, TokenType tokenType) {
        Optional<VerificationToken> optionalToken = tokenRepository
                .findTopByEmailAndTokenTypeAndUsedFalseOrderByCreatedAtDesc(normalizedEmail, tokenType);

        if (optionalToken.isEmpty()) {
            return OtpValidationResult.NOT_FOUND;
        }

        VerificationToken vt = optionalToken.get();

        if (vt.getAttempts() == RESET_SESSION_MARKER) {
            return OtpValidationResult.NOT_FOUND;
        }

        if (vt.isExpired()) {
            tokenRepository.markUsedIfUnused(vt.getId());
            log.info("{} OTP for recipient domain @{} has expired.", tokenType, getDomain(normalizedEmail));
            return OtpValidationResult.EXPIRED;
        }

        if (vt.getAttempts() >= MAX_ATTEMPTS) {
            tokenRepository.markUsedIfUnused(vt.getId());
            log.warn("{} OTP attempt limit exceeded for recipient domain @{}.", tokenType, getDomain(normalizedEmail));
            return OtpValidationResult.MAX_ATTEMPTS_EXCEEDED;
        }

        String inputHash = sha256Hex(normalizedToken);
        String storedHash = vt.getTokenHash() != null ? vt.getTokenHash() : vt.getToken();
        boolean matchesToken = normalizedToken.matches("\\d{6}")
                && constantTimeEquals(storedHash, inputHash);

        if (!matchesToken) {
            int updatedAttempts = vt.getAttempts() + 1;
            vt.setAttempts(updatedAttempts);
            if (updatedAttempts >= MAX_ATTEMPTS) {
                vt.setUsed(true);
                tokenRepository.saveAndFlush(vt);
                log.warn("{} OTP invalidated due to maximum failed attempts for recipient domain @{}.",
                        tokenType, getDomain(normalizedEmail));
                return OtpValidationResult.MAX_ATTEMPTS_EXCEEDED;
            }
            tokenRepository.saveAndFlush(vt);
            return OtpValidationResult.INVALID;
        }

        int updatedRows = tokenRepository.markUsedIfUnused(vt.getId());
        if (updatedRows != 1) {
            log.warn("Concurrent OTP replay blocked for {} on domain @{}.", tokenType, getDomain(normalizedEmail));
            return OtpValidationResult.NOT_FOUND;
        }

        log.info("{} OTP successfully validated and marked used for recipient domain @{}.",
                tokenType, getDomain(normalizedEmail));
        return OtpValidationResult.SUCCESS;
    }

    @Override
    public boolean resendOtp(String email, TokenType tokenType, String fullName) {
        return resendOtpWithResult(email, tokenType, fullName).sent();
    }

    @Override
    public EmailSendResult resendOtpWithResult(String email, TokenType tokenType, String fullName) {
        if (email == null || email.isBlank()) {
            return EmailSendResult.failure(emailService.isMailConfigured(), "A valid email address is required.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        ReentrantLock lock = lockFor(normalizedEmail, tokenType);
        lock.lock();
        try {
            final long[] waitSeconds = {0L};
            String otp = transactionTemplate.execute(status -> {
                Optional<VerificationToken> latest = tokenRepository
                        .findTopByEmailAndTokenTypeOrderByCreatedAtDesc(normalizedEmail, tokenType);
                if (latest.isPresent()
                        && latest.get().getAttempts() != RESET_SESSION_MARKER
                        && latest.get().getCreatedAt() != null) {
                    LocalDateTime cooldownEnd = latest.get().getCreatedAt().plusSeconds(RESEND_COOLDOWN_SECONDS);
                    LocalDateTime now = LocalDateTime.now();
                    if (now.isBefore(cooldownEnd)) {
                        waitSeconds[0] = Math.max(1L, Duration.between(now, cooldownEnd).getSeconds());
                        log.warn("Resend {} OTP throttled: cooldown active for recipient domain @{}",
                                tokenType, getDomain(normalizedEmail));
                        return null;
                    }
                }
                return generateAndSaveOtpTx(normalizedEmail, tokenType);
            });

            if (otp == null) {
                return EmailSendResult.failure(
                        emailService.isMailConfigured(),
                        "Please wait " + waitSeconds[0] + " seconds before requesting another verification code."
                );
            }

            if (tokenType == TokenType.EMAIL_VERIFICATION) {
                return emailService.sendVerificationEmailWithResult(normalizedEmail, otp, fullName);
            } else {
                return emailService.sendPasswordResetEmailWithResult(normalizedEmail, otp, fullName);
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Optional<VerificationToken> getLatestToken(String email, TokenType tokenType) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return tokenRepository.findTopByEmailAndTokenTypeAndUsedFalseOrderByCreatedAtDesc(
                email.trim().toLowerCase(), tokenType);
    }

    @Override
    public long getCooldownRemainingSeconds(String email, TokenType tokenType) {
        if (email == null || email.isBlank()) {
            return 0L;
        }
        Optional<VerificationToken> latest = tokenRepository
                .findTopByEmailAndTokenTypeOrderByCreatedAtDesc(email.trim().toLowerCase(), tokenType);
        if (latest.isEmpty() || latest.get().getCreatedAt() == null || latest.get().getAttempts() == RESET_SESSION_MARKER) {
            return 0L;
        }
        LocalDateTime cooldownEnd = latest.get().getCreatedAt().plusSeconds(RESEND_COOLDOWN_SECONDS);
        LocalDateTime now = LocalDateTime.now();
        return now.isBefore(cooldownEnd) ? Math.max(0L, Duration.between(now, cooldownEnd).getSeconds()) : 0L;
    }

    @Override
    public long getExpiryRemainingSeconds(String email, TokenType tokenType) {
        if (email == null || email.isBlank()) {
            return 0L;
        }
        Optional<VerificationToken> latest = tokenRepository
                .findTopByEmailAndTokenTypeAndUsedFalseOrderByCreatedAtDesc(email.trim().toLowerCase(), tokenType);
        if (latest.isEmpty() || latest.get().getExpiresAt() == null || latest.get().getAttempts() == RESET_SESSION_MARKER) {
            return 0L;
        }
        LocalDateTime now = LocalDateTime.now();
        return now.isBefore(latest.get().getExpiresAt())
                ? Math.max(0L, Duration.between(now, latest.get().getExpiresAt()).getSeconds())
                : 0L;
    }

    @Override
    public String createResetAuthorizationToken(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email address is required.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        ReentrantLock lock = lockFor(normalizedEmail, TokenType.PASSWORD_RESET);
        lock.lock();
        try {
            return transactionTemplate.execute(status -> {
                tokenRepository.invalidateAllUnused(normalizedEmail, TokenType.PASSWORD_RESET);

                byte[] randomBytes = new byte[32];
                secureRandom.nextBytes(randomBytes);
                String rawSessionToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
                String tokenHash = sha256Hex(rawSessionToken);

                VerificationToken grant = VerificationToken.builder()
                        .email(normalizedEmail)
                        .token(tokenHash)
                        .tokenHash(tokenHash)
                        .tokenType(TokenType.PASSWORD_RESET)
                        .expiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES))
                        .used(false)
                        .attempts(RESET_SESSION_MARKER)
                        .createdAt(LocalDateTime.now())
                        .build();

                tokenRepository.saveAndFlush(grant);
                return rawSessionToken;
            });
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean isValidResetToken(String email, String token) {
        if (email == null || email.isBlank() || token == null || token.isBlank()) {
            return false;
        }
        String normalizedEmail = email.trim().toLowerCase();
        String trimmedToken = token.trim();
        if (trimmedToken.matches("\\d{6}") || trimmedToken.length() < 20) {
            return false;
        }

        String tokenHash = sha256Hex(trimmedToken);
        return tokenRepository.findByTokenHashAndTokenTypeAndUsedFalse(tokenHash, TokenType.PASSWORD_RESET)
                .filter(vt -> vt.getEmail().equalsIgnoreCase(normalizedEmail)
                        && vt.getAttempts() == RESET_SESSION_MARKER
                        && !vt.isExpired()
                        && !vt.isUsed())
                .isPresent();
    }

    @Override
    public boolean consumeResetToken(String email, String token) {
        if (email == null || email.isBlank() || token == null || token.isBlank()) {
            return false;
        }
        String normalizedEmail = email.trim().toLowerCase();
        String trimmedToken = token.trim();
        if (trimmedToken.matches("\\d{6}") || trimmedToken.length() < 20) {
            return false;
        }

        ReentrantLock lock = lockFor(normalizedEmail, TokenType.PASSWORD_RESET);
        lock.lock();
        try {
            return Boolean.TRUE.equals(transactionTemplate.execute(status -> {
                String tokenHash = sha256Hex(trimmedToken);
                Optional<VerificationToken> opt = tokenRepository
                        .findByTokenHashAndTokenTypeAndUsedFalse(tokenHash, TokenType.PASSWORD_RESET);
                if (opt.isEmpty()) {
                    return false;
                }
                VerificationToken vt = opt.get();
                if (!vt.getEmail().equalsIgnoreCase(normalizedEmail)
                        || vt.getAttempts() != RESET_SESSION_MARKER
                        || vt.isExpired()
                        || vt.isUsed()) {
                    return false;
                }
                int claimed = tokenRepository.markUsedIfUnused(vt.getId());
                if (claimed == 1) {
                    tokenRepository.invalidateAllUnused(normalizedEmail, TokenType.PASSWORD_RESET);
                    return true;
                }
                return false;
            }));
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void invalidateTokens(String email, TokenType tokenType) {
        if (email == null || email.isBlank()) {
            return;
        }
        String normalizedEmail = email.trim().toLowerCase();
        ReentrantLock lock = lockFor(normalizedEmail, tokenType);
        lock.lock();
        try {
            transactionTemplate.execute(status -> {
                tokenRepository.invalidateAllUnused(normalizedEmail, tokenType);
                return null;
            });
        } finally {
            lock.unlock();
        }
    }

    private String getDomain(String email) {
        if (email == null || !email.contains("@")) {
            return "unknown";
        }
        return email.substring(email.indexOf("@") + 1);
    }

    private String sha256Hex(String input) {
        if (input == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 digest algorithm unavailable", e);
        }
    }

    private boolean constantTimeEquals(String storedHex, String candidateHex) {
        if (storedHex == null || candidateHex == null) {
            return false;
        }
        return MessageDigest.isEqual(
                storedHex.toLowerCase().getBytes(StandardCharsets.UTF_8),
                candidateHex.toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }
}
