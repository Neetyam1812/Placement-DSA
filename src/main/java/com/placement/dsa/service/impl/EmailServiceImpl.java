package com.placement.dsa.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/**
 * Multi-transport email service with 4-source credential resolution:
 * 1. Spring application.properties
 * 2. OS Environment Variables
 * 3. JVM System Properties
 * 4. Local .env file in the project root
 *
 * Supports HTTPS Email APIs over port 443 (Brevo v3 and Resend) for cloud hosts such as Render Free tier
 * that block outbound SMTP ports (25/465/587), while preserving Gmail SMTP for local development.
 * Credentials, API keys, and OTP values are NEVER logged.
 */
@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();
    private static final String DEFAULT_BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";
    private static final String DEFAULT_RESEND_API_URL = "https://api.resend.com/emails";
    private static final String DEFAULT_RESEND_SANDBOX_FROM = "onboarding@resend.dev";

    private enum MailTransport {
        BREVO_API,
        RESEND_API,
        GMAIL_SMTP,
        NONE
    }

    public record HttpPostResponse(int statusCode, String body) {}

    private final JavaMailSender mailSender;
    private volatile HttpClient httpClient;

    @Value("${spring.mail.username:}")
    private String mailFrom = "";

    @Value("${spring.mail.password:}")
    private String mailPassword = "";

    @Value("${app.mail.provider:auto}")
    private String mailProvider = "auto";

    @Value("${app.mail.from:}")
    private String mailFromAddress = "";

    @Value("${app.mail.from-name:Placement DSA}")
    private String mailFromName = "Placement DSA";

    @Value("${app.mail.brevo.api-key:}")
    private String brevoApiKey = "";

    @Value("${app.mail.brevo.api-url:" + DEFAULT_BREVO_API_URL + "}")
    private String brevoApiUrl = DEFAULT_BREVO_API_URL;

    @Value("${app.mail.resend.api-key:}")
    private String resendApiKey = "";

    @Value("${app.mail.resend.api-url:" + DEFAULT_RESEND_API_URL + "}")
    private String resendApiUrl = DEFAULT_RESEND_API_URL;

    @Value("${app.mail.allow-env:true}")
    private boolean allowEnv = true;

    @Value("${app.mail.allow-dotenv:true}")
    private boolean allowDotEnv = true;

    public EmailServiceImpl(@Autowired(required = false) JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // ── Multi-source credential resolution ──────────────────────────────

    private String resolveConfigValue(String springPropValue, String envAndPropertyKey) {
        if (springPropValue != null && !springPropValue.trim().isEmpty()) {
            return springPropValue.trim();
        }
        String envVal = readEnv(envAndPropertyKey);
        if (envVal != null && !envVal.trim().isEmpty()) {
            return envVal.trim();
        }
        String sysVal = System.getProperty(envAndPropertyKey);
        if (sysVal != null && !sysVal.trim().isEmpty()) {
            return sysVal.trim();
        }
        String dotEnvVal = readFromDotEnv(envAndPropertyKey);
        if (dotEnvVal != null && !dotEnvVal.trim().isEmpty()) {
            return dotEnvVal.trim();
        }
        return "";
    }

    private String getEffectiveUsername() {
        return resolveConfigValue(mailFrom, "GMAIL_USERNAME");
    }

    private String getEffectivePassword() {
        return normalizeAppPassword(resolveConfigValue(mailPassword, "GMAIL_APP_PASSWORD"));
    }

    private String getEffectiveSenderEmail() {
        String explicitFrom = resolveConfigValue(mailFromAddress, "EMAIL_FROM");
        if (!explicitFrom.isEmpty()) {
            return explicitFrom;
        }
        return getEffectiveUsername();
    }

    private String getEffectiveResendSenderEmail() {
        String explicitFrom = resolveConfigValue(mailFromAddress, "EMAIL_FROM");
        if (!explicitFrom.isEmpty()) {
            return explicitFrom;
        }
        // Resend rejects unverified free webmail domains like @gmail.com; default to Resend's built-in onboarding sender.
        return DEFAULT_RESEND_SANDBOX_FROM;
    }

    private String getEffectiveSenderName() {
        String name = resolveConfigValue(mailFromName, "EMAIL_FROM_NAME");
        return name.isEmpty() ? "Placement DSA" : name;
    }

    private String getEffectiveBrevoApiKey() {
        return resolveConfigValue(brevoApiKey, "BREVO_API_KEY");
    }

    private String getEffectiveResendApiKey() {
        return resolveConfigValue(resendApiKey, "RESEND_API_KEY");
    }

    private String getEffectiveProviderMode() {
        // Explicit env/sysprop overrides default Spring field value "auto" cleanly when unset in application.properties
        String envProvider = readEnv("EMAIL_PROVIDER");
        if (envProvider != null && !envProvider.trim().isEmpty()) {
            return envProvider.trim().toLowerCase(Locale.ROOT);
        }
        String sysProvider = System.getProperty("EMAIL_PROVIDER");
        if (sysProvider != null && !sysProvider.trim().isEmpty()) {
            return sysProvider.trim().toLowerCase(Locale.ROOT);
        }
        String dotEnvProvider = readFromDotEnv("EMAIL_PROVIDER");
        if (dotEnvProvider != null && !dotEnvProvider.trim().isEmpty()) {
            return dotEnvProvider.trim().toLowerCase(Locale.ROOT);
        }
        if (mailProvider != null && !mailProvider.trim().isEmpty()) {
            return mailProvider.trim().toLowerCase(Locale.ROOT);
        }
        return "auto";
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

    private boolean isSmtpConfigured() {
        return mailSender != null
                && !getEffectiveUsername().isEmpty()
                && !getEffectivePassword().isEmpty();
    }

    private MailTransport resolveEffectiveTransport() {
        String mode = getEffectiveProviderMode();
        String senderEmail = getEffectiveSenderEmail();
        boolean hasBrevo = !getEffectiveBrevoApiKey().isEmpty() && !senderEmail.isEmpty();
        boolean hasResend = !getEffectiveResendApiKey().isEmpty();
        boolean hasSmtp = isSmtpConfigured();

        return switch (mode) {
            case "brevo" -> hasBrevo ? MailTransport.BREVO_API : MailTransport.NONE;
            case "resend" -> hasResend ? MailTransport.RESEND_API : MailTransport.NONE;
            case "smtp" -> hasSmtp ? MailTransport.GMAIL_SMTP : MailTransport.NONE;
            default -> {
                if (hasBrevo) {
                    yield MailTransport.BREVO_API;
                }
                if (hasResend) {
                    yield MailTransport.RESEND_API;
                }
                if (hasSmtp) {
                    yield MailTransport.GMAIL_SMTP;
                }
                yield MailTransport.NONE;
            }
        };
    }

    @Override
    public boolean isMailConfigured() {
        return resolveEffectiveTransport() != MailTransport.NONE;
    }

    @Override
    public String getMailTransportSummary() {
        return switch (resolveEffectiveTransport()) {
            case BREVO_API -> "Brevo HTTPS API (port 443)";
            case RESEND_API -> "Resend HTTPS API (port 443)";
            case GMAIL_SMTP -> "Gmail SMTP (smtp.gmail.com:587)";
            case NONE -> "Not Configured";
        };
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
        String u = switch (resolveEffectiveTransport()) {
            case RESEND_API -> getEffectiveResendSenderEmail();
            case GMAIL_SMTP -> getEffectiveUsername();
            case BREVO_API, NONE -> getEffectiveSenderEmail();
        };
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

        MailTransport transport = resolveEffectiveTransport();
        if (transport == MailTransport.NONE) {
            String msg = buildMissingConfigurationMessage();
            log.warn("Outbound email not configured ({}). {} email aborted for domain @{}",
                    getEffectiveProviderMode(), emailKind, getDomain(toEmail));
            return EmailSendResult.failure(false, msg);
        }

        return switch (transport) {
            case BREVO_API -> sendViaBrevoHttpsApi(toEmail.trim(), subject, htmlContent, emailKind);
            case RESEND_API -> sendViaResendHttpsApi(toEmail.trim(), subject, htmlContent, emailKind);
            case GMAIL_SMTP -> sendViaGmailSmtp(toEmail.trim(), subject, htmlContent, emailKind);
            case NONE -> EmailSendResult.failure(false, buildMissingConfigurationMessage());
        };
    }

    private String buildMissingConfigurationMessage() {
        String mode = getEffectiveProviderMode();
        String senderEmail = getEffectiveSenderEmail();
        if ("brevo".equals(mode)) {
            if (getEffectiveBrevoApiKey().isEmpty()) {
                return "Brevo HTTPS Email API is selected (EMAIL_PROVIDER=brevo), but BREVO_API_KEY is not configured.";
            }
            return "Brevo HTTPS Email API is selected, but sender email (EMAIL_FROM or GMAIL_USERNAME) is not configured.";
        }
        if ("resend".equals(mode)) {
            return "Resend HTTPS Email API is selected (EMAIL_PROVIDER=resend), but RESEND_API_KEY is not configured.";
        }
        if (!getEffectiveBrevoApiKey().isEmpty()) {
            if (senderEmail.isEmpty()) {
                return "Brevo HTTPS Email API key is set, but sender email (EMAIL_FROM or GMAIL_USERNAME) is not configured.";
            }
        }
        return "Email credentials are not configured in the server environment (set BREVO_API_KEY / RESEND_API_KEY + EMAIL_FROM for HTTPS, or GMAIL_USERNAME / GMAIL_APP_PASSWORD for local SMTP).";
    }

    private EmailSendResult sendViaBrevoHttpsApi(String toEmail, String subject, String htmlContent, String emailKind) {
        String apiKey = getEffectiveBrevoApiKey();
        String senderEmail = getEffectiveSenderEmail();
        String senderName = getEffectiveSenderName();
        String endpoint = (brevoApiUrl != null && !brevoApiUrl.isBlank()) ? brevoApiUrl.trim() : DEFAULT_BREVO_API_URL;

        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            Map<String, String> senderMap = new LinkedHashMap<>();
            senderMap.put("name", senderName);
            senderMap.put("email", senderEmail);
            payload.put("sender", senderMap);
            payload.put("to", List.of(Map.of("email", toEmail)));
            payload.put("subject", subject);
            payload.put("htmlContent", htmlContent);

            String jsonBody = JSON_MAPPER.writeValueAsString(payload);
            log.info("Dispatching {} email via Brevo HTTPS API (port 443) to domain @{}", emailKind, getDomain(toEmail));

            HttpPostResponse response = executeHttpsJsonPost(
                    endpoint,
                    Map.of("api-key", apiKey),
                    jsonBody
            );
            return handleHttpsApiResponse("Brevo", response, emailKind, toEmail,
                    "Brevo API authentication failed. Verify BREVO_API_KEY and confirm your sender email is verified in Brevo.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Brevo HTTPS API dispatch interrupted for {} email to domain @{}", emailKind, getDomain(toEmail));
            return EmailSendResult.failure(true, "Email dispatch was interrupted. Please try again.");
        } catch (IOException e) {
            log.error("Brevo HTTPS API network failure for {} email to domain @{}: {}",
                    emailKind, getDomain(toEmail), sanitizeExceptionMessage(e));
            return EmailSendResult.failure(true,
                    "Unable to reach Brevo HTTPS email API (port 443). Please check network access and try again.");
        } catch (Exception e) {
            log.error("Unexpected failure sending {} email via Brevo to domain @{}: {}",
                    emailKind, getDomain(toEmail), sanitizeExceptionMessage(e));
            return EmailSendResult.failure(true,
                    "An unexpected error occurred while sending email via Brevo. Please try again.");
        }
    }

    private EmailSendResult sendViaResendHttpsApi(String toEmail, String subject, String htmlContent, String emailKind) {
        String apiKey = getEffectiveResendApiKey();
        String senderEmail = getEffectiveResendSenderEmail();
        String cleanName = getEffectiveSenderName().replace("<", "").replace(">", "").trim();
        String fromHeader = cleanName.isEmpty() ? senderEmail : cleanName + " <" + senderEmail + ">";
        String endpoint = (resendApiUrl != null && !resendApiUrl.isBlank()) ? resendApiUrl.trim() : DEFAULT_RESEND_API_URL;

        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("from", fromHeader);
            payload.put("to", List.of(toEmail));
            payload.put("subject", subject);
            payload.put("html", htmlContent);

            String jsonBody = JSON_MAPPER.writeValueAsString(payload);
            log.info("Dispatching {} email via Resend HTTPS API (port 443) to domain @{}", emailKind, getDomain(toEmail));

            HttpPostResponse response = executeHttpsJsonPost(
                    endpoint,
                    Map.of("Authorization", "Bearer " + apiKey),
                    jsonBody
            );
            return handleHttpsApiResponse("Resend", response, emailKind, toEmail,
                    "Resend API authentication or domain check failed. Verify RESEND_API_KEY and your verified sender domain.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Resend HTTPS API dispatch interrupted for {} email to domain @{}", emailKind, getDomain(toEmail));
            return EmailSendResult.failure(true, "Email dispatch was interrupted. Please try again.");
        } catch (IOException e) {
            log.error("Resend HTTPS API network failure for {} email to domain @{}: {}",
                    emailKind, getDomain(toEmail), sanitizeExceptionMessage(e));
            return EmailSendResult.failure(true,
                    "Unable to reach Resend HTTPS email API (port 443). Please check network access and try again.");
        } catch (Exception e) {
            log.error("Unexpected failure sending {} email via Resend to domain @{}: {}",
                    emailKind, getDomain(toEmail), sanitizeExceptionMessage(e));
            return EmailSendResult.failure(true,
                    "An unexpected error occurred while sending email via Resend. Please try again.");
        }
    }

    private EmailSendResult handleHttpsApiResponse(String providerName,
                                                   HttpPostResponse response,
                                                   String emailKind,
                                                   String toEmail,
                                                   String authFailureMessage) {
        int code = response != null ? response.statusCode() : 0;
        if (code >= 200 && code < 300) {
            log.info("Successfully delivered {} email via {} HTTPS API (HTTP {}) to domain @{}",
                    emailKind, providerName, code, getDomain(toEmail));
            return EmailSendResult.success();
        }
        String detail = extractSafeApiErrorMessage(response != null ? response.body() : null);
        log.error("{} HTTPS API rejected {} email to domain @{} with HTTP {}{}",
                providerName, emailKind, getDomain(toEmail), code, detail.isEmpty() ? "" : " (" + detail + ")");

        if (code == 401 || code == 403) {
            String fullMsg = detail.isEmpty() ? authFailureMessage : authFailureMessage + " (" + detail + ")";
            return EmailSendResult.failure(true, fullMsg);
        }
        if (code == 429) {
            return EmailSendResult.failure(true,
                    providerName + " rate limit reached temporarily. Please wait a minute and try again.");
        }
        if (code >= 500) {
            return EmailSendResult.failure(true,
                    providerName + " email service returned a temporary server error (HTTP " + code + "). Please try again shortly.");
        }
        return EmailSendResult.failure(true,
                providerName + " rejected email delivery (HTTP " + code + ")" + (detail.isEmpty() ? "." : ": " + detail));
    }

    private String extractSafeApiErrorMessage(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return "";
        }
        try {
            JsonNode root = JSON_MAPPER.readTree(responseBody);
            if (root.hasNonNull("message")) {
                return sanitizeStringSecrets(root.get("message").asText());
            }
            if (root.hasNonNull("error")) {
                JsonNode errNode = root.get("error");
                return sanitizeStringSecrets(errNode.isTextual() ? errNode.asText() : errNode.toString());
            }
        } catch (Exception ignored) {
            // Non-JSON response body
        }
        String trimmed = sanitizeStringSecrets(responseBody.trim());
        return trimmed.length() > 160 ? trimmed.substring(0, 160) + "..." : trimmed;
    }

    protected HttpPostResponse executeHttpsJsonPost(String url, Map<String, String> headers, String jsonBody)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8));
        if (headers != null) {
            headers.forEach(builder::header);
        }
        HttpResponse<String> response = getHttpClient()
                .send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return new HttpPostResponse(response.statusCode(), response.body());
    }

    private HttpClient getHttpClient() {
        HttpClient client = this.httpClient;
        if (client == null) {
            synchronized (this) {
                client = this.httpClient;
                if (client == null) {
                    client = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(10))
                            .build();
                    this.httpClient = client;
                }
            }
        }
        return client;
    }

    private EmailSendResult sendViaGmailSmtp(String toEmail, String subject, String htmlContent, String emailKind) {
        synchronizeMailSenderCredentials();
        String senderEmail = getEffectiveUsername();

        try {
            log.info("Dispatching {} email via Gmail SMTP to domain @{}", emailKind, getDomain(toEmail));
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(senderEmail, getEffectiveSenderName());
            helper.setTo(toEmail);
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
        String sanitized = sanitizeStringSecrets(msg);
        return sanitized.length() > 300 ? sanitized.substring(0, 300) + "..." : sanitized;
    }

    private String sanitizeStringSecrets(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String sanitized = raw;
        String effectivePass = getEffectivePassword();
        if (!effectivePass.isEmpty() && sanitized.contains(effectivePass)) {
            sanitized = sanitized.replace(effectivePass, "[REDACTED]");
        }
        String effectiveBrevo = getEffectiveBrevoApiKey();
        if (!effectiveBrevo.isEmpty() && sanitized.contains(effectiveBrevo)) {
            sanitized = sanitized.replace(effectiveBrevo, "[REDACTED]");
        }
        String effectiveResend = getEffectiveResendApiKey();
        if (!effectiveResend.isEmpty() && sanitized.contains(effectiveResend)) {
            sanitized = sanitized.replace(effectiveResend, "[REDACTED]");
        }
        return sanitized;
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
