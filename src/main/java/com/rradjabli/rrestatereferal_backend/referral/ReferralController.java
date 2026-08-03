package com.rradjabli.rrestatereferal_backend.referral;

import com.rradjabli.rrestatereferal_backend.common.dto.PagedResponse;
import com.rradjabli.rrestatereferal_backend.user.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/referrals")
public class ReferralController {

    private final ReferralService referralService;

    public ReferralController(ReferralService referralService) {
        this.referralService = referralService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReferralResponse create(@AuthenticationPrincipal UserPrincipal principal,
                                    @Valid @RequestBody CreateReferralRequest request) {
        return new ReferralResponse(referralService.create(principal.getUser(), request));
    }

    @GetMapping
    public PagedResponse<ReferralDto> list(@AuthenticationPrincipal UserPrincipal principal,
                                            @RequestParam(required = false) String view,
                                            @RequestParam(required = false) ReferralStatus status,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int pageSize) {
        return referralService.list(principal.getUser(), view, status, page, pageSize);
    }

    @PatchMapping("/{id}/buyer")
    public ReferralResponse submitBuyer(@AuthenticationPrincipal UserPrincipal principal,
                                         @PathVariable UUID id,
                                         @Valid @RequestBody SubmitBuyerRequest request) {
        return new ReferralResponse(referralService.submitBuyer(principal.getUser(), id, request));
    }

    @PatchMapping("/{id}/status")
    public ReferralResponse updateStatus(@AuthenticationPrincipal UserPrincipal principal,
                                          @PathVariable UUID id,
                                          @Valid @RequestBody UpdateReferralStatusRequest request) {
        return new ReferralResponse(referralService.updateStatus(principal.getUser(), id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        referralService.delete(principal.getUser(), id);
    }
}
