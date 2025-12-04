package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.enums.RDProductStatus;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "rdes_user_cart")
public class RDUserCart extends RDBaseEntity {

    @ManyToOne
    @JoinColumn(name = "user_id")
    private RDUser user;
    private Long productId;
    private Long variantId;

    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private RDProductStatus status;
    private String partner;
    private UUID productCode;

    public RDUser getUser() {
        return user;
    }

    public void setUser(RDUser user) {
        this.user = user;
    }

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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public RDProductStatus getStatus() {
        return status;
    }

    public void setStatus(RDProductStatus status) {
        this.status = status;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public UUID getProductCode() {
        return productCode;
    }

    public void setProductCode(UUID productCode) {
        this.productCode = productCode;
    }

    @Override
    public String toString() {
        return "RDUserCart{" +
                "user=" + user +
                ", productId=" + productId +
                ", variantId=" + variantId +
                ", quantity=" + quantity +
                ", status=" + status +
                ", partner='" + partner + '\'' +
                '}';
    }
}