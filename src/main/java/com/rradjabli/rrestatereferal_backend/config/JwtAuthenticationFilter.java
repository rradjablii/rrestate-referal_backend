package com.rradjabli.rrestatereferal_backend.config;

import com.rradjabli.rrestatereferal_backend.user.User;
import com.rradjabli.rrestatereferal_backend.user.UserPrincipal;
import com.rradjabli.rrestatereferal_backend.user.UserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

/**
 * Runs once per request: if a valid Bearer token is present, populates the
 * SecurityContext so downstream @PreAuthorize checks and controllers can see
 * "who is calling." Invalid/expired/missing tokens are simply left unauthenticated
 * here - it's SecurityConfig's authorization rules + AuthenticationEntryPoint that
 * turn "unauthenticated on a protected endpoint" into the 401 response.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                UUID userId = jwtService.parseUserId(token);
                Optional<User> user = userRepository.findById(userId);
                user.ifPresent(this::authenticate);
            } catch (JwtException | IllegalArgumentException ignored) {
                // Malformed/expired/invalid signature: leave the request unauthenticated.
            }
        }

        filterChain.doFilter(request, response);
    }

    private void authenticate(User user) {
        UserPrincipal principal = new UserPrincipal(user);
        var authToken = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }
}
