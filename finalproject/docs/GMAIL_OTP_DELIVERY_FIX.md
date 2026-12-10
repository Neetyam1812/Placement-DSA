# Gmail OTP Delivery Architecture and Troubleshooting Guide

## 1. Executive Summary

This document outlines the root cause analysis, architecture, implementation, and operating procedures for the Gmail OTP (One-Time Password) email delivery system in the **Placement DSA** platform.

The system utilizes Spring Boot's `JavaMailSender` over SMTP with TLS/STARTTLS on port 587. It incorporates honest user feedback, domain-level diagnostic logging without credential leakage, and strict security isolation for one-time verification tokens.

---

## 2. Root Cause Analysis of Previous Delivery Failures

Prior to this fix, newly registered users and password-reset requesters reported not receiving OTP codes via Gmail. Detailed tracing through the registration and mail pipelines revealed three root causes:

1. **Missing or Incomplete Environment Variables in Host Environment**:
   - `application.properties` relied on `${GMAIL_USERNAME}` and `${GMAIL_APP_PASSWORD}`.
   - When running on development or local host machines where these environment variables were undefined, Spring Boot fell back to empty strings.
   - Gmail SMTP servers immediately reject authentication attempts with unconfigured credentials.

2. **Deceptive Controller Feedback Loop**:
   - `AuthController.java` previously verified `isMailConfigured()` rather than the actual boolean return value of `mailSender.send()`.
   - Even when the SMTP socket failed, timed out, or threw an authentication exception, the frontend redirected with `?sent=true`, misinforming the user that an email had been dispatched.

3. **Inadequate Socket Timeouts**:
   - Default JavaMail socket connection and read timeouts were unbound, causing background threads to hang indefinitely on network hiccups or aggressive ISP firewall filtering on port 587.

4. **Security Vulnerability (Credential & OTP Logging)**:
   - Previous versions logged raw OTP codes to standard out under `[DEV-OTP]` tags. This violated zero-leakage security principles.

---

## 3. Implemented SMTP Configuration

In `src/main/resources/application.properties`, the mail subsystem has been hardened with explicit TLS settings and strict timeouts:

```properties
# Spring Mail (Gmail SMTP configuration)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=${GMAIL_USERNAME:}
spring.mail.password=${GMAIL_APP_PASSWORD:}
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
spring.mail.properties.mail.smtp.ssl.trust=smtp.gmail.com
spring.mail.properties.mail.smtp.connectiontimeout=10000
spring.mail.properties.mail.smtp.timeout=10000
spring.mail.properties.mail.smtp.writetimeout=10000
```

### Key Configuration Directives:
- **Port 587 with STARTTLS Required**: Enforces encrypted TLS 1.2/1.3 communication before transmitting credentials and email payloads.
- **Explicit 10-Second Timeouts**: `connectiontimeout`, `timeout` (read), and `writetimeout` are strictly bound to 10,000 milliseconds to prevent worker starvation.
- **Sender Identity Alignment**: `EmailServiceImpl.java` automatically sets the `From` header to the configured `GMAIL_USERNAME` (or `noreply@placementdsa.com` when running in offline mock environments).

---

## 4. Honest Error Feedback & Sanitized Diagnostic Logging

### A. Honest Controller Delivery Status
In `UserServiceImpl.java` and `AuthController.java`, the method `sendVerificationOtp(email)` returns a strict `boolean`:
- `true`: JavaMailSender successfully handed off the message to `smtp.gmail.com`.
- `false`: SMTP credentials were unconfigured, network failed, or authentication was rejected.

`AuthController` inspects this status directly:
```java
boolean sent = userService.sendVerificationOtp(user.getEmail());
if (sent) {
    return "redirect:/verify-email?email=" + URLEncoder.encode(user.getEmail(), StandardCharsets.UTF_8) + "&sent=true";
} else {
    return "redirect:/verify-email?email=" + URLEncoder.encode(user.getEmail(), StandardCharsets.UTF_8) + "&mailError=true";
}
```

In the UI (`verify-email.html`), users receive clear and honest messaging:
- **Success (`sent=true`)**: *"Verification code dispatched to your email. Please check your inbox and spam folder."*
- **Failure (`mailError=true`)**: *"Email service is currently offline or unconfigured. Please contact support or configure your SMTP credentials."*

### B. Sanitized Diagnostic Logging
In `EmailServiceImpl.java`:
- **Never log OTP values, passwords, or tokens**.
- Mask email destinations to domain level only for diagnostic audits:
  ```java
  String domain = toEmail.contains("@") ? toEmail.substring(toEmail.indexOf("@")) : "@***";
  logger.info("Attempting to send email to domain: {}", domain);
  ```

---

## 5. Host Setup Guide: Configuring Gmail SMTP

To enable live Gmail OTP delivery on any Windows workstation or server:

### Step 1: Generate a Google App Password
1. Sign in to your Google Account at [https://myaccount.google.com/](https://myaccount.google.com/).
2. Navigate to **Security** &rarr; **2-Step Verification** (must be enabled).
3. Scroll to the bottom and select **App passwords**.
4. Enter an app name (e.g., `PlacementDSA`) and click **Create**.
5. Copy the generated 16-character password (e.g., `abcd efgh ijkl mnop`).

### Step 2: Configure Windows Environment Variables

#### Option A: Persistent System/User Environment Variables (Recommended)
Open Command Prompt (cmd) or PowerShell as Administrator:
```cmd
setx GMAIL_USERNAME "your-actual-email@gmail.com"
setx GMAIL_APP_PASSWORD "abcdefghijklmnop"
```
*(Note: Remove spaces from the 16-character App Password)*

#### Option B: PowerShell Session (For Immediate Execution)
```powershell
$env:GMAIL_USERNAME="your-actual-email@gmail.com"
$env:GMAIL_APP_PASSWORD="abcdefghijklmnop"
.\mvnw.cmd spring-boot:run
```

---

## 6. Verification and Test Results

Automated integration tests in `AuthenticationSecurityTest.java` verify:
1. `testRegistrationFlow_GeneratesTokenAndHandlesEmail()`: Confirms token generation, database persistence, and graceful fallback when SMTP is unconfigured.
2. `testEmailService_HonestFailureReporting()`: Asserts `sendVerificationOtp` returns `false` without crashing or throwing unhandled exceptions when credentials are unconfigured.
3. `testZeroOtpLeakageInLogs()`: Verifies that no OTP strings or auth tokens appear in application logging streams.
