package com.rradjabli.rrestatereferal_backend.listing;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record CreateListingRequest(
        @NotBlank(message = "Title is required") String title,
        @NotBlank(message = "Description is required") String description,
        @NotNull(message = "Property type is required") PropertyType propertyType,
        @NotNull(message = "Price is required") @DecimalMin(value = "0.01", message = "Price must be positive") BigDecimal price,
        @NotNull(message = "Commission percent is required")
        @DecimalMin(value = "0.1", inclusive = true, message = "Commission percent must be greater than 0")
        @DecimalMax(value = "100", message = "Commission percent must be at most 100")
        BigDecimal commissionPercent,
        @NotNull(message = "Address is required") @Valid AddressRequest address,
        Integer bedrooms,
        Double bathrooms,
        Integer areaSqft,
        List<String> imageUrls
) {
}
