package com.liftore.apis.payment.order;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.enums.RDPaymentMode;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "rdes_order")
public class RDOrder extends RDBaseEntity {
    private String partner;
    private String orderId;
    private Double totalAmount;
    private Double totalProductsAmount;
    private Double totalShippingCost;
    @Column(columnDefinition = "DOUBLE DEFAULT 0.0")
    private Double collectedAmount;
    @Enumerated(EnumType.STRING)
    private RDProductStatus orderStatus;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private RDUser user;
    private String shipTo;
    private String shipmentMobileNumber;
    private String shipmentEmail;
    private String shipmentState;
    private String shipmentCity;
    private String shipmentPincode;
    private String shipmentAddress;
    @Column(columnDefinition = "TEXT")
    private String completeShipmentAddress;
    @Column(columnDefinition = "TEXT")
    private String completeBillingAddress;
    private String billingMobileNumber;
    private String billingEmail;
    private String billTo;
    private String billingState;
    private String billingCity;
    private String billingPincode;
    private String billingAddress;
    private Long billingAddressId;
    @Column(columnDefinition = "TINYINT(1) DEFAULT TRUE")
    private Boolean shippingIsBilling;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<RDOrderShipment> orderShipments;
    @Column(columnDefinition = "TINYINT(0) NOT NULL DEFAULT FALSE")
    private boolean isOnlinePayment;
    @Enumerated(EnumType.STRING)
    private RDPaymentMode paymentMode;
    @Enumerated(EnumType.STRING)
    RDPaymentStatus paymentStatus;
    private String requestDomain;
    private String paymentId;
    @Column(nullable = true)
    private Instant lastCancellationTime;
    private Long shipmentAddressId;
    @ElementCollection
    private List<Long> cartIds;
    private String invoiceURL;
    private double overallCodCharge = 0.0;

    public Boolean getShippingIsBilling() {
        return shippingIsBilling;
    }

    public void setShippingIsBilling(Boolean shippingIsBilling) {
        this.shippingIsBilling = shippingIsBilling;
    }

    public String getShipmentEmail() {

        return shipmentEmail;
    }

    public void setShipmentEmail(String shipmentEmail) {
        this.shipmentEmail = shipmentEmail;
    }

    public String getBillingEmail() {
        return billingEmail;
    }

    public void setBillingEmail(String billingEmail) {
        this.billingEmail = billingEmail;
    }

    public String getBillTo() {
        return billTo;
    }

    public void setBillTo(String billTo) {
        this.billTo = billTo;
    }

    public Long getBillingAddressId() {
        return billingAddressId;
    }

    public void setBillingAddressId(Long billingAddressId) {
        this.billingAddressId = billingAddressId;
    }

    public String getCompleteBillingAddress() {
        return completeBillingAddress;
    }

    public void setCompleteBillingAddress(String completeBillingAddress) {
        this.completeBillingAddress = completeBillingAddress.trim();
    }

    public String getBillingMobileNumber() {
        return billingMobileNumber;
    }

    public void setBillingMobileNumber(String billingMobileNumber) {
        this.billingMobileNumber = billingMobileNumber;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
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
        if (totalAmount != null) {
            this.totalAmount = BigDecimal.valueOf(totalAmount)
                    .setScale(0, RoundingMode.HALF_UP) // Round to the nearest integer
                    .doubleValue();
        } else {
            this.totalAmount = null;
        }
    }

    public Double getCollectedAmount() {
        return collectedAmount;
    }

    public void setCollectedAmount(Double collectedAmount) {
        this.collectedAmount = collectedAmount;
    }

    public RDProductStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(RDProductStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public RDUser getUser() {
        return user;
    }

    public void setUser(RDUser user) {
        this.user = user;
    }

    public String getShipTo() {
        return shipTo;
    }

    public void setShipTo(String shipTo) {
        this.shipTo = shipTo;
    }

    public String getShipmentMobileNumber() {
        return shipmentMobileNumber;
    }

    public void setShipmentMobileNumber(String shipmentMobileNumber) {
        this.shipmentMobileNumber = shipmentMobileNumber;
    }

    public String getCompleteShipmentAddress() {
        return completeShipmentAddress;
    }

    public void setCompleteShipmentAddress(String completeShipmentAddress) {
        this.completeShipmentAddress = completeShipmentAddress.trim();
    }

    public List<RDOrderShipment> getOrderShipments() {
        return orderShipments;
    }

    public void setOrderShipments(List<RDOrderShipment> orderShipments) {
        this.orderShipments = orderShipments;
    }

    public boolean isOnlinePayment() {
        return isOnlinePayment;
    }

    public void setOnlinePayment(boolean onlinePayment) {
        isOnlinePayment = onlinePayment;
    }

    public RDPaymentMode getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(RDPaymentMode paymentMode) {
        this.paymentMode = paymentMode;
    }

    public RDPaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(RDPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getRequestDomain() {
        return requestDomain;
    }

    public void setRequestDomain(String requestDomain) {
        this.requestDomain = requestDomain;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public List<Long> getCartIds() {
        return cartIds;
    }

    public void setCartIds(List<Long> cartIds) {
        this.cartIds = cartIds;
    }

    public Double getTotalProductsAmount() {
        return totalProductsAmount;
    }

    public void setTotalProductsAmount(Double totalProductsAmount) {
        this.totalProductsAmount = CommonUtils.roundDecimalsToTwoPlaces(totalProductsAmount);
    }

    public Double getTotalShippingCost() {
        return totalShippingCost;
    }

    public void setTotalShippingCost(Double totalShippingCost) {
        this.totalShippingCost = CommonUtils.roundDecimalsToTwoPlaces(totalShippingCost);
    }

    public Instant getLastCancellationTime() {
        return lastCancellationTime;
    }

    public void setLastCancellationTime(Instant lastCancellationTime) {
        this.lastCancellationTime = lastCancellationTime;
    }

    public Long getShipmentAddressId() {
        return shipmentAddressId;
    }

    public void setShipmentAddressId(Long shipmentAddressId) {
        this.shipmentAddressId = shipmentAddressId;
    }

    public String getInvoiceURL() {
        return invoiceURL;
    }

    public void setInvoiceURL(String invoiceURL) {
        this.invoiceURL = invoiceURL;
    }

    public String getShipmentState() {
        return shipmentState;
    }

    public void setShipmentState(String shipmentState) {
        this.shipmentState = shipmentState;
    }

    public String getShipmentCity() {
        return shipmentCity;
    }

    public void setShipmentCity(String shipmentCity) {
        this.shipmentCity = shipmentCity;
    }

    public String getShipmentPincode() {
        return shipmentPincode;
    }

    public void setShipmentPincode(String shipmentPincode) {
        this.shipmentPincode = shipmentPincode;
    }

    public String getShipmentAddress() {
        return shipmentAddress;
    }

    public void setShipmentAddress(String shipmentAddress) {
        this.shipmentAddress = shipmentAddress.trim();
    }

    public String getBillingState() {
        return billingState;
    }

    public void setBillingState(String billingState) {
        this.billingState = billingState;
    }

    public String getBillingCity() {
        return billingCity;
    }

    public void setBillingCity(String billingCity) {
        this.billingCity = billingCity;
    }

    public String getBillingPincode() {
        return billingPincode;
    }

    public void setBillingPincode(String billingPincode) {
        this.billingPincode = billingPincode;
    }

    public String getBillingAddress() {
        return billingAddress;
    }

    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress.trim();
    }

    public double getOverallCodCharge() {
        return overallCodCharge;
    }

    public void setOverallCodCharge(double codCharge) {
        this.overallCodCharge = codCharge;
    }
}