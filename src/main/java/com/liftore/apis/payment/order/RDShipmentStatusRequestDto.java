package com.liftore.apis.payment.order;

import com.liftore.apis.enums.RDOrderReverseActionRequestType;
import com.liftore.apis.enums.RDOrderReverseActionStatus;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public class RDShipmentStatusRequestDto {
    private Instant estimatedDate;
    private Instant deliveryDate;
    private String trackingUrl;
    @NotNull(message = "Product Status can not be null")
    private RDProductStatus shipmentStatus;
    @NotNull(message = "Payment status can not be null")
    private RDPaymentStatus paymentStatus;
    private RDOrderReverseActionRequestType requestType;
    private RDOrderReverseActionStatus reverseActionStatus;
    private String returnReason;
    private String mainImage;
    private List<String> otherImages;
    private Long newVariantId;
    private Integer reverseQuantity;

    public String getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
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

    public String getTrackingUrl() {
        return trackingUrl;
    }

    public void setTrackingUrl(String trackingUrl) {
        this.trackingUrl = trackingUrl;
    }

    public RDProductStatus getShipmentStatus() {
        return shipmentStatus;
    }

    public void setShipmentStatus(RDProductStatus shipmentStatus) {
        this.shipmentStatus = shipmentStatus;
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

    public RDOrderReverseActionStatus getReverseActionStatus() {
        return reverseActionStatus;
    }

    public void setReverseActionStatus(RDOrderReverseActionStatus reverseActionStatus) {
        this.reverseActionStatus = reverseActionStatus;
    }

    public String getMainImage() {
        return mainImage;
    }

    public void setMainImage(String mainImage) {
        this.mainImage = mainImage;
    }

    public List<String> getOtherImages() {
        return otherImages;
    }

    public void setOtherImages(List<String> otherImages) {
        this.otherImages = otherImages;
    }

    public Long getNewVariantId() {
        return newVariantId;
    }

    public void setNewVariantId(Long newVariantId) {
        this.newVariantId = newVariantId;
    }

    public Integer getReverseQuantity() {
        return reverseQuantity;
    }

    public void setReverseQuantity(Integer reverseQuantity) {
        this.reverseQuantity = reverseQuantity;
    }
}
