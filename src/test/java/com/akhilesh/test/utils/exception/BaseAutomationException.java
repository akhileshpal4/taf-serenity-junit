package com.akhilesh.test.utils.exception;

import java.time.LocalDateTime;

public class BaseAutomationException extends RuntimeException {

    private final String errorCode;
    private final LocalDateTime timestamp;

    public BaseAutomationException(String message) {
        super(message);
        this.errorCode = null;
        this.timestamp = LocalDateTime.now();
    }

    public BaseAutomationException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = null;
        this.timestamp = LocalDateTime.now();
    }

    public BaseAutomationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
    }

    public BaseAutomationException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
    }

    public String getErrorCode() {
        return errorCode;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format("BaseAutomationException{" +
                        "message='%s', " +
                        "errorCode='%s', " +
                        "timestamp=%s}",
                getMessage(), errorCode, timestamp);
    }
}
