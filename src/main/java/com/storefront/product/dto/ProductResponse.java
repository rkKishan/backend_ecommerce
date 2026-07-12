package com.storefront.product.dto;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String title,
        String description,
        BigDecimal price,
        String imageUrl,
        Long categoryId,
        String categoryName,
        Integer stockQuantity
) {
}
