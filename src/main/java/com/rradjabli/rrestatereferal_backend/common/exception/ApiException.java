package com.rradjabli.rrestatereferal_backend.common.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * Base type for all exceptions that should be rendered as the spec's
 * { "error": { "code", "message", "details" } } envelope by GlobalExceptionHandler.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String code;
    private final Map<String, java.util.List<String>> details;

    public ApiException(HttpStatus status, String code, String message) {
        this(status, code, message, null);
    }

    public ApiException(HttpStatus status, String code, String message, Map<String, java.util.List<String>> details) {
        super(message);
        this.status = status;
        this.code = code;
        this.details = details;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public Map<String, java.util.List<String>> getDetails() {
        return details;
    }
}
