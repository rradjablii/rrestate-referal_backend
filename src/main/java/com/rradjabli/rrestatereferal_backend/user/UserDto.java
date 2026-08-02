package com.rradjabli.rrestatereferal_backend.user;

import java.time.Instant;
import java.util.Set;

public record UserDto(
        String id,
        String fullName,
        String email,
        Set<Role> roles,
        boolean isVerified,
        Instant createdAt
) {
    public static UserDto from(User user) {
        return new UserDto(
                user.getId().toString(),
                user.getFullName(),
                user.getEmail(),
                user.getRoles(),
                user.isVerified(),
                user.getCreatedAt()
        );
    }
}
