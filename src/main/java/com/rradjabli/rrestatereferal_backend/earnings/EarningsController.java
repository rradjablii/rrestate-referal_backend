package com.rradjabli.rrestatereferal_backend.earnings;

import com.rradjabli.rrestatereferal_backend.user.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/earnings")
public class EarningsController {

    private final EarningsService earningsService;

    public EarningsController(EarningsService earningsService) {
        this.earningsService = earningsService;
    }

    @GetMapping("/summary")
    public EarningsSummaryResponse summary(@AuthenticationPrincipal UserPrincipal principal) {
        return earningsService.summary(principal.getUser());
    }
}
