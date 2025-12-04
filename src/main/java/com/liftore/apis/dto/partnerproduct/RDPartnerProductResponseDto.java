package com.liftore.apis.dto.partnerproduct;

public class RDPartnerProductResponseDto {
    private Long id;
    private Long partnerId;
    private Long productId;
    private double price;
    private Double mrp;
    private double discountPercentage;
    private boolean showInTrending;
    private boolean showInPopular;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Double getMrp() {
        return mrp;
    }

    public void setMrp(Double mrp) {
        this.mrp = mrp;
    }
}