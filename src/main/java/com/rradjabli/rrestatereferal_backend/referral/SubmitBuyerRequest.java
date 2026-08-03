package com.rradjabli.rrestatereferal_backend.referral;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SubmitBuyerRequest(
        @NotBlank(message = "Buyer name is required") String buyerName,
        @NotBlank(message = "Buyer email is required") @Email(message = "Buyer email must be valid") String buyerEmail,
        String buyerPhone
) {
}
