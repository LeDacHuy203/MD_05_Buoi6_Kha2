package com.banking.banking_app.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standard error response payload for REST API errors.
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> details
) {
    public ErrorResponse(int status, String error, String message) {
        this(LocalDateTime.now(), status, error, message, null);
    }

    public ErrorResponse(int status, String error, String message, Map<String, String> details) {
        this(LocalDateTime.now(), status, error, message, details);
    }
}
