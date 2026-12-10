package com.placement.dsa;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.dsa.service.EmailSendResult;
import com.placement.dsa.service.impl.EmailServiceImpl;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmailServiceImplUnitTest {

    @AfterEach
    void clearSystemProperties() {
        System.clearProperty("GMAIL_USERNAME");
        System.clearProperty("GMAIL_APP_PASSWORD");
        System.clearProperty("EMAIL_PROVIDER");
        System.clearProperty("BREVO_API_KEY");
        System.clearProperty("RESEND_API_KEY");
        System.clearProperty("EMAIL_FROM");
        System.clearProperty("EMAIL_FROM_NAME");
    }

    @Test
    @DisplayName("App Password whitespace normalization and SMTP MimeMessage dispatch work with mocked JavaMailSender")
    void testSendVerificationEmailNormalizesAppPasswordAndSends() throws Exception {
        JavaMailSenderImpl mockSender = mock(JavaMailSenderImpl.class);
        Properties props = new Properties();
        MimeMessage realMimeMessage = new MimeMessage((Session) null);
        when(mockSender.getJavaMailProperties()).thenReturn(props);
        when(mockSender.createMimeMessage()).thenReturn(realMimeMessage);

        EmailServiceImpl service = new EmailServiceImpl(mockSender);
        ReflectionTestUtils.setField(service, "mailFrom", "sender@gmail.com");
        ReflectionTestUtils.setField(service, "mailPassword", "abcd efgh ijkl mnop");

        assertThat(service.isMailConfigured()).isTrue();
        boolean result = service.sendVerificationEmail("student@gmail.com", "482913", "Test <Student>");

        assertThat(result).isTrue();
        verify(mockSender).setUsername("sender@gmail.com");
        verify(mockSender).setPassword("abcdefghijklmnop");
        verify(mockSender).send(realMimeMessage);
        assertThat(props.getProperty("mail.smtp.starttls.enable")).isEqualTo("true");
        assertThat(props.getProperty("mail.smtp.auth")).isEqualTo("true");
        assertThat(realMimeMessage.getFrom()[0].toString()).contains("sender@gmail.com");
        assertThat(realMimeMessage.getAllRecipients()[0].toString()).isEqualTo("student@gmail.com");
    }

    @Test
    @DisplayName("SMTP authentication and delivery failures return false without throwing")
    void testSmtpExceptionsHandledAccurately() {
        JavaMailSenderImpl mockSender = mock(JavaMailSenderImpl.class);
        Properties props = new Properties();
        when(mockSender.getJavaMailProperties()).thenReturn(props);
        when(mockSender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));
        doThrow(new MailAuthenticationException("535-5.7.8 Username and Password not accepted"))
                .when(mockSender).send(any(MimeMessage.class));

        System.setProperty("GMAIL_USERNAME", "sender@gmail.com");
        System.setProperty("GMAIL_APP_PASSWORD", "wrong pass word here");

        EmailServiceImpl service = new EmailServiceImpl(mockSender);
        assertThat(service.sendVerificationEmail("student@gmail.com", "123456", "Student")).isFalse();

        doThrow(new MailSendException("Connection timed out"))
                .when(mockSender).send(any(MimeMessage.class));
        assertThat(service.sendPasswordResetEmail("student@gmail.com", "654321", "Student")).isFalse();
    }

    @Test
    @DisplayName("Unconfigured credentials safely abort sending without false success")
    void testUnconfiguredMailAbortsCleanly() {
        JavaMailSenderImpl mockSender = mock(JavaMailSenderImpl.class);
        EmailServiceImpl service = new EmailServiceImpl(mockSender) {
            @Override
            protected String readEnv(String key) {
                return "";
            }

            @Override
            protected String readFromDotEnv(String key) {
                return null;
            }
        };

        assertThat(service.isMailConfigured()).isFalse();
        assertThat(service.sendVerificationEmail("student@gmail.com", "123456", "Student")).isFalse();
        assertThat(service.sendPasswordResetEmail("student@gmail.com", "654321", "Student")).isFalse();
        verify(mockSender, never()).send(any(MimeMessage.class));
    }

    @Test
    @DisplayName("Test profile flags disable env and .env fallback so tests never send real SMTP emails")
    void testDisableEnvAndDotEnvFlagsPreventRealDispatch() {
        JavaMailSenderImpl mockSender = mock(JavaMailSenderImpl.class);
        EmailServiceImpl service = new EmailServiceImpl(mockSender) {
            @Override
            protected String readEnv(String key) {
                // Simulate super honoring allowEnv flag even if OS env exists
                ReflectionTestUtils.setField(this, "mailFrom", "");
                return super.readEnv(key);
            }
        };
        ReflectionTestUtils.setField(service, "allowEnv", false);
        ReflectionTestUtils.setField(service, "allowDotEnv", false);

        assertThat(service.isMailConfigured()).isFalse();
        assertThat(service.sendVerificationEmailWithResult("reset_user@testuni.edu", "123456", "Deepak").sent()).isFalse();
        verify(mockSender, never()).send(any(MimeMessage.class));
    }

    @Test
    @DisplayName("Brevo HTTPS API takes priority over SMTP in auto mode and sends JSON over port 443")
    void testBrevoHttpsApiPreferredInAutoModeOverSmtp() throws Exception {
        JavaMailSenderImpl mockSender = mock(JavaMailSenderImpl.class);
        AtomicReference<String> capturedUrl = new AtomicReference<>();
        AtomicReference<Map<String, String>> capturedHeaders = new AtomicReference<>();
        AtomicReference<String> capturedBody = new AtomicReference<>();

        EmailServiceImpl service = new EmailServiceImpl(mockSender) {
            @Override
            protected HttpPostResponse executeHttpsJsonPost(String url, Map<String, String> headers, String jsonBody) {
                capturedUrl.set(url);
                capturedHeaders.set(headers);
                capturedBody.set(jsonBody);
                return new HttpPostResponse(201, "{\"messageId\":\"<brevo-123>\"}");
            }
        };
        ReflectionTestUtils.setField(service, "allowEnv", false);
        ReflectionTestUtils.setField(service, "allowDotEnv", false);
        ReflectionTestUtils.setField(service, "mailFrom", "gojo46931@gmail.com");
        ReflectionTestUtils.setField(service, "mailPassword", "abcd efgh ijkl mnop");
        ReflectionTestUtils.setField(service, "brevoApiKey", "xkeysib-test-secret-123");

        assertThat(service.isMailConfigured()).isTrue();
        assertThat(service.getMailTransportSummary()).isEqualTo("Brevo HTTPS API (port 443)");
        assertThat(service.getMaskedSenderEmail()).isEqualTo("go***@gmail.com");

        EmailSendResult result = service.sendPasswordResetEmailWithResult("student@example.com", "918273", "Aarav");

        assertThat(result.sent()).isTrue();
        assertThat(result.mailConfigured()).isTrue();
        assertThat(capturedUrl.get()).isEqualTo("https://api.brevo.com/v3/smtp/email");
        assertThat(capturedHeaders.get()).containsEntry("api-key", "xkeysib-test-secret-123");

        JsonNode json = new ObjectMapper().readTree(capturedBody.get());
        assertThat(json.path("sender").path("email").asText()).isEqualTo("gojo46931@gmail.com");
        assertThat(json.path("to").get(0).path("email").asText()).isEqualTo("student@example.com");
        assertThat(json.path("subject").asText()).contains("Password Reset Code");
        assertThat(json.path("htmlContent").asText()).contains("918273");
        verify(mockSender, never()).send(any(MimeMessage.class));
    }

    @Test
    @DisplayName("Brevo HTTP errors and network failures return sanitized failure messages without leaking API keys")
    void testBrevoHttpsApiErrorHandlingAndSecretRedaction() {
        JavaMailSenderImpl mockSender = mock(JavaMailSenderImpl.class);
        EmailServiceImpl unauthorizedService = new EmailServiceImpl(mockSender) {
            @Override
            protected HttpPostResponse executeHttpsJsonPost(String url, Map<String, String> headers, String jsonBody) {
                return new HttpPostResponse(401, "{\"message\":\"Unauthorized key xkeysib-leak-secret\"}");
            }
        };
        ReflectionTestUtils.setField(unauthorizedService, "allowEnv", false);
        ReflectionTestUtils.setField(unauthorizedService, "allowDotEnv", false);
        ReflectionTestUtils.setField(unauthorizedService, "mailFromAddress", "noreply@example.com");
        ReflectionTestUtils.setField(unauthorizedService, "brevoApiKey", "xkeysib-leak-secret");

        EmailSendResult authFail = unauthorizedService.sendVerificationEmailWithResult("student@example.com", "112233", "Riya");
        assertThat(authFail.sent()).isFalse();
        assertThat(authFail.mailConfigured()).isTrue();
        assertThat(authFail.failureMessage()).contains("Brevo API authentication failed");
        assertThat(authFail.failureMessage()).doesNotContain("xkeysib-leak-secret");

        EmailServiceImpl ioFailService = new EmailServiceImpl(mockSender) {
            @Override
            protected HttpPostResponse executeHttpsJsonPost(String url, Map<String, String> headers, String jsonBody)
                    throws IOException {
                throw new IOException("Timed out connecting with xkeysib-leak-secret");
            }
        };
        ReflectionTestUtils.setField(ioFailService, "allowEnv", false);
        ReflectionTestUtils.setField(ioFailService, "allowDotEnv", false);
        ReflectionTestUtils.setField(ioFailService, "mailFromAddress", "noreply@example.com");
        ReflectionTestUtils.setField(ioFailService, "brevoApiKey", "xkeysib-leak-secret");

        EmailSendResult netFail = ioFailService.sendTestEmailWithResult("admin@example.com", "Admin");
        assertThat(netFail.sent()).isFalse();
        assertThat(netFail.failureMessage()).contains("port 443").doesNotContain("xkeysib-leak-secret");
    }

    @Test
    @DisplayName("Resend HTTPS API sends expected Bearer header and payload over port 443")
    void testResendHttpsApiDispatch() throws Exception {
        JavaMailSenderImpl mockSender = mock(JavaMailSenderImpl.class);
        AtomicReference<String> capturedUrl = new AtomicReference<>();
        AtomicReference<Map<String, String>> capturedHeaders = new AtomicReference<>();
        AtomicReference<String> capturedBody = new AtomicReference<>();

        EmailServiceImpl service = new EmailServiceImpl(mockSender) {
            @Override
            protected HttpPostResponse executeHttpsJsonPost(String url, Map<String, String> headers, String jsonBody) {
                capturedUrl.set(url);
                capturedHeaders.set(headers);
                capturedBody.set(jsonBody);
                return new HttpPostResponse(200, "{\"id\":\"re_12345\"}");
            }
        };
        ReflectionTestUtils.setField(service, "allowEnv", false);
        ReflectionTestUtils.setField(service, "allowDotEnv", false);
        ReflectionTestUtils.setField(service, "mailFromAddress", "otp@placementdsa.dev");
        ReflectionTestUtils.setField(service, "resendApiKey", "re_test_key_999");

        assertThat(service.isMailConfigured()).isTrue();
        assertThat(service.getMailTransportSummary()).isEqualTo("Resend HTTPS API (port 443)");

        EmailSendResult result = service.sendVerificationEmailWithResult("user@gmail.com", "654321", "Karan");

        assertThat(result.sent()).isTrue();
        assertThat(capturedUrl.get()).isEqualTo("https://api.resend.com/emails");
        assertThat(capturedHeaders.get()).containsEntry("Authorization", "Bearer re_test_key_999");

        JsonNode json = new ObjectMapper().readTree(capturedBody.get());
        assertThat(json.path("from").asText()).isEqualTo("Placement DSA <otp@placementdsa.dev>");
        assertThat(json.path("to").get(0).asText()).isEqualTo("user@gmail.com");
        assertThat(json.path("html").asText()).contains("654321");
        verify(mockSender, never()).send(any(MimeMessage.class));
    }

    @Test
    @DisplayName("Explicit EMAIL_PROVIDER mode forces SMTP or flags missing sender cleanly")
    void testExplicitProviderSelectionAndMissingSenderMessage() throws Exception {
        JavaMailSenderImpl mockSender = mock(JavaMailSenderImpl.class);
        Properties props = new Properties();
        when(mockSender.getJavaMailProperties()).thenReturn(props);
        when(mockSender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));

        // 1. Force SMTP even though BREVO_API_KEY is present
        EmailServiceImpl smtpForced = new EmailServiceImpl(mockSender);
        ReflectionTestUtils.setField(smtpForced, "allowEnv", false);
        ReflectionTestUtils.setField(smtpForced, "allowDotEnv", false);
        ReflectionTestUtils.setField(smtpForced, "mailProvider", "smtp");
        ReflectionTestUtils.setField(smtpForced, "brevoApiKey", "xkeysib-ignored");
        ReflectionTestUtils.setField(smtpForced, "mailFrom", "sender@gmail.com");
        ReflectionTestUtils.setField(smtpForced, "mailPassword", "abcd efgh ijkl mnop");

        assertThat(smtpForced.getMailTransportSummary()).isEqualTo("Gmail SMTP (smtp.gmail.com:587)");
        assertThat(smtpForced.sendVerificationEmail("student@gmail.com", "555111", "Sia")).isTrue();
        verify(mockSender, times(1)).send(any(MimeMessage.class));

        // 2. Brevo key provided without sender email fails cleanly with actionable message
        EmailServiceImpl missingSender = new EmailServiceImpl(mockSender);
        ReflectionTestUtils.setField(missingSender, "allowEnv", false);
        ReflectionTestUtils.setField(missingSender, "allowDotEnv", false);
        ReflectionTestUtils.setField(missingSender, "mailProvider", "brevo");
        ReflectionTestUtils.setField(missingSender, "brevoApiKey", "xkeysib-valid-key");

        assertThat(missingSender.isMailConfigured()).isFalse();
        EmailSendResult res = missingSender.sendPasswordResetEmailWithResult("user@gmail.com", "000111", "Sia");
        assertThat(res.sent()).isFalse();
        assertThat(res.mailConfigured()).isFalse();
        assertThat(res.failureMessage()).contains("EMAIL_FROM");
    }

    @Test
    @DisplayName("Resend defaults to onboarding@resend.dev when EMAIL_FROM is unset and surfaces 403 domain details safely")
    void testResendDefaultsToOnboardingSenderAndSurfacesForbiddenDetails() throws Exception {
        JavaMailSenderImpl mockSender = mock(JavaMailSenderImpl.class);
        AtomicReference<String> capturedBody = new AtomicReference<>();

        EmailServiceImpl sandboxService = new EmailServiceImpl(mockSender) {
            @Override
            protected HttpPostResponse executeHttpsJsonPost(String url, Map<String, String> headers, String jsonBody) {
                capturedBody.set(jsonBody);
                return new HttpPostResponse(200, "{\"id\":\"re_sandbox_1\"}");
            }
        };
        ReflectionTestUtils.setField(sandboxService, "allowEnv", false);
        ReflectionTestUtils.setField(sandboxService, "allowDotEnv", false);
        // Simulate Render having GMAIL_USERNAME set while EMAIL_FROM is omitted
        ReflectionTestUtils.setField(sandboxService, "mailFrom", "gojo46931@gmail.com");
        ReflectionTestUtils.setField(sandboxService, "resendApiKey", "re_test_sandbox_key");

        assertThat(sandboxService.isMailConfigured()).isTrue();
        assertThat(sandboxService.getMailTransportSummary()).isEqualTo("Resend HTTPS API (port 443)");
        assertThat(sandboxService.getMaskedSenderEmail()).isEqualTo("on***@resend.dev");

        EmailSendResult ok = sandboxService.sendPasswordResetEmailWithResult("gojo46931@gmail.com", "778899", "Student");
        assertThat(ok.sent()).isTrue();
        JsonNode json = new ObjectMapper().readTree(capturedBody.get());
        assertThat(json.path("from").asText()).isEqualTo("Placement DSA <onboarding@resend.dev>");
        verify(mockSender, never()).send(any(MimeMessage.class));

        EmailServiceImpl forbiddenService = new EmailServiceImpl(mockSender) {
            @Override
            protected HttpPostResponse executeHttpsJsonPost(String url, Map<String, String> headers, String jsonBody) {
                return new HttpPostResponse(403,
                        "{\"message\":\"You can only send testing emails to your own email address (gojo46931@gmail.com). re_secret_hidden\"}");
            }
        };
        ReflectionTestUtils.setField(forbiddenService, "allowEnv", false);
        ReflectionTestUtils.setField(forbiddenService, "allowDotEnv", false);
        ReflectionTestUtils.setField(forbiddenService, "resendApiKey", "re_secret_hidden");

        EmailSendResult forbidden = forbiddenService.sendPasswordResetEmailWithResult("other@gmail.com", "112233", "Other");
        assertThat(forbidden.sent()).isFalse();
        assertThat(forbidden.failureMessage()).contains("You can only send testing emails to your own email address");
        assertThat(forbidden.failureMessage()).doesNotContain("re_secret_hidden");
    }
}
