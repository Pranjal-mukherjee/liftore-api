package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "rdes_review")
public class RDReview extends RDBaseEntity {
    private Long productId;
    @Column(columnDefinition = "TEXT")
    private String review;

    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinTable(name = "rdes_product_review_image_mapping", joinColumns = @JoinColumn(name = "review_id"), inverseJoinColumns = @JoinColumn(name = "image_id"))
    private List<RDFile> images;
    @OneToOne
    private RDRating rating;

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

    public RDRating getRating() {
        return rating;
    }

    public void setRating(RDRating rating) {
        this.rating = rating;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }
}