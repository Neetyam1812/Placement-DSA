# Complete 4-Step Forgot Password & Reset Workflow

## 1. Overview

The **Placement DSA** platform features a resilient, cryptographically secure 4-step password recovery architecture designed in full compliance with OWASP Authentication and Forgot Password guidelines.

It completely prevents user enumeration attacks, enforces rate limiting and single-use token invalidation, and securely hashes new credentials using BCrypt.

---

## 2. The 4-Step Secure Workflow

```
[Step 1: Request Reset]
User submits email on /forgot-password
               │
               ▼
[Account Enumeration Defense]
Generic response returned unconditionally:
"If an account exists, instructions will be sent."
               │
               ▼
[Step 2: OTP Dispatch & Rate Limiting]
10-min valid 6-digit OTP generated via SecureRandom.
60s resend cooldown enforced. Max 5 verification attempts allowed.
               │
               ▼
[Step 3: Code Verification]
User enters 6-digit OTP on /verify-reset-code.
Upon validation, code is consumed; single-use UUID reset token issued.
               │
               ▼
[Step 4: Secure Password Update]
User visits /reset-password?token=...
Submits new password. Encrypted via BCrypt. Token permanently revoked.
```

---

## 3. Detailed Step Breakdown & Implementation

### Step 1: Password Reset Request & Enumeration Defense
- **Route**: `GET /forgot-password`, `POST /forgot-password`
- **Controller Action**: `AuthController.processForgotPassword(@RequestParam String email, ...)`
- **Security Control**:
  Regardless of whether the email exists in the database or not, the controller **always redirects to `/verify-reset-code` with `?requested=true`**:
  ```java
  userService.initiatePasswordReset(email);
  return "redirect:/verify-reset-code?email=" + URLEncoder.encode(email, StandardCharsets.UTF_8) + "&requested=true";
  ```
- **UI Banner**:
  *"If an account exists for this email address, password reset instructions will be sent. Please enter the code below."*
- **Defense Outcome**: Malicious actors cannot probe the endpoint to determine which email addresses have accounts registered.

---

### Step 2: Cryptographic OTP Generation & Abuse Prevention
- **Generator**: `OtpServiceImpl.java` using `java.security.SecureRandom`.
- **Properties**:
  - **Code Format**: Exactly 6 numeric digits (`100000` - `999999`).
  - **Expiration**: 10 minutes (`EXPIRATION_MINUTES = 10`).
  - **Resend Cooldown**: 60 seconds (`COOLDOWN_SECONDS = 60`). Requests made within 60 seconds of the previous dispatch are rejected with a cooldown warning.
  - **Attempt Limit**: Maximum 5 attempts (`MAX_ATTEMPTS = 5`). Upon 5 failed attempts, the token is automatically invalidated to thwart brute-force attacks.

```java
if (token.getAttempts() >= MAX_ATTEMPTS) {
    token.setUsed(true); // Invalidate token permanently
    tokenRepository.save(token);
    return false;
}
```

---

### Step 3: Verification & Temporary Reset Token Issuance
- **Route**: `GET /verify-reset-code`, `POST /verify-reset-code`
- **Controller Action**: `AuthController.verifyResetCode(@RequestParam String email, @RequestParam String code, ...)`
- **Workflow**:
  1. Validates the 6-digit OTP against the user's active `PASSWORD_RESET` token.
  2. If valid, marks the OTP token as `used = true`.
  3. Generates a secure, cryptographically random UUID reset token:
     ```java
     String resetToken = userService.createPasswordResetToken(user);
     return "redirect:/reset-password?token=" + resetToken;
     ```
  4. If invalid or expired, increments attempt counter and returns descriptive error feedback.

---

### Step 4: Password Update & Token Revocation
- **Route**: `GET /reset-password`, `POST /reset-password`
- **Controller Action**: `AuthController.updatePassword(@RequestParam String token, @RequestParam String password, ...)`
- **Security Rules**:
  1. The UUID token is validated against the database. If invalid or previously used, access is denied.
  2. Enforces password complexity (minimum length, non-empty).
  3. Hashes the new password using Spring Security's `PasswordEncoder` (`BCryptPasswordEncoder`):
     ```java
     user.setPassword(passwordEncoder.encode(newPassword));
     userRepository.save(user);
     ```
  4. Marks the reset token as consumed (`used = true`).
  5. Invalidates any active user sessions.
  6. Redirects to `/login?resetSuccess=true`.

---

## 4. Verification and Security Test Matrix

Automated integration test cases in `AuthenticationSecurityTest.java` cover the entire lifecycle:
1. `testForgotPassword_GenericResponse_NoAccountEnumeration()`: Verifies that submitting an unregistered email returns HTTP 302 to `/verify-reset-code?requested=true` without leaking account non-existence.
2. `testForgotPassword_TokenGenerationAndExpiration()`: Confirms 10-minute validity, 6-digit formatting, and token generation in database.
3. `testForgotPassword_AttemptLimitLockout()`: Confirms that entering incorrect codes 5 times marks the token as used and locks further verification attempts.
4. `testForgotPassword_ResendCooldown()`: Verifies that calling resend within 60 seconds is rejected.
5. `testFullPasswordResetLifecycle()`: Executes the complete sequence (request &rarr; OTP verify &rarr; new password submission &rarr; confirms old password fails authentication and new password successfully authenticates).
