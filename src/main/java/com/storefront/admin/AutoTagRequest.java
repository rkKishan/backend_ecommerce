package com.storefront.admin;

import jakarta.validation.constraints.NotBlank;

public record AutoTagRequest(
        String imageUrl,
        @NotBlank String basicDescription
) {
}
