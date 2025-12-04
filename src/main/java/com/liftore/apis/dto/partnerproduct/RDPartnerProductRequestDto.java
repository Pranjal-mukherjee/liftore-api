package com.liftore.apis.dto.partnerproduct;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class RDPartnerProductRequestDto {

    @NotNull(message = "Partner could not be blank")
    private Long partnerId;
    @NotNull(message = "Product could not be blank")
    private Long productId;
    private double price;
    private double discountPercentage;
    private boolean showInTrending;
    private boolean showInPopular;

    public Long getPartnerId() {
        return partnerId;
    }

    public void setPartnerId(Long partnerId) {
        this.partnerId = partnerId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(double discountPercentage) {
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

}