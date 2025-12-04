package com.liftore.apis.dto.email;

import com.liftore.apis.payment.order.RDOrderShipmentItemDto;

import java.util.List;

public class RDOrderResponseDto {
    private String shipTo;
    private String orderId;
    private String createdAt;
    private Double totalAmount;
    private List<RDOrderShipmentItemDto> items;

    public String getShipTo() {
        return shipTo;
    }

    public void setShipTo(String shipTo) {
        this.shipTo = shipTo;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<RDOrderShipmentItemDto> getItems() {
        return items;
    }

    public void setItems(List<RDOrderShipmentItemDto> items) {
        this.items = items;
    }
}
