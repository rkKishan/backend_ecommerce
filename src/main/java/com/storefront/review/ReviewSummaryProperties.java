package com.storefront.review;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.review-summary")
public record ReviewSummaryProperties(int cacheTtlHours, int minReviewsForSummary) {
}
