package com.liftore.apis.dto.review;

import com.liftore.apis.entity.RDFile;
import com.liftore.apis.entity.RDReview;

import java.time.Instant;
import java.util.List;

public class RDReviewResponseDto {
    private long id;
    private String review;
    private List<RDFile> images;
    private Instant createdAt;
    public RDReviewResponseDto(RDReview review) {
        this.id = review.getId();
        this.review = review.getReview();
        this.createdAt = review.getCreatedAt();
        this.images = review.getImages();
    }

    public RDReviewResponseDto() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    public List<RDFile> getImages() {
        return images;
    }

    public void setImages(List<RDFile> images) {
        this.images = images;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
