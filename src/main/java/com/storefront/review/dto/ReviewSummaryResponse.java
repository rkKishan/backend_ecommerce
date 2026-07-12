package com.storefront.review.dto;

import java.util.List;

public record ReviewSummaryResponse(
        boolean available,
        List<String> highlights,
        int reviewCount,
        boolean fromCache
) {
    public static ReviewSummaryResponse unavailable(int reviewCount) {
        return new ReviewSummaryResponse(false, List.of(), reviewCount, false);
    }
}
