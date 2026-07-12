package com.storefront.admin;

public record AutoTagResponse(
        String seoTitle,
        String description,
        String categoryName,
        Long categoryId
) {
}
