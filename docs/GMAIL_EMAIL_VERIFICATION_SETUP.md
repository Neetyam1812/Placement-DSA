# Gmail SMTP & Email Verification Setup Guide

## 1. Overview
The Placement DSA platform integrates Gmail SMTP via `spring-boot-starter-mail` to send cryptographically secure, 6-digit OTP verification codes for new account activations and password resets.

## 2. Prerequisites & Gmail App Password Setup
To send emails using your Gmail account, you must generate a Google App Password rather than using your standard Google account password.

### Step-by-Step Instructions:
1. Log in to your Google Account at [https://myaccount.google.com](https://myaccount.google.com).
2. Navigate to **Security** &rarr; **How you sign in to Google**.
3. Ensure **2-Step Verification** is turned ON.
4. Select **2-Step Verification** &rarr; scroll to **App passwords** (or search for "App Passwords").
5. Create a new App Password:
   - App Name: `Placement DSA`
   - Click **Create**.
6. Google will generate a 16-character code (e.g., `abcd efgh ijkl mnop`). Copy this code (without spaces).

## 3. Environment Configuration
Set the following environment variables on your system or IDE run configuration:

### PowerShell (Windows):
```powershell
$env:GMAIL_USERNAME = "your_actual_email@gmail.com"
$env:GMAIL_APP_PASSWORD = "your_16_character_app_password"
```

### Linux / macOS (Bash / Zsh):
```bash
export GMAIL_USERNAME="your_actual_email@gmail.com"
export GMAIL_APP_PASSWORD="your_16_character_app_password"
```

### Eclipse IDE:
1. Right-click project &rarr; **Run As** &rarr; **Run Configurations...**
2. Select your Spring Boot / Java Application launch configuration.
3. Open the **Environment** tab.
4. Click **New...** and add:
   - Name: `GMAIL_USERNAME`, Value: `your_email@gmail.com`
   - Name: `GMAIL_APP_PASSWORD`, Value: `your_app_password`
5. Click **Apply** and **Run**.

## 4. SMTP Properties (`application.properties`)
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=${GMAIL_USERNAME:}
spring.mail.password=${GMAIL_APP_PASSWORD:}
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.connectiontimeout=5000
spring.mail.properties.mail.smtp.timeout=5000
spring.mail.properties.mail.smtp.writetimeout=5000
```

## 5. Development Mode Fallback (`[DEV-OTP]`)
When developing locally without active internet or when `GMAIL_USERNAME` / `GMAIL_APP_PASSWORD` are not configured:
- The system gracefully catches delivery failures and avoids misleading the user.
- The UI displays an honest status notice explaining that SMTP is unconfigured.
- The 6-digit OTP code is immediately output to the server console log:
  ```text
  [DEV-OTP] ================================================================
  [DEV-OTP] REGISTRATION VERIFICATION CODE FOR 'candidate@example.com': [792352]
  [DEV-OTP] Valid for 10 minutes. Use this code to verify your account.
  [DEV-OTP] ================================================================
  ```
- Developers can copy the code directly from the terminal to test registration and verification flows with zero friction.
