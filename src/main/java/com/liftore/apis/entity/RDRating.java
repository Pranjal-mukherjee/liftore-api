package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "rdes_rating")
public class RDRating extends RDBaseEntity {

    @ManyToOne
    private RDUser user;

    @ManyToOne
    private RDProduct product;
    private String partner;

    private Double rating;
    @OneToOne(mappedBy = "rating")
    private RDReview review;

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public RDReview getReview() {
        return review;
    }

    public void setReview(RDReview review) {
        this.review = review;
    }

    public RDUser getUser() {
        return user;
    }

    public void setUser(RDUser user) {
        this.user = user;
    }

    public RDProduct getProduct() {
        return product;
    }

    public void setProduct(RDProduct product) {
        this.product = product;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }
}
