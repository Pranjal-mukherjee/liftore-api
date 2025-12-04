package com.liftore.apis.dto.user.cart;

import com.liftore.apis.enums.RDProductStatus;

import java.util.UUID;

public class RDUserCartResponseDto {

    private Long id;
    private Long productId;
    private Long variantId;
    private Integer quantity;
    private RDProductStatus status;
    private UUID productCode;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public UUID getProductCode() {
        return productCode;
    }

    public void setProductCode(UUID productCode) {
        this.productCode = productCode;
    }
}