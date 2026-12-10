package com.placement.dsa.service;

public record EmailSendResult(boolean sent, boolean mailConfigured, String failureMessage) {

    public static EmailSendResult success() {
        return new EmailSendResult(true, true, null);
    }

    public static EmailSendResult failure(boolean mailConfigured, String failureMessage) {
        return new EmailSendResult(false, mailConfigured, failureMessage);
    }
}
