package com.liftore.apis.external.apis.dto;

import com.liftore.apis.enums.RDShippingModes;

import java.time.Instant;

public class RDOrderServiceAbilityResponseDTO {
    private Long shippingId;
    private Long shippingCost;
    private RDShippingModes mode;
    private Instant estimatedDeliveryDate;

    public Long getShippingId() {
        return shippingId;
    }

    public void setShippingId(Long shippingId) {
        this.shippingId = shippingId;
    }

    public Long getShippingCost() {
        return shippingCost;
    }

    public void setShippingCost(Long shippingCost) {
        this.shippingCost = shippingCost;
    }

    public Instant getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }

    public void setEstimatedDeliveryDate(Instant estimatedDeliveryDate) {
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    public RDShippingModes getMode() {
        return mode;
    }

    public void setMode(RDShippingModes mode) {
        this.mode = mode;
    }

}
