package com.placement.dsa.service;

public enum OtpValidationResult {
    SUCCESS("Verification successful"),
    INVALID("Invalid verification code"),
    EXPIRED("Verification code has expired. Please request a new code."),
    MAX_ATTEMPTS_EXCEEDED("Too many failed attempts. Code has been invalidated. Please request a new one."),
    NOT_FOUND("No active verification code found for this email. Please request a new code.");

    private final String message;

    OtpValidationResult(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return this == SUCCESS;
    }
}
