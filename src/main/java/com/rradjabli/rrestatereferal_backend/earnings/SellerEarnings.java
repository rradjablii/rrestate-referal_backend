package com.rradjabli.rrestatereferal_backend.earnings;

import java.math.BigDecimal;

public record SellerEarnings(
        long activeReferralsCount,
        long pendingConfirmationCount,
        BigDecimal totalPaidOut
) {
}
