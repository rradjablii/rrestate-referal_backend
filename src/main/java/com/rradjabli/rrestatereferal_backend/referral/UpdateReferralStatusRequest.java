package com.rradjabli.rrestatereferal_backend.referral;

import jakarta.validation.constraints.NotNull;

public record UpdateReferralStatusRequest(
        @NotNull(message = "Status is required") ReferralStatus status
) {
}
