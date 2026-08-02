package com.rradjabli.rrestatereferal_backend.auth;

import com.rradjabli.rrestatereferal_backend.user.UserDto;
import com.rradjabli.rrestatereferal_backend.user.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout() {
        // Stateless JWT: nothing to invalidate server-side. The endpoint exists purely
        // so the frontend has something to call while it clears local state.
        // (Called by clients, so if a request reaches this handler without a valid
        // Authorization header, Spring Security has already rejected it with 401.)
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal UserPrincipal principal) {
        return new UserResponse(UserDto.from(principal.getUser()));
    }
}
