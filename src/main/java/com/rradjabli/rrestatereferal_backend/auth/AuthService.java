package com.rradjabli.rrestatereferal_backend.auth;

import com.rradjabli.rrestatereferal_backend.common.exception.ConflictException;
import com.rradjabli.rrestatereferal_backend.common.exception.UnauthorizedException;
import com.rradjabli.rrestatereferal_backend.config.JwtService;
import com.rradjabli.rrestatereferal_backend.user.User;
import com.rradjabli.rrestatereferal_backend.user.UserDto;
import com.rradjabli.rrestatereferal_backend.user.UserPrincipal;
import com.rradjabli.rrestatereferal_backend.user.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                        AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("EMAIL_ALREADY_EXISTS", "An account with this email already exists");
        }

        User user = User.builder()
                .id(UUID.randomUUID())
                .fullName(request.fullName())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .roles(new HashSet<>(request.roles()))
                .verified(false)
                .build();
        // Flush so @CreationTimestamp populates createdAt on this in-memory instance
        // (via persist(), see User.isNew()) before we build the response DTO from it.
        userRepository.saveAndFlush(user);

        return new AuthResponse(UserDto.from(user), jwtService.generateToken(user.getId()));
    }

    public AuthResponse login(LoginRequest request) {
        try {
            var authToken = new UsernamePasswordAuthenticationToken(request.email(), request.password());
            var authentication = authenticationManager.authenticate(authToken);
            User user = ((UserPrincipal) authentication.getPrincipal()).getUser();
            return new AuthResponse(UserDto.from(user), jwtService.generateToken(user.getId()));
        } catch (BadCredentialsException e) {
            throw new UnauthorizedException("INVALID_CREDENTIALS", "Invalid email or password");
        }
    }
}
