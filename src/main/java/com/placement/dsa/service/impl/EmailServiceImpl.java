package com.placement.dsa.service.impl;

import com.placement.dsa.service.EmailSendResult;
import com.placement.dsa.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Email service with multi-source credential resolution:
 * 1. application.properties (spring.mail.username / spring.mail.password)
 * 2. OS Environment Variables (GMAIL_USERNAME / GMAIL_APP_PASSWORD)
 * 3. JVM System Properties (-DGMAIL_USERNAME / -DGMAIL_APP_PASSWORD)
 * 4. Local .env file in the project root
 *
 * Gmail App Password spaces are stripped automatically.
 * Credentials and OTP values are NEVER logged.
 */
@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailFrom;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${app.mail.allow-env:true}")
    private boolean allowEnv = true;

    @Value("${app.mail.allow-dotenv:true}")
    private boolean allowDotEnv = true;

    public EmailServiceImpl(@Autowired(required = false) JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // ── Multi-source credential resolution ──────────────────────────────

    private String getEffectiveUsername() {
        if (mailFrom != null && !mailFrom.trim().isEmpty()) {
            return mailFrom.trim();
        }
        String envUser = readEnv("GMAIL_USERNAME");
        if (envUser != null && !envUser.trim().isEmpty()) {
            return envUser.trim();
        }
        String propUser = System.getProperty("GMAIL_USERNAME");
        if (propUser != null && !propUser.trim().isEmpty()) {
            return propUser.trim();
        }
        String dotEnvUser = readFromDotEnv("GMAIL_USERNAME");
        if (dotEnvUser != null && !dotEnvUser.trim().isEmpty()) {
            return dotEnvUser.trim();
        }
        return "";
    }

    private String getEffectivePassword() {
        if (mailPassword != null && !mailPassword.trim().isEmpty()) {
            return normalizeAppPassword(mailPassword);
        }
        String envPass = readEnv("GMAIL_APP_PASSWORD");
        if (envPass != null && !envPass.trim().isEmpty()) {
            return normalizeAppPassword(envPass);
        }
        String propPass = System.getProperty("GMAIL_APP_PASSWORD");
        if (propPass != null && !propPass.trim().isEmpty()) {
            return normalizeAppPassword(propPass);
        }
        String dotEnvPass = readFromDotEnv("GMAIL_APP_PASSWORD");
        if (dotEnvPass != null && !dotEnvPass.trim().isEmpty()) {
            return normalizeAppPassword(dotEnvPass);
        }
        return "";
    }

    protected String readEnv(String key) {
        if (!allowEnv) {
            return null;
        }
        return System.getenv(key);
    }

    /**
     * Google displays App Passwords as "abcd efgh ijkl mnop" with spaces.
     * Gmail SMTP requires them without spaces: "abcdefghijklmnop".
     */
    private String normalizeAppPassword(String raw) {
        if (raw == null) return "";
        return raw.replaceAll("\\s+", "");
    }

    @Override
    public boolean isMailConfigured() {
        return mailSender != null
                && !getEffectiveUsername().isEmpty()
                && !getEffectivePassword().isEmpty();
    }

    /**
     * Synchronizes resolved credentials and required Gmail STARTTLS/timeout properties
     * into JavaMailSenderImpl without exposing any secrets in logs.
     */
    private synchronized void synchronizeMailSenderCredentials() {
        if (mailSender instanceof JavaMailSenderImpl senderImpl) {
            String u = getEffectiveUsername();
            String p = getEffectivePassword();
            if (!u.isEmpty()) senderImpl.setUsername(u);
            if (!p.isEmpty()) senderImpl.setPassword(p);
            if (senderImpl.getHost() == null || senderImpl.getHost().isBlank()) {
                senderImpl.setHost("smtp.gmail.com");
            }
            if (senderImpl.getPort() <= 0) {
                senderImpl.setPort(587);
            }
            Properties props = senderImpl.getJavaMailProperties();
            props.putIfAbsent("mail.smtp.auth", "true");
            props.putIfAbsent("mail.smtp.starttls.enable", "true");
            props.putIfAbsent("mail.smtp.starttls.required", "true");
            props.putIfAbsent("mail.smtp.ssl.trust", "smtp.gmail.com");
            props.putIfAbsent("mail.smtp.connectiontimeout", "10000");
            props.putIfAbsent("mail.smtp.timeout", "10000");
            props.putIfAbsent("mail.smtp.writetimeout", "10000");
        }
    }

    // ── Email sending ───────────────────────────────────────────────────

    @Override
    public boolean sendVerificationEmail(String toEmail, String otp, String fullName) {
        return sendVerificationEmailWithResult(toEmail, otp, fullName).sent();
    }

    @Override
    public EmailSendResult sendVerificationEmailWithResult(String toEmail, String otp, String fullName) {
        String safeName = fullName != null && !fullName.isBlank() ? fullName.trim() : "Student";
        String html = buildEmailTemplate(
                "Email Verification",
                safeName,
                "Welcome to Placement DSA! Please verify your email address to activate your account.",
                otp,
                "This verification code expires in 10 minutes. If you did not create this account, ignore this email."
        );
        return sendEmailInternal(
                toEmail,
                "Placement DSA — Verify Your Email Address",
                html,
                "verification"
        );
    }

    @Override
    public boolean sendPasswordResetEmail(String toEmail, String otp, String fullName) {
        return sendPasswordResetEmailWithResult(toEmail, otp, fullName).sent();
    }

    @Override
    public EmailSendResult sendPasswordResetEmailWithResult(String toEmail, String otp, String fullName) {
        String safeName = fullName != null && !fullName.isBlank() ? fullName.trim() : "User";
        String html = buildEmailTemplate(
                "Password Reset",
                safeName,
                "We received a request to reset your Placement DSA account password. Use the code below.",
                otp,
                "This code expires in 10 minutes. Never share this code. If you did not request this, ignore this email."
        );
        return sendEmailInternal(
                toEmail,
                "Placement DSA — Password Reset Code",
                html,
                "password reset"
        );
    }

    @Override
    public EmailSendResult sendTestEmailWithResult(String toEmail, String recipientName) {
        String safeName = recipientName != null && !recipientName.isBlank() ? recipientName.trim() : "Administrator";
        String html = buildEmailTemplate(
                "SMTP Configuration Test",
                safeName,
                "This is a verification test from your Placement DSA Admin Settings console confirming outbound mail configuration.",
                "SMTP-OK",
                "No action is required. You can safely ignore this diagnostic message."
        );
        return sendEmailInternal(
                toEmail,
                "Placement DSA — Admin SMTP Diagnostic Test",
                html,
                "admin SMTP test"
        );
    }

    @Override
    public String getMaskedSenderEmail() {
        String u = getEffectiveUsername();
        if (u == null || u.isBlank()) {
            return "";
        }
        int atIdx = u.indexOf('@');
        if (atIdx <= 2) {
            return "***" + (atIdx >= 0 ? u.substring(atIdx) : "");
        }
        return u.substring(0, 2) + "***" + u.substring(atIdx);
    }

    private EmailSendResult sendEmailInternal(String toEmail, String subject, String htmlContent, String emailKind) {
        if (toEmail == null || toEmail.isBlank()) {
            log.warn("Aborted sending {} email: recipient address is blank.", emailKind);
            return EmailSendResult.failure(isMailConfigured(), "A valid recipient email address is required.");
        }
        if (!isMailConfigured()) {
            log.warn("Gmail SMTP credentials not configured (GMAIL_USERNAME / GMAIL_APP_PASSWORD). {} email aborted for domain @{}",
                    emailKind, getDomain(toEmail));
            return EmailSendResult.failure(false,
                    "Gmail SMTP credentials (GMAIL_USERNAME / GMAIL_APP_PASSWORD) are not configured in the server environment.");
        }

        synchronizeMailSenderCredentials();
        String senderEmail = getEffectiveUsername();

        try {
            log.info("Dispatching {} email via Gmail SMTP to domain @{}", emailKind, getDomain(toEmail));
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(senderEmail, "Placement DSA");
            helper.setTo(toEmail.trim());
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Successfully delivered {} email to domain @{}", emailKind, getDomain(toEmail));
            return EmailSendResult.success();
        } catch (MailAuthenticationException e) {
            log.error("Gmail SMTP authentication failed for {} email to domain @{}. Verify GMAIL_USERNAME and 16-character GMAIL_APP_PASSWORD: {}",
                    emailKind, getDomain(toEmail), sanitizeExceptionMessage(e));
            return EmailSendResult.failure(true,
                    "Gmail SMTP authentication failed. Verify that GMAIL_USERNAME and the 16-character Google App Password are valid.");
        } catch (MailSendException e) {
            log.error("Gmail SMTP send failed for {} email to domain @{}: {}",
                    emailKind, getDomain(toEmail), sanitizeExceptionMessage(e));
            return EmailSendResult.failure(true,
                    "Unable to reach Gmail SMTP server (smtp.gmail.com:587) or recipient delivery was rejected. Check network access and try again.");
        } catch (MailException | MessagingException e) {
            log.error("Mail subsystem error sending {} email to domain @{}: {}",
                    emailKind, getDomain(toEmail), sanitizeExceptionMessage(e));
            return EmailSendResult.failure(true,
                    "Email subsystem failed to prepare or dispatch the message. Please try again shortly.");
        } catch (Exception e) {
            log.error("Unexpected failure sending {} email to domain @{}: {}",
                    emailKind, getDomain(toEmail), sanitizeExceptionMessage(e));
            return EmailSendResult.failure(true,
                    "An unexpected error occurred while sending email. Please try again.");
        }
    }

    // ── Utilities ────────────────────────────────────────────────────────

    private String sanitizeExceptionMessage(Throwable e) {
        String msg = e.getMessage();
        if (msg == null || msg.isBlank()) {
            return e.getClass().getSimpleName();
        }
        String effectivePass = getEffectivePassword();
        if (!effectivePass.isEmpty() && msg.contains(effectivePass)) {
            return e.getClass().getSimpleName() + " (redacted)";
        }
        return msg.length() > 300 ? msg.substring(0, 300) + "..." : msg;
    }

    protected String readFromDotEnv(String key) {
        if (!allowDotEnv) {
            return null;
        }
        File envFile = new File(System.getProperty("user.dir"), ".env");
        if (!envFile.exists()) {
            envFile = new File(".env");
        }
        if (!envFile.exists() || !envFile.isFile()) return null;

        try (BufferedReader reader = new BufferedReader(new FileReader(envFile, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (trimmed.startsWith("export ")) {
                    trimmed = trimmed.substring(7).trim();
                }
                int eqIdx = trimmed.indexOf('=');
                if (eqIdx <= 0) {
                    continue;
                }
                String k = trimmed.substring(0, eqIdx).trim();
                if (!k.equals(key)) {
                    continue;
                }
                String val = trimmed.substring(eqIdx + 1).trim();
                if (val.length() >= 2 && ((val.startsWith("\"") && val.endsWith("\""))
                        || (val.startsWith("'") && val.endsWith("'")))) {
                    val = val.substring(1, val.length() - 1);
                }
                return val.isEmpty() ? null : val;
            }
        } catch (Exception e) {
            log.warn("Unable to read .env file safely: {}", e.getMessage());
        }
        return null;
    }

    private String getDomain(String email) {
        if (email == null || !email.contains("@")) return "unknown";
        return email.substring(email.indexOf("@") + 1);
    }

    private String buildEmailTemplate(String title, String recipientName, String leadText, String otp, String footerNotice) {
        String escapedTitle = HtmlUtils.htmlEscape(title);
        String escapedName = HtmlUtils.htmlEscape(recipientName);
        String escapedLead = HtmlUtils.htmlEscape(leadText);
        String escapedOtp = HtmlUtils.htmlEscape(otp);
        String escapedFooter = HtmlUtils.htmlEscape(footerNotice);

        return "<!DOCTYPE html>"
                + "<html>"
                + "<head><meta charset='UTF-8'></head>"
                + "<body style='margin:0;padding:0;background-color:#f8fafc;font-family:-apple-system,BlinkMacSystemFont,\"Segoe UI\",Roboto,sans-serif;color:#1e293b;'>"
                + "  <table width='100%' cellpadding='0' cellspacing='0' style='background-color:#f8fafc;padding:40px 10px;'>"
                + "    <tr>"
                + "      <td align='center'>"
                + "        <table width='540' cellpadding='0' cellspacing='0' style='background:#ffffff;border-radius:12px;border:1px solid #e2e8f0;overflow:hidden;box-shadow:0 4px 12px rgba(0,0,0,0.08);'>"
                + "          <tr>"
                + "            <td style='padding:28px 32px 16px;text-align:center;background:linear-gradient(135deg,#1e3a8a,#2563eb,#7c3aed);'>"
                + "              <h1 style='margin:0;font-size:22px;font-weight:800;color:#ffffff;'>Placement DSA</h1>"
                + "              <p style='margin:4px 0 0;font-size:13px;color:rgba(255,255,255,0.85);'>Placement Preparation Platform</p>"
                + "            </td>"
                + "          </tr>"
                + "          <tr>"
                + "            <td style='padding:32px;'>"
                + "              <h2 style='margin:0 0 12px;font-size:18px;font-weight:700;color:#0f172a;'>" + escapedTitle + "</h2>"
                + "              <p style='margin:0 0 16px;font-size:15px;line-height:1.6;color:#334155;'>Hello <strong>" + escapedName + "</strong>,</p>"
                + "              <p style='margin:0 0 24px;font-size:14px;line-height:1.6;color:#475569;'>" + escapedLead + "</p>"
                + "              <div style='background:#f1f5f9;border:2px dashed #2563eb;border-radius:12px;padding:24px;text-align:center;margin:24px 0;'>"
                + "                <div style='font-size:11px;text-transform:uppercase;letter-spacing:2px;color:#2563eb;font-weight:700;margin-bottom:8px;'>Your Verification Code</div>"
                + "                <div style='font-size:36px;font-weight:800;letter-spacing:8px;color:#0f172a;font-family:monospace;'>" + escapedOtp + "</div>"
                + "                <div style='font-size:12px;color:#64748b;margin-top:8px;'>Expires in 10 minutes</div>"
                + "              </div>"
                + "              <p style='margin:0;font-size:13px;line-height:1.6;color:#64748b;'>" + escapedFooter + "</p>"
                + "            </td>"
                + "          </tr>"
                + "          <tr>"
                + "            <td style='padding:16px 32px;background:#f8fafc;border-top:1px solid #e2e8f0;text-align:center;font-size:12px;color:#64748b;'>"
                + "              &copy; 2026 Placement DSA. All rights reserved."
                + "            </td>"
                + "          </tr>"
                + "        </table>"
                + "      </td>"
                + "    </tr>"
                + "  </table>"
                + "</body>"
                + "</html>";
    }
}
