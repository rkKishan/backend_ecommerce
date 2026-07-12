package com.storefront.cart.dto;

import java.math.BigDecimal;

public record CartItemResponse(
        Long productId,
        String title,
        String imageUrl,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal lineTotal
) {
}
