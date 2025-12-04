package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "rdes_product_seller")
public class RDProductSeller extends RDBaseEntity {
    private long sellerId;
    private long productId;
    private double price;
    private double priceIncludingGST;
    private String sku;
    private long quantity;
    private long variantId;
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

    public long getVariantId() {
        return variantId;
    }

    public void setVariantId(long variantId) {
        this.variantId = variantId;
    }

    public double getPriceIncludingGST() {
        return priceIncludingGST;
    }

    public void setPriceIncludingGST(double priceIncludingGST) {
        this.priceIncludingGST = priceIncludingGST;
    }

    @Override
    public String toString() {
        return "RDProductSeller{" +
                "sellerId=" + sellerId +
                ", productId=" + productId +
                ", price=" + price +
                ", sku='" + sku + '\'' +
                ", quantity=" + quantity +
                ", variantId=" + variantId +
                '}';
    }
}