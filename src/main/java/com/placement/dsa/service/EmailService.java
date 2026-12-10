package com.placement.dsa.service;

public interface EmailService {
    boolean sendVerificationEmail(String toEmail, String otp, String fullName);
    boolean sendPasswordResetEmail(String toEmail, String otp, String fullName);
    boolean isMailConfigured();

    default EmailSendResult sendVerificationEmailWithResult(String toEmail, String otp, String fullName) {
        boolean configured = isMailConfigured();
        boolean ok = sendVerificationEmail(toEmail, otp, fullName);
        if (ok) {
            return EmailSendResult.success();
        }
        String fallbackMsg = configured
                ? "Email delivery failed via Gmail SMTP. Please retry shortly."
                : "Gmail SMTP credentials (GMAIL_USERNAME / GMAIL_APP_PASSWORD) are not configured on the server.";
        return EmailSendResult.failure(configured, fallbackMsg);
    }

    default EmailSendResult sendPasswordResetEmailWithResult(String toEmail, String otp, String fullName) {
        boolean configured = isMailConfigured();
        boolean ok = sendPasswordResetEmail(toEmail, otp, fullName);
        if (ok) {
            return EmailSendResult.success();
        }
        String fallbackMsg = configured
                ? "Password reset email delivery failed via Gmail SMTP. Please retry shortly."
                : "Gmail SMTP credentials (GMAIL_USERNAME / GMAIL_APP_PASSWORD) are not configured on the server.";
        return EmailSendResult.failure(configured, fallbackMsg);
    }

    default EmailSendResult sendTestEmailWithResult(String toEmail, String recipientName) {
        boolean configured = isMailConfigured();
        if (!configured) {
            return EmailSendResult.failure(false,
                    "Gmail SMTP credentials (GMAIL_USERNAME / GMAIL_APP_PASSWORD) are not configured on the server.");
        }
        return EmailSendResult.success();
    }

    default String getMaskedSenderEmail() {
        return "";
    }

    default String getMailTransportSummary() {
        return isMailConfigured() ? "Gmail SMTP (smtp.gmail.com:587)" : "Not Configured";
    }
}
