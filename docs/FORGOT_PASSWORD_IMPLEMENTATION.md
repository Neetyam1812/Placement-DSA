# Forgot Password Implementation Specification

## 1. Overview
The Forgot Password subsystem provides an end-to-end, multi-stage, secure password recovery workflow backed by cryptographic OTP verification, rate-limiting, and single-use token lifecycle management.

## 2. Multi-Step Architecture

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Browser
    participant AuthController
    participant UserService
    participant OtpService
    participant EmailService
    participant DB as MySQL DB

    User->>Browser: Enters email at /forgot-password
    Browser->>AuthController: POST /forgot-password (email)
    AuthController->>UserService: initiatePasswordReset(email)
    UserService->>DB: Lookup user by email
    UserService->>OtpService: generateAndSaveOtp(email, PASSWORD_RESET)
    OtpService->>DB: Invalidate prior reset tokens & save new OTP (10 min expiry)
    UserService->>EmailService: sendPasswordResetEmail(email, otp, name)
    AuthController-->>Browser: Redirect to /verify-reset-code?email=...
    
    User->>Browser: Enters 6-digit OTP
    Browser->>AuthController: POST /verify-reset-code (email, otp)
    AuthController->>UserService: verifyPasswordResetOtp(email, otp)
    UserService->>OtpService: validateOtp(email, otp, PASSWORD_RESET)
    OtpService->>DB: Check attempts (< 5), check expiry, match OTP
    AuthController-->>Browser: Redirect to /reset-password?email=...&code=...
    
    User->>Browser: Enters new password & confirm
    Browser->>AuthController: POST /reset-password (email, code, newPassword)
    AuthController->>UserService: resetPassword(email, newPassword)
    UserService->>DB: Update password with BCrypt hash
    UserService->>OtpService: invalidateTokens(email, PASSWORD_RESET)
    AuthController-->>Browser: Redirect to /login?resetSuccess=true
```

## 3. Endpoints & Route Definitions
| HTTP Method | Route | Description | Parameters | Access |
|---|---|---|---|---|
| `GET` | `/forgot-password` | Form to request password recovery | None | Public |
| `POST` | `/forgot-password` | Initiates reset and dispatches OTP | `email` | Public |
| `GET` | `/verify-reset-code` | Form to enter 6-digit reset code | `email`, `sent` | Public |
| `POST` | `/verify-reset-code` | Validates entered reset OTP | `email`, `otp` | Public |
| `GET` | `/reset-password` | Form to define new password | `email`, `code` | Public |
| `POST` | `/reset-password` | Updates BCrypt password hash | `email`, `code`, `newPassword`, `confirmPassword` | Public |

## 4. Security Hardening & Defenses
- **Brute-Force Protection**: Maximum 5 attempts allowed per OTP token before permanent invalidation.
- **Strict Time Expiration**: Tokens expire strictly after 10 minutes (`expiresAt < now()`).
- **Cryptographic Randomness**: Generated using `java.security.SecureRandom` (range: 100,000 to 999,999).
- **Single-Use Invalidation**: Upon successful verification and password update, all reset tokens for the user are marked `used = true`.
- **BCrypt Encryption**: Passwords are saved only as one-way salted BCrypt hashes.
