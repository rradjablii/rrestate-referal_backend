package com.rradjabli.rrestatereferal_backend.auth;

import com.rradjabli.rrestatereferal_backend.user.UserDto;

public record AuthResponse(UserDto user, String accessToken) {
}
