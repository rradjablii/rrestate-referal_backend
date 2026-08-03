package com.rradjabli.rrestatereferal_backend.user;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PatchMapping
    public UserResponse updateRoles(@AuthenticationPrincipal UserPrincipal principal,
                                     @RequestBody UpdateRolesRequest request) {
        return new UserResponse(userService.updateRoles(principal.getUser(), request));
    }

    @PostMapping("/verification/send")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public VerificationSentResponse sendVerification(@AuthenticationPrincipal UserPrincipal principal) {
        userService.sendVerification(principal.getUser());
        return new VerificationSentResponse(true);
    }

    @PostMapping("/verification/confirm")
    public UserResponse confirmVerification(@AuthenticationPrincipal UserPrincipal principal) {
        return new UserResponse(userService.confirmVerification(principal.getUser()));
    }
}
