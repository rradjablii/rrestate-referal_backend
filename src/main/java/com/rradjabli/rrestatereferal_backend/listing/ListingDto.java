package com.rradjabli.rrestatereferal_backend.listing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ListingDto(
        String id,
        String sellerId,
        String sellerName,
        String title,
        String description,
        PropertyType propertyType,
        ListingStatus status,
        BigDecimal price,
        BigDecimal commissionPercent,
        Address address,
        Integer bedrooms,
        Double bathrooms,
        Integer areaSqft,
        List<String> imageUrls,
        Instant createdAt,
        Instant updatedAt
) {
    public static ListingDto from(Listing listing, String sellerName) {
        return new ListingDto(
                listing.getId().toString(),
                listing.getSellerId().toString(),
                sellerName,
                listing.getTitle(),
                listing.getDescription(),
                listing.getPropertyType(),
                listing.getStatus(),
                listing.getPrice(),
                listing.getCommissionPercent(),
                listing.getAddress(),
                listing.getBedrooms(),
                listing.getBathrooms(),
                listing.getAreaSqft(),
                listing.getImageUrls(),
                listing.getCreatedAt(),
                listing.getUpdatedAt()
        );
    }
}
