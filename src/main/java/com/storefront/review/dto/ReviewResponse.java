package com.storefront.review.dto;

import java.time.Instant;

public record ReviewResponse(
        Long id,
        Short rating,
        String body,
        Instant createdAt
) {
}
