package com.placement.dsa.ai.chat;

import org.springframework.http.HttpStatus;

public class AssistantException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public enum ErrorKind {
        API_KEY_MISSING(HttpStatus.SERVICE_UNAVAILABLE),
        INVALID_API_KEY(HttpStatus.BAD_GATEWAY),
        RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS),
        NETWORK_ERROR(HttpStatus.SERVICE_UNAVAILABLE),
        SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE),
        BAD_REQUEST(HttpStatus.BAD_REQUEST);

        private final HttpStatus httpStatus;

        ErrorKind(HttpStatus httpStatus) {
            this.httpStatus = httpStatus;
        }

        public HttpStatus getHttpStatus() {
            return httpStatus;
        }
    }

    private final ErrorKind errorKind;

    public AssistantException(ErrorKind errorKind, String message) {
        super(message);
        this.errorKind = errorKind != null ? errorKind : ErrorKind.SERVICE_UNAVAILABLE;
    }

    public AssistantException(ErrorKind errorKind, String message, Throwable cause) {
        super(message, cause);
        this.errorKind = errorKind != null ? errorKind : ErrorKind.SERVICE_UNAVAILABLE;
    }

    public ErrorKind getErrorKind() {
        return errorKind;
    }

    public HttpStatus getHttpStatus() {
        return errorKind.getHttpStatus();
    }
}
