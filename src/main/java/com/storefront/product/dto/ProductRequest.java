package com.storefront.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank String title,
        String description,
        @NotNull @DecimalMin("0.0") BigDecimal price,
        String imageUrl,
        Long categoryId,
        @NotNull Integer stockQuantity
) {
}
