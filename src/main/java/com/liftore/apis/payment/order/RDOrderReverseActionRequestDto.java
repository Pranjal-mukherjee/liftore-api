package com.liftore.apis.payment.order;

import com.liftore.apis.enums.RDOrderReverseActionRequestType;
import jakarta.validation.constraints.NotNull;

public class RDOrderReverseActionRequestDto {
    @NotNull(message = "Order id is mandatory")
    private Long orderPrimaryId;

    @NotNull(message = "Product id is mandatory")
    private Long productId;

    @NotNull(message = "Variant id is mandatory")
    private Long variantId;

    @NotNull(message = "Request Type is mandatory")
    private RDOrderReverseActionRequestType requestType;

    public Long getOrderPrimaryId() {
        return orderPrimaryId;
    }

    public void setOrderPrimaryId(Long orderPrimaryId) {
        this.orderPrimaryId = orderPrimaryId;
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

    public RDOrderReverseActionRequestType getRequestType() {
        return requestType;
    }

    public void setRequestType(RDOrderReverseActionRequestType requestType) {
        this.requestType = requestType;
    }
}
