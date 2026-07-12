package com.storefront.review;

import com.storefront.review.dto.ReviewRequest;
import com.storefront.review.dto.ReviewResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> listForProduct(Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ReviewResponse create(Long productId, ReviewRequest request) {
        Review review = new Review();
        review.setProductId(productId);
        review.setRating(request.rating());
        review.setBody(request.body());
        reviewRepository.save(review);
        return toResponse(review);
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(review.getId(), review.getRating(), review.getBody(), review.getCreatedAt());
    }
}
