package com.liftore.apis.dto.rating;

import com.liftore.apis.dto.review.RDReviewResponseDto;
import com.liftore.apis.dto.user.RDUserBasicInfoResponseDto;
import com.liftore.apis.entity.RDRating;

import java.time.Instant;

public class RDRatingResponseDto {
    private long id;
    private Double rating;
    private RDUserBasicInfoResponseDto user;
    private long productId;
    private RDReviewResponseDto review;
    private Instant createdAt;
    public RDRatingResponseDto(RDRating rating) {
        this.id = rating.getId();
        this.rating = rating.getRating();
        this.user  = new RDUserBasicInfoResponseDto(rating.getUser());
        this.productId = rating.getProduct().getId();
        this.createdAt = rating.getCreatedAt();
        this.review = new RDReviewResponseDto(rating.getReview());
    }

    public RDRatingResponseDto() {
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public RDUserBasicInfoResponseDto getUser() {
        return user;
    }

    public void setUser(RDUserBasicInfoResponseDto user) {
        this.user = user;
    }

    public void setProductId(long productId) {
        this.productId = productId;
    }

    public void setReview(RDReviewResponseDto review) {
        this.review = review;
    }

    public long getId() {
        return id;
    }

    public Double getRating() {
        return rating;
    }

    public long getProductId() {
        return productId;
    }

    public RDReviewResponseDto getReview() {
        return review;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

}
