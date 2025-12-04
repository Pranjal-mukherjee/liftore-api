package com.liftore.apis.payment.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.liftore.apis.dto.product.RDProductBasicInfoDto;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;

import java.time.Instant;
import java.util.List;

public class RDOrderResponseDto {
    private Long id;
    private Instant orderPlaced;
    private String orderId;
    private Double totalAmount;
    private String shipmentId;
    private String shipTo;
    private RDProductStatus orderStatus;
    private RDPaymentStatus paymentStatus;
    @JsonProperty("isCancelAvailable")
    private boolean cancelAvailable;
    @JsonProperty("isPaymentOnline")
    private boolean isPaymentOnline;
    private List<RDProductBasicInfoDto> basicInformation;
    private List<RDOrderProductBasicInfoDto> orderProductBasicInfo;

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

    public List<RDProductBasicInfoDto> getBasicInformation() {
        return basicInformation;
    }

    public void setBasicInformation(List<RDProductBasicInfoDto> basicInformation) {
        this.basicInformation = basicInformation;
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

    public List<RDOrderProductBasicInfoDto> getOrderProductBasicInfo() {
        return orderProductBasicInfo;
    }

    public void setOrderProductBasicInfo(List<RDOrderProductBasicInfoDto> orderProductBasicInfo) {
        this.orderProductBasicInfo = orderProductBasicInfo;
    }

    public String getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(String shipmentId) {
        this.shipmentId = shipmentId;
    }

    public boolean isCancelAvailable() {
        return cancelAvailable;
    }

    public void setCancelAvailable(boolean cancelAvailable) {
        this.cancelAvailable = cancelAvailable;
    }

    public boolean isPaymentOnline() {
        return isPaymentOnline;
    }

    public void setPaymentOnline(boolean paymentOnline) {
        isPaymentOnline = paymentOnline;
    }
}
