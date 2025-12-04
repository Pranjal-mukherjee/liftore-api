package com.liftore.apis.payment.order;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.enums.RDSellerPaymentStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "rdes_order_shipment_item")
public class RDOrderShipmentItem extends RDBaseEntity {
    private String partner;
    //totalPrice should be inclusive of GST
    private Double totalPrice;
    private Long productId;
    private Long variantId;
    private Double price;
    private Double sellerPrice;
    private Double gstAmount;
    private Double gstPercentage;
    private Integer quantity;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean exchangeAvailable = false;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean returnAvailable = false;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean returnProcessed = false;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean exchangeOption = false;
    private String trackingId;
    private String trackingUrl;
    @Column(nullable = true)
    private Instant estimatedDate;
    @Column(nullable = true)
    private Instant deliveryDate;
    @ManyToOne
    @JoinColumn(name = "order_shipment_id")
    private RDOrderShipment orderShipment;

    @OneToOne(mappedBy = "orderShipmentItem")
    private RDOrderReverseAction orderReverseAction;

    @Enumerated(EnumType.STRING)
    private RDProductStatus shipmentItemStatus;

    @Enumerated(EnumType.STRING)
    RDPaymentStatus paymentItemStatus;
    private String returnStatus;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(255) DEFAULT 'UNPAID'")
    private RDSellerPaymentStatus amountPaidToSeller = RDSellerPaymentStatus.UNPAID;

    @Column(columnDefinition = "TINYINT(1) NOT NULL DEFAULT FALSE")
    private boolean itemCompleted = false;
    private Double bearableAmount;
    private Double unitPrice;
    private Double netAmount;
    private Double shippingCost;
    private Double finalPrice;
    private Double razorpayCost = 0.0;
    private Double shopperceDocumented;
    private Double shopperceActualAmount;
    private Double shopperceLogistics;
    private Double shopProfit;

    private Double shopperceProfit;
    @Column(nullable = true)
    private Instant returnExpiringDate;
    private double codChargePerItem = 0.0;

    public RDOrderShipmentItem() {
    }

    public RDOrderShipmentItem(String partner, Double totalPrice,
                               Long productId, Long variantId, Double price, Double sellerPrice, Double gstPercentage, int quantity, RDOrderShipment orderShipment,
                               boolean exchangeAvailable, boolean returnAvailable, RDProductStatus shipmentItemStatus,
                               RDPaymentStatus paymentItemStatus, Double bearableAmount, Double razorpayCost, Double shopProfit, Double shopperceProfit) {

        this.partner = partner;
        this.totalPrice = totalPrice;
        this.productId = productId;
        this.variantId = variantId;
        this.price = price;
        this.sellerPrice = sellerPrice;
        this.gstPercentage = gstPercentage;
        this.quantity = quantity;
        this.orderShipment = orderShipment;
        this.returnAvailable = returnAvailable;
        this.exchangeAvailable = exchangeAvailable;
        this.shipmentItemStatus = shipmentItemStatus;
        this.paymentItemStatus = paymentItemStatus;
        this.bearableAmount = CommonUtils.roundDecimals(bearableAmount);
        this.razorpayCost = CommonUtils.roundDecimals(razorpayCost);
        this.shopProfit = shopProfit;
        this.shopperceProfit = shopperceProfit;
    }

    public Double getBearableAmount() {
        return bearableAmount;
    }

    public void setBearableAmount(Double bearableAmount) {
        this.bearableAmount = CommonUtils.roundDecimals(bearableAmount);
    }

    public Double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(Double unitPrice) {
        this.unitPrice = CommonUtils.roundDecimals(unitPrice);
    }

    public Double getNetAmount() {
        return netAmount;
    }

    public void setNetAmount(Double netAmount) {
        this.netAmount = CommonUtils.roundDecimals(netAmount);
    }

    public boolean isReturnProcessed() {
        return returnProcessed;
    }

    public void setReturnProcessed(boolean returnProcessed) {
        this.returnProcessed = returnProcessed;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = CommonUtils.roundDecimals(totalPrice);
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
        this.price = CommonUtils.roundDecimals(price);
    }

