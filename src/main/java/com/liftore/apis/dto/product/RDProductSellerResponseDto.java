package com.liftore.apis.dto.product;

import com.liftore.apis.dto.seller.RDSellerBasicDataDto;

public class RDProductSellerResponseDto {
    private long sellerId;
    private long productId;
    private double price;
    private String sku;
    private long quantity;
    private Double sellerPricePercentage;
    private RDSellerBasicDataDto seller;

    public long getSellerId() {
        return sellerId;
    }

    public void setSellerId(long sellerId) {
        this.sellerId = sellerId;
    }

    public long getProductId() {
        return productId;
    }

    public void setProductId(long productId) {
        this.productId = productId;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public long getQuantity() {
        return quantity;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }

    public Double getSellerPricePercentage() {
        return sellerPricePercentage;
    }

    public void setSellerPricePercentage(Double sellerPricePercentage) {
        this.sellerPricePercentage = sellerPricePercentage;
    }

    public RDSellerBasicDataDto getSeller() {
        return seller;
    }

    public void setSeller(RDSellerBasicDataDto seller) {
        this.seller = seller;
    }
}
