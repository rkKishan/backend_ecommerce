package com.storefront.review;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.storefront.review.dto.ReviewSummaryResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Generates a 3-bullet "general consensus" summary from a product's reviews and
 * caches it in review_summaries. Regenerates only when the review count has
 * changed or the cache has expired, so the LLM isn't called on every page load.
 */
@Service
public class ReviewSummaryService {

    private static final int MAX_REVIEWS_IN_PROMPT = 50;

    private final ReviewRepository reviewRepository;
    private final ReviewSummaryRepository summaryRepository;
    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;
    private final ReviewSummaryProperties properties;

    public ReviewSummaryService(ReviewRepository reviewRepository,
                                 ReviewSummaryRepository summaryRepository,
                                 ChatClient chatClient,
                                 ObjectMapper objectMapper,
                                 ReviewSummaryProperties properties) {
        this.reviewRepository = reviewRepository;
        this.summaryRepository = summaryRepository;
        this.chatClient = chatClient;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    @Transactional
    public ReviewSummaryResponse getOrGenerate(Long productId) {
        long reviewCount = reviewRepository.countByProductId(productId);
        if (reviewCount < properties.minReviewsForSummary()) {
            return ReviewSummaryResponse.unavailable((int) reviewCount);
        }

        Optional<ReviewSummary> cached = summaryRepository.findById(productId);
        if (cached.isPresent() && isFresh(cached.get(), reviewCount)) {
            return new ReviewSummaryResponse(true, readHighlights(cached.get()), (int) reviewCount, true);
        }

        List<String> highlights = generateHighlights(productId);

        ReviewSummary summary = cached.orElseGet(ReviewSummary::new);
        summary.setProductId(productId);
        summary.setReviewCount((int) reviewCount);
        summary.setGeneratedAt(Instant.now());
        summary.setSummaryJson(writeHighlights(highlights));
        summaryRepository.save(summary);

        return new ReviewSummaryResponse(true, highlights, (int) reviewCount, false);
    }

    private boolean isFresh(ReviewSummary summary, long currentReviewCount) {
        boolean sameReviewCount = summary.getReviewCount() == currentReviewCount;
        boolean withinTtl = summary.getGeneratedAt()
                .isAfter(Instant.now().minus(Duration.ofHours(properties.cacheTtlHours())));
        return sameReviewCount && withinTtl;
    }

    private List<String> generateHighlights(Long productId) {
        List<Review> reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId).stream()
                .limit(MAX_REVIEWS_IN_PROMPT)
                .toList();

        String reviewText = reviews.stream()
                .map(r -> "- (%d/5) %s".formatted(r.getRating(), r.getBody()))
                .reduce("", (a, b) -> a + b + "\n");

        String prompt = """
                You are summarizing customer reviews for an e-commerce product page.
                Read the reviews below and produce exactly 3 short bullet points capturing
                the general consensus - mix genuine praise and genuine complaints where they
                exist, don't invent anything not supported by the reviews.

                Reviews:
                %s
                """.formatted(reviewText);

        ReviewHighlights result = chatClient.prompt()
                .user(prompt)
                .call()
                .entity(ReviewHighlights.class);

        return result != null && result.highlights() != null ? result.highlights() : List.of();
    }

    private List<String> readHighlights(ReviewSummary summary) {
        try {
            return objectMapper.readValue(summary.getSummaryJson(), objectMapper.getTypeFactory()
                    .constructCollectionType(List.class, String.class));
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }

    private String writeHighlights(List<String> highlights) {
        try {
            return objectMapper.writeValueAsString(highlights);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize review highlights", e);
        }
    }
}
