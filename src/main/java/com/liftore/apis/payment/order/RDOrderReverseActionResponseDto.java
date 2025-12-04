package com.liftore.apis.payment.order;

import com.liftore.apis.enums.RDOrderReverseActionRequestType;
import com.liftore.apis.enums.RDOrderReverseActionStatus;
import com.liftore.apis.enums.RDPaymentStatus;

public class RDOrderReverseActionResponseDto {
    private String orderPrimaryId;
    private Long productId;
    private Long variantId;
    private String partner;
    private Double returnAmount;
    private String reason;
    private RDOrderReverseActionStatus reverseActionStatus;
    private RDPaymentStatus paymentStatus;
    private RDOrderReverseActionRequestType requestType;

    public String getOrderPrimaryId() {
        return orderPrimaryId;
    }

    public void setOrderPrimaryId(String orderPrimaryId) {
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

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public Double getReturnAmount() {
        return returnAmount;
    }

    public void setReturnAmount(Double returnAmount) {
        this.returnAmount = returnAmount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public RDOrderReverseActionStatus getReverseActionStatus() {
        return reverseActionStatus;
    }

    public void setReverseActionStatus(RDOrderReverseActionStatus reverseActionStatus) {
        this.reverseActionStatus = reverseActionStatus;
    }

    public RDPaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(RDPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public RDOrderReverseActionRequestType getRequestType() {
        return requestType;
    }

    public void setRequestType(RDOrderReverseActionRequestType requestType) {
        this.requestType = requestType;
    }
}
