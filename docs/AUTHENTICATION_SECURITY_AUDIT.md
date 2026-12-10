# Authentication & Account Security Audit

## 1. Security Architecture Summary
The authentication subsystem implements defense-in-depth principles across database storage, session handling, token validation, and authorization boundaries.

## 2. Password Security & Storage
- **Algorithm**: BCrypt (`BCryptPasswordEncoder`, strength 10).
- **Salt Generation**: Cryptographically secure per-user random salt automatically handled by BCrypt.
- **Immunity**: Resistant to rainbow table attacks and precomputed dictionary lookups.
- **Zero Plain-Text Policy**: Plain text passwords exist only transiently in memory during authentication/hashing and are never persisted or logged.

## 3. Account Activation & Login Blocking
- Newly registered accounts default to:
  ```java
  user.setEnabled(false);
  user.setEmailVerified(false);
  ```
- `CustomUserDetailsService` strictly checks:
  ```java
  if (!user.isEmailVerified()) {
      throw new DisabledException("Email not verified. Please verify your email before logging in.");
  }
  ```
- Unverified users cannot bypass authentication under any circumstances.

## 4. OTP Token Security
- **Token Format**: 6-digit cryptographic numeric codes generated via `java.security.SecureRandom`.
- **Token Expiry**: Hardcoded expiration window of 10 minutes (`LocalDateTime.now().plusMinutes(10)`).
- **Attempt Limiting**: Maximum of 5 incorrect attempts before the token is invalidated.
- **Replay Prevention**: Tokens are single-use (`used = true` upon validation) and previous unused tokens of the same type are automatically invalidated when a new code is requested.

## 5. CSRF & Frame Options
- Public authentication routes (`/login`, `/register`, `/verify-email`, `/forgot-password`, `/reset-password`) are explicitly declared and mapped in `SecurityFilterChain`.
- Same-origin frame options (`HeadersConfigurer.FrameOptionsConfig::sameOrigin`) prevent clickjacking attacks while supporting secure developer inspection.

## 6. Role-Based Access Control (RBAC)
- Principle of Least Privilege:
  - Public visitors: Can access marketing, informational, legal pages, and auth flows.
  - Students (`ROLE_STUDENT`): Can access practice problems, daily challenge, mock interview, aptitude, portfolio, and code submission APIs.
  - Administrators (`ROLE_ADMIN`): Exclusive access to `/admin/**`, problem editor, company management, and user management.
- Dynamic post-login routing sends users to their role-appropriate destination.
