package com.liftore.apis.dto.rating;

import com.liftore.apis.dto.review.RDReviewRequestDto;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public class RDRatingRequestDto {
    @NotNull(message = "Product id is required.")
    private Long productId;
    @NotNull(message = "Rating is required.")
    private Double rating;
    private RDReviewRequestDto review;
    private Instant createdAt;

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public RDReviewRequestDto getReview() {
        return review;
    }

    public void setReview(RDReviewRequestDto review) {
        this.review = review;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}