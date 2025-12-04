package com.liftore.apis.payment.order;

import com.liftore.apis.dto.seller.RDSellerResponseDto;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;
import jakarta.persistence.Column;

import java.time.Instant;

public class RDAllOrderResponseDto {
    private Long id;
    private Instant orderPlaced;
    private String orderId;
    private Double totalAmount;
    private RDProductStatus orderStatus;
    private String shipTo;
    private RDPaymentStatus paymentStatus;
    private String shipmentMobileNumber;
    private String shipmentAddress;
    private String partner;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getOrderPlaced() {
        return orderPlaced;
    }

    public void setOrderPlaced(Instant orderPlaced) {
        this.orderPlaced = orderPlaced;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public RDProductStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(RDProductStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getShipTo() {
        return shipTo;
    }

    public void setShipTo(String shipTo) {
        this.shipTo = shipTo;
    }

    public RDPaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(RDPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getShipmentMobileNumber() {
        return shipmentMobileNumber;
    }

    public void setShipmentMobileNumber(String shipmentMobileNumber) {
        this.shipmentMobileNumber = shipmentMobileNumber;
    }

    public String getShipmentAddress() {
        return shipmentAddress;
    }

    public void setShipmentAddress(String shipmentAddress) {
        this.shipmentAddress = shipmentAddress;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }
}
