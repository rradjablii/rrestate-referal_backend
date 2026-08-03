package com.rradjabli.rrestatereferal_backend.referral;

import java.math.BigDecimal;
import java.time.Instant;

public record ReferralDto(
        String id,
        String listingId,
        String listingTitle,
        BigDecimal listingPrice,
        BigDecimal commissionPercent,
        BigDecimal commissionAmount,
        String sellerId,
        String sellerName,
        String partnerId,
        String partnerName,
        ReferralStatus status,
        String buyerName,
        String buyerEmail,
        String buyerPhone,
        Instant createdAt,
        Instant updatedAt
) {
    public static ReferralDto from(Referral referral, String sellerName, String partnerName) {
        return new ReferralDto(
                referral.getId().toString(),
                referral.getListingId().toString(),
                referral.getListingTitle(),
                referral.getListingPrice(),
                referral.getCommissionPercent(),
                referral.getCommissionAmount(),
                referral.getSellerId().toString(),
                sellerName,
                referral.getPartnerId().toString(),
                partnerName,
                referral.getStatus(),
                referral.getBuyerName(),
                referral.getBuyerEmail(),
                referral.getBuyerPhone(),
                referral.getCreatedAt(),
                referral.getUpdatedAt()
        );
    }
}
