package com.liftore.apis.dto.review;

import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;

public class RDReviewRequestDto {
    private String review;
    private List<MultipartFile> images;
    private Instant createdAt;

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    public List<MultipartFile> getImages() {
        return images;
    }

    public void setImages(List<MultipartFile> images) {
        this.images = images;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
