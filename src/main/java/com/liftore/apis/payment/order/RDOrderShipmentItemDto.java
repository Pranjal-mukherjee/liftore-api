package com.liftore.apis.payment.order;

import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.variant.RDProductVariantAttributeResponseDto;
import com.liftore.apis.enums.RDOrderReverseActionRequestType;
import com.liftore.apis.enums.RDOrderReverseActionStatus;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;


public class RDOrderShipmentItemDto {
    private Long id;
    private String partner;
    private String shipmentItemId;
    private Double totalPrice;
    private Long productId;
    private Long variantId;
    private Double price;
    private Double sellerPrice;
    private Double shippingCost;
    private Double gstPercentage;
    private int quantity;
    private RDFileDto image;
    private UUID productCode;
    private String title;
    private List<RDProductVariantAttributeResponseDto> productVariantAttributes;
    private RDProductStatus shipmentItemStatus;
    RDPaymentStatus paymentItemStatus;
    private boolean exchangeAvailable;
    private boolean returnAvailable;
    private String trackingId;
    private String trackingUrl;
    private Instant estimatedDate;
    private Instant deliveryDate;
    private Double sellerPricePercentage;
    private Double deliveryCost;
    private Double gstAmount;
    private RDFileDto returnMainImage;
    private List<RDFileDto> returnOtherImages;
    private String returnReason;
    private Integer reverseQuantity;
    private Long newVariantId;
    private RDOrderReverseActionRequestType requestType;
    private RDOrderReverseActionStatus reverseActionStatus;
    private Double unitPrice;
    private Double finalPrice;
    private Double netAmount;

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

    public String getShipmentItemId() {
        return shipmentItemId;
    }

    public void setShipmentItemId(String shipmentItemId) {
        this.shipmentItemId = shipmentItemId;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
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

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getSellerPrice() {
        return sellerPrice;
    }

    public void setSellerPrice(Double sellerPrice) {
        this.sellerPrice = sellerPrice;
    }

    public Double getShippingCost() {
        return shippingCost;
    }

    public void setShippingCost(Double shippingCost) {
        this.shippingCost = shippingCost;
    }

    public Double getGstPercentage() {
        return gstPercentage;
    }

    public void setGstPercentage(Double gstPercentage) {
        this.gstPercentage = gstPercentage;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public RDFileDto getImage() {
        return image;
    }

    public void setImage(RDFileDto image) {
        this.image = image;
    }

    public UUID getProductCode() {
        return productCode;
    }

    public void setProductCode(UUID productCode) {
        this.productCode = productCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<RDProductVariantAttributeResponseDto> getProductVariantAttributes() {
        return productVariantAttributes;
    }

    public void setProductVariantAttributes(List<RDProductVariantAttributeResponseDto> productVariantAttributes) {
        this.productVariantAttributes = productVariantAttributes;
    }

    public RDProductStatus getShipmentItemStatus() {
        return shipmentItemStatus;
    }

    public void setShipmentItemStatus(RDProductStatus shipmentItemStatus) {
        this.shipmentItemStatus = shipmentItemStatus;
    }

    public RDPaymentStatus getPaymentItemStatus() {
        return paymentItemStatus;
    }

    public void setPaymentItemStatus(RDPaymentStatus paymentItemStatus) {
        this.paymentItemStatus = paymentItemStatus;
    }

    public boolean isExchangeAvailable() {
        return exchangeAvailable;
    }

    public void setExchangeAvailable(boolean exchangeAvailable) {
        this.exchangeAvailable = exchangeAvailable;
    }

    public boolean isReturnAvailable() {
        return returnAvailable;
    }

    public void setReturnAvailable(boolean returnAvailable) {
        this.returnAvailable = returnAvailable;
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

    public Double getSellerPricePercentage() {
        return sellerPricePercentage;
    }

    public void setSellerPricePercentage(Double sellerPricePercentage) {
        this.sellerPricePercentage = sellerPricePercentage;
    }

    public Double getDeliveryCost() {
        return deliveryCost;
    }

    public void setDeliveryCost(Double deliveryCost) {
        this.deliveryCost = deliveryCost;
    }

    public Double getGstAmount() {
        return gstAmount;
    }

    public void setGstAmount(Double gstAmount) {
        this.gstAmount = gstAmount;
    }

    public RDFileDto getReturnMainImage() {
        return returnMainImage;
    }

    public void setReturnMainImage(RDFileDto returnMainImage) {
        this.returnMainImage = returnMainImage;
    }

    public List<RDFileDto> getReturnOtherImages() {
        return returnOtherImages;
    }

    public void setReturnOtherImages(List<RDFileDto> returnOtherImages) {
        this.returnOtherImages = returnOtherImages;
    }

    public String getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }

    public Integer getReverseQuantity() {
        return reverseQuantity;
    }

    public void setReverseQuantity(Integer reverseQuantity) {
        this.reverseQuantity = reverseQuantity;
    }

    public Long getNewVariantId() {
        return newVariantId;
    }

    public void setNewVariantId(Long newVariantId) {
        this.newVariantId = newVariantId;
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

    public Double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(Double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Double getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(Double finalPrice) {
        this.finalPrice = finalPrice;
    }

    public Double getNetAmount() {
        return netAmount;
    }

    public void setNetAmount(Double netAmount) {
        this.netAmount = netAmount;
    }
}
