package com.liftore.apis.payment.order;

import com.liftore.apis.dto.seller.RDSellerResponseDto;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;

import java.time.Instant;
import java.util.List;

public class RDOrderShipmentResponseDto {
    private String shipmentId;
    private String orderID;
    private Instant orderPlaced;
    private Double totalShipmentAmount;
    private RDProductStatus shipmentStatus;
    private RDSellerResponseDto seller;
    private Instant estimatedDate;
    private Instant deliveryDate;
    private boolean isExchangeAvailable = false;
    private boolean isCancellationAvailable = false;
    private int quantity = 1;
    private String trackingId;
    private String trackingUrl;
    RDPaymentStatus paymentStatus;
    private List<RDOrderShipmentItemDto> orderShipmentItems;
    private String deliveryServiceShipmentId;
    private String deliveryServiceOrderId;
    private String deliveryServiceStatus;
    private String returnDeliveryServiceStatus;
    public String getOrderID() {
        return orderID;
    }

    public void setOrderID(String orderID) {
        this.orderID = orderID;
    }

    public String getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(String shipmentId) {
        this.shipmentId = shipmentId;
    }

    public Double getTotalShipmentAmount() {
        return totalShipmentAmount;
    }

    public void setTotalShipmentAmount(Double totalAmount) {
        this.totalShipmentAmount = totalAmount;
    }

    public RDProductStatus getShipmentStatus() {
        return shipmentStatus;
    }

    public void setShipmentStatus(RDProductStatus shipmentStatus) {
        this.shipmentStatus = shipmentStatus;
    }

    public RDSellerResponseDto getSeller() {
        return seller;
    }

    public void setSeller(RDSellerResponseDto seller) {
        this.seller = seller;
    }

    public Instant getEstimatedDate() {
        return estimatedDate;
    }

    public void setEstimatedDate(Instant estimatedDate) {
        this.estimatedDate = estimatedDate;
    }

    public Instant getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(Instant deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public boolean isExchangeAvailable() {
        return isExchangeAvailable;
    }

    public void setExchangeAvailable(boolean exchangeAvailable) {
        isExchangeAvailable = exchangeAvailable;
    }

    public boolean isCancellationAvailable() {
        return isCancellationAvailable;
    }

    public void setCancellationAvailable(boolean cancellationAvailable) {
        isCancellationAvailable = cancellationAvailable;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getTrackingId() {
        return trackingId;
    }

    public void setTrackingId(String trackingId) {
        this.trackingId = trackingId;
    }

    public String getTrackingUrl() {
        return trackingUrl;
    }

    public void setTrackingUrl(String trackingUrl) {
        this.trackingUrl = trackingUrl;
    }

    public RDPaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(RDPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public List<RDOrderShipmentItemDto> getOrderShipmentItems() {
        return orderShipmentItems;
    }

    public void setOrderShipmentItems(List<RDOrderShipmentItemDto> orderShipmentItems) {
        this.orderShipmentItems = orderShipmentItems;
    }

    public Instant getOrderPlaced() {
        return orderPlaced;
    }

    public void setOrderPlaced(Instant orderPlaced) {
        this.orderPlaced = orderPlaced;
    }

    public String getDeliveryServiceShipmentId() {
        return deliveryServiceShipmentId;
    }

    public void setDeliveryServiceShipmentId(String deliveryServiceShipmentId) {
        this.deliveryServiceShipmentId = deliveryServiceShipmentId;
    }

    public String getDeliveryServiceOrderId() {
        return deliveryServiceOrderId;
    }

    public void setDeliveryServiceOrderId(String deliveryServiceOrderId) {
        this.deliveryServiceOrderId = deliveryServiceOrderId;
    }

    public String getDeliveryServiceStatus() {
        return deliveryServiceStatus;
    }

    public void setDeliveryServiceStatus(String deliveryServiceStatus) {
        this.deliveryServiceStatus = deliveryServiceStatus;
    }

    public String getReturnDeliveryServiceStatus() {
        return returnDeliveryServiceStatus;
    }

    public void setReturnDeliveryServiceStatus(String returnDeliveryServiceStatus) {
        this.returnDeliveryServiceStatus = returnDeliveryServiceStatus;
    }
}
