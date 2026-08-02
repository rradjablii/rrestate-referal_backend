package com.rradjabli.rrestatereferal_backend.common.exception;

import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

/**
 * For manual (non-Bean-Validation) 422s, e.g. business rules like
 * "roles array must not be empty" that a plain @NotEmpty can't express
 * once combined with "field is optional but if present must be non-empty".
 */
public class ValidationException extends ApiException {

    public ValidationException(String message, Map<String, List<String>> details) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "VALIDATION_ERROR", message, details);
    }
}
