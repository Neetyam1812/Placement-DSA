package com.placement.dsa;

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

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmailServiceImplUnitTest {

    @AfterEach
    void clearSystemProperties() {
        System.clearProperty("GMAIL_USERNAME");
        System.clearProperty("GMAIL_APP_PASSWORD");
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
}
