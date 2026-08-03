package com.rradjabli.rrestatereferal_backend.listing;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.util.List;

// Partial<CreateListingRequestDto> & { status?: ListingStatus }: every field is optional,
// null means "leave unchanged" (a PATCH can't distinguish "omitted" from "explicit null"
// without a wrapper type, which isn't worth the complexity for this API surface).
public record UpdateListingRequest(
        String title,
        String description,
        PropertyType propertyType,
        @DecimalMin(value = "0.01", message = "Price must be positive") BigDecimal price,
        @DecimalMin(value = "0.1", message = "Commission percent must be greater than 0")
        @DecimalMax(value = "100", message = "Commission percent must be at most 100")
        BigDecimal commissionPercent,
        @Valid AddressRequest address,
        Integer bedrooms,
        Double bathrooms,
        Integer areaSqft,
        List<String> imageUrls,
        ListingStatus status
) {
}
