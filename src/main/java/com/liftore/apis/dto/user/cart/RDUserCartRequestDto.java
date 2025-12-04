package com.liftore.apis.dto.user.cart;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class RDUserCartRequestDto {

    @NotNull(message = "Product id is mandatory")
    private Long productId;
    @NotNull(message = "Product variant id is mandatory")
    private Long productVariantId;
    @NotNull(message = "Quantity can not be less then 1")
    @Min(value = 1)
    private Integer quantity;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getProductVariantId() {
        return productVariantId;
    }

    public void setProductVariantId(Long productVariantId) {
        this.productVariantId = productVariantId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}