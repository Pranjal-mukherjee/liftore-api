package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "rdes_partner_product")
public class RDPartnerProduct extends RDBaseEntity {

    private String partner;
    private Long productId;
    private Double lowestPrice;
    @Column(name = "lowest_mrp")
    private Double lowestMRP;
    private Double discountPercentage;
    @Column(columnDefinition = "TINYINT(1) NOT NULL DEFAULT FALSE", nullable = false)
    private boolean showInTrending;
    @Column(columnDefinition = "TINYINT(1) NOT NULL DEFAULT FALSE", nullable = false)
    private boolean showInPopular;
    @Column(columnDefinition = "TINYINT(1) NOT NULL DEFAULT FALSE", nullable = false)
    private boolean showInLatest;
    @Column(columnDefinition = "TINYINT(1) NOT NULL DEFAULT FALSE", nullable = false)
    private boolean showInRecommended;
    private Double overallRating;

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Double getLowestPrice() {
        return lowestPrice;
    }

    public void setLowestPrice(Double lowestPrice) {
        this.lowestPrice = lowestPrice;
    }

    public Double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(Double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public boolean isShowInTrending() {
        return showInTrending;
    }

    public void setShowInTrending(boolean showInTrending) {
        this.showInTrending = showInTrending;
    }

    public boolean isShowInPopular() {
        return showInPopular;
    }

    public void setShowInPopular(boolean showInPopular) {
        this.showInPopular = showInPopular;
    }

    public boolean isShowInLatest() {
        return showInLatest;
    }

    public void setShowInLatest(boolean showInLatest) {
        this.showInLatest = showInLatest;
    }

    public Double getOverallRating() {
        return overallRating;
    }

    public void setOverallRating(Double overallRating) {
        this.overallRating = overallRating;
    }

    public boolean isShowInRecommended() {
        return showInRecommended;
    }

    public void setShowInRecommended(boolean showInRecommended) {
        this.showInRecommended = showInRecommended;
    }

    public Double getLowestMRP() {
        return lowestMRP;
    }

    public void setLowestMRP(Double lowestMRP) {
        this.lowestMRP = lowestMRP;
    }
}