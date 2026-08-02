package com.rradjabli.rrestatereferal_backend.common.exception;

import org.springframework.http.HttpStatus;

/**
 * For 401s raised inside application logic (e.g. bad login credentials),
 * as opposed to 401s raised by the Security filter chain for missing/invalid tokens
 * (those are handled separately by an AuthenticationEntryPoint — see SecurityConfig).
 */
public class UnauthorizedException extends ApiException {

    public UnauthorizedException(String code, String message) {
        super(HttpStatus.UNAUTHORIZED, code, message);
    }
}
