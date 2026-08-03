package com.rradjabli.rrestatereferal_backend.referral;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateReferralRequest(
        @NotNull(message = "Listing id is required") UUID listingId
) {
}
