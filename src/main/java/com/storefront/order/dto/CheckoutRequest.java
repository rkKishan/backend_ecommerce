package com.storefront.order.dto;

import jakarta.validation.constraints.NotBlank;

public record CheckoutRequest(
        @NotBlank String shippingName,
        @NotBlank String shippingAddress
) {
}
