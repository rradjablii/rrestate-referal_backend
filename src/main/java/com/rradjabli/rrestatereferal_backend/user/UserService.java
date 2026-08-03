package com.rradjabli.rrestatereferal_backend.user;

import com.rradjabli.rrestatereferal_backend.common.exception.ConflictException;
import com.rradjabli.rrestatereferal_backend.common.exception.ValidationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // The User attached to the request principal was loaded in the JWT filter, outside
    // any transaction, so it's detached here - mutating it does nothing until we save() it
    // explicitly (Hibernate dirty-checking only applies to entities managed by *this*
    // method's transaction).
    @Transactional
    public UserDto updateRoles(User user, UpdateRolesRequest request) {
        if (request.roles() != null) {
            if (request.roles().isEmpty()) {
                throw new ValidationException("Validation failed",
                        Map.of("roles", List.of("At least one role is required")));
            }
            user.setRoles(new HashSet<>(request.roles()));
        }
        return UserDto.from(userRepository.save(user));
    }

    @Transactional
    public void sendVerification(User user) {
        if (user.isVerified()) {
            throw new ConflictException("ALREADY_VERIFIED", "This account is already verified");
        }
        // No email transport for MVP - stub. A real implementation would generate/store
        // a token here and email a confirmation link containing it.
    }

    @Transactional
    public UserDto confirmVerification(User user) {
        if (user.isVerified()) {
            throw new ConflictException("ALREADY_VERIFIED", "This account is already verified");
        }
        user.setVerified(true);
        return UserDto.from(userRepository.save(user));
    }
}
