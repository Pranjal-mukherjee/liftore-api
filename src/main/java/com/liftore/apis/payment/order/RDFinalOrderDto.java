package com.liftore.apis.payment.order;

import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;

import java.time.Instant;
import java.util.List;

public class RDFinalOrderDto {
    private Long id;
    private String partner;
    private Instant orderPlaced;
    private String orderId;
    private Double totalOrderAmount;
    private Double collectedAmount;
    private String shipTo;
    private RDProductStatus orderStatus;
    private RDPaymentStatus paymentStatus;
    private String shipmentMobileNumber;
    private String shipmentAddress;
    private Double totalProductsAmount;
    private Double totalShippingCost;
    private List<RDOrderShipmentResponseDto> shipments;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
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

    public Double getTotalOrderAmount() {
        return totalOrderAmount;
    }

    public void setTotalOrderAmount(Double totalOrderAmount) {
        this.totalOrderAmount = totalOrderAmount;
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

    public List<RDOrderShipmentResponseDto> getShipments() {
        return shipments;
    }

    public void setOrderShipmentResponseDtoList(List<RDOrderShipmentResponseDto> orderShipmentResponseDtoList) {
        this.shipments = orderShipmentResponseDtoList;
    }

    public Double getCollectedAmount() {
        return collectedAmount;
    }

    public void setCollectedAmount(Double collectedAmount) {
        this.collectedAmount = collectedAmount;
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

    public Double getTotalProductsAmount() {
        return totalProductsAmount;
    }

    public void setTotalProductsAmount(Double totalProductsAmount) {
        this.totalProductsAmount = totalProductsAmount;
    }

    public Double getTotalShippingCost() {
        return totalShippingCost;
    }

    public void setTotalShippingCost(Double totalShippingCost) {
        this.totalShippingCost = totalShippingCost;
    }

    public void setShipments(List<RDOrderShipmentResponseDto> shipments) {
        this.shipments = shipments;
    }
}