    public Double getSellerPrice() {
        return sellerPrice;
    }

    public void setSellerPrice(Double sellerPrice) {
        this.sellerPrice = CommonUtils.roundDecimals(sellerPrice);
    }

    public Double getGstPercentage() {
        return gstPercentage;
    }

    public void setGstPercentage(Double gstPercentage) {
        this.gstPercentage = CommonUtils.roundDecimals(gstPercentage);
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public RDOrderShipment getOrderShipment() {
        return orderShipment;
    }

    public void setOrderShipment(RDOrderShipment orderShipment) {
        this.orderShipment = orderShipment;
    }

    public RDOrderReverseAction getOrderReverseAction() {
        return orderReverseAction;
    }

    public void setOrderReverseAction(RDOrderReverseAction orderReverseAction) {
        this.orderReverseAction = orderReverseAction;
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

    public Double getGstAmount() {
        return gstAmount;
    }

    public void setGstAmount(Double gstAmount) {
        this.gstAmount = CommonUtils.roundDecimals(gstAmount);
    }

    public String getReturnStatus() {
        return returnStatus;
    }

    public void setReturnStatus(String returnStatus) {
        this.returnStatus = returnStatus;
    }

    public boolean isExchangeOption() {
        return exchangeOption;
    }

    public void setExchangeOption(boolean exchangeOption) {
        this.exchangeOption = exchangeOption;
    }

    public RDSellerPaymentStatus isAmountPaidToSeller() {
        return amountPaidToSeller;
    }

    public void setAmountPaidToSeller(RDSellerPaymentStatus amountPaidToSeller) {
        this.amountPaidToSeller = amountPaidToSeller;
    }

    public boolean isItemCompleted() {
        return itemCompleted;
    }

    public void setItemCompleted(boolean itemCompleted) {
        this.itemCompleted = itemCompleted;
    }

    public Double getShippingCost() {
        return shippingCost;
    }

    public void setShippingCost(Double shippingCost) {
        this.shippingCost = CommonUtils.roundDecimals(shippingCost);
    }

    public Double getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(Double finalPrice) {
        this.finalPrice = CommonUtils.roundDecimals(finalPrice);
    }

    public Double getShopperceDocumented() {
        return shopperceDocumented;
    }

    public void setShopperceDocumented(Double shopperceAmountLeft) {
        this.shopperceDocumented = CommonUtils.roundDecimals(shopperceAmountLeft);
    }

    public Double getShopperceActualAmount() {
        return shopperceActualAmount;
    }

    public void setShopperceActualAmount(Double shopperceActualAmount) {
        this.shopperceActualAmount = CommonUtils.roundDecimals(shopperceActualAmount);
    }

    public Double getShopperceLogistics() {
        return shopperceLogistics;
    }

    public void setShopperceLogistics(Double shopperceLogistics) {
        this.shopperceLogistics = CommonUtils.roundDecimals(shopperceLogistics);
    }

    public Double getShopProfit() {
        return shopProfit;
    }

    public void setShopProfit(Double shopProfit) {
        this.shopProfit = CommonUtils.roundDecimals(shopProfit);
    }

    public Double getShopperceProfit() {
        return shopperceProfit;
    }

    public void setShopperceProfit(Double shopperceProfit) {
        this.shopperceProfit = CommonUtils.roundDecimals(shopperceProfit);
    }

    public Double getRazorpayCost() {
        return razorpayCost;
    }

    public void setRazorpayCost(Double razorpayCost) {
        this.razorpayCost = CommonUtils.roundDecimalsToTwoPlaces(razorpayCost);
    }

    public Instant getReturnExpiringDate() {
        return returnExpiringDate;
    }

    public void setReturnExpiringDate(Instant returnExpiringDate) {
        this.returnExpiringDate = returnExpiringDate;
    }

    public double getCodChargePerItem() {
        return codChargePerItem;
    }

    public void setCodChargePerItem(double codChargePerItem) {
        this.codChargePerItem = codChargePerItem;
    }
}