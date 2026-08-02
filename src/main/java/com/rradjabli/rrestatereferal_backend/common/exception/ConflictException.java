package com.rradjabli.rrestatereferal_backend.common.exception;

import org.springframework.http.HttpStatus;

/**
 * 409 responses. Unlike NOT_FOUND/FORBIDDEN, the spec uses many distinct codes here
 * (EMAIL_ALREADY_EXISTS, ALREADY_VERIFIED, ALREADY_PROMOTING, INVALID_STATUS, ...),
 * so the code is always caller-supplied rather than fixed.
 */
public class ConflictException extends ApiException {

    public ConflictException(String code, String message) {
        super(HttpStatus.CONFLICT, code, message);
    }
}
