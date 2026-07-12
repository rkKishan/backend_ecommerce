package com.storefront.review;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "review_summaries")
@Getter
@Setter
@NoArgsConstructor
public class ReviewSummary {

    @Id
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "summary_json", nullable = false, columnDefinition = "TEXT")
    private String summaryJson;

    @Column(name = "review_count", nullable = false)
    private Integer reviewCount;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt = Instant.now();
}
