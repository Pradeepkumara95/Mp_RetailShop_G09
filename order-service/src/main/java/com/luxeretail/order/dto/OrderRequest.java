package com.luxeretail.order.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record OrderRequest(
        @NotBlank(message = "productId is required") String productId,
        @Min(value = 1, message = "quantity must be at least 1") int quantity,
        @NotBlank(message = "customerEmail is required") @Email(message = "valid email required") String customerEmail
) {
}
