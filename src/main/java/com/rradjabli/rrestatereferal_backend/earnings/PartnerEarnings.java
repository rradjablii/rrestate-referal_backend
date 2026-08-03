package com.rradjabli.rrestatereferal_backend.earnings;

import java.math.BigDecimal;

public record PartnerEarnings(
        long activeCount,
        long pendingCount,
        BigDecimal pendingValue,
        BigDecimal totalEarned
) {
}
