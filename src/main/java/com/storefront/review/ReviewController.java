package com.storefront.review;

import com.storefront.review.dto.ReviewRequest;
import com.storefront.review.dto.ReviewResponse;
import com.storefront.review.dto.ReviewSummaryResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/{productId}/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewSummaryService reviewSummaryService;

    public ReviewController(ReviewService reviewService, ReviewSummaryService reviewSummaryService) {
        this.reviewService = reviewService;
        this.reviewSummaryService = reviewSummaryService;
    }

    @GetMapping
    public List<ReviewResponse> list(@PathVariable Long productId) {
        return reviewService.listForProduct(productId);
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> create(@PathVariable Long productId, @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.ok(reviewService.create(productId, request));
    }

    @GetMapping("/summary")
    public ReviewSummaryResponse summary(@PathVariable Long productId) {
        return reviewSummaryService.getOrGenerate(productId);
    }
}
