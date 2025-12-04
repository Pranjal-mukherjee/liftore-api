package com.liftore.apis.dto.partnerproduct;

public class RDPartnerProductVariantSellerCartDto {
    private Long productId;
    private Long variantId;
    private Double price;
    private Double discountPercentage;
    private int quantity;
    private Long sellerId;
    private String partner;
    private int userCartQuantity;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(Double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public int getUserCartQuantity() {
        return userCartQuantity;
    }

    public void setUserCartQuantity(int userCartQuantity) {
        this.userCartQuantity = userCartQuantity;
    }
}
