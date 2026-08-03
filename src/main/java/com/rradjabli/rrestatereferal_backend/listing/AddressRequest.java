package com.rradjabli.rrestatereferal_backend.listing;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(
        @NotBlank(message = "Address line 1 is required") String line1,
        @NotBlank(message = "City is required") String city,
        @NotBlank(message = "State is required") String state,
        @NotBlank(message = "Zip code is required") String zipCode,
        @NotBlank(message = "Country is required") String country
) {
    public Address toAddress() {
        return new Address(line1, city, state, zipCode, country);
    }
}
