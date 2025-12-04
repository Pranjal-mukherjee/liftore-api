package com.liftore.apis.payment.order;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDSeller;
import com.liftore.apis.enums.RDDeliveryServices;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "rdes_order_shipment")
public class RDOrderShipment extends RDBaseEntity {
    private String partner;
    private String shipmentId;
    private Double totalAmount;
    private Double totalShippingCost;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private RDOrder order;
    @ManyToOne
    @JoinColumn(name = "seller_id")
    private RDSeller seller;

    @Column(nullable = true)
    private Instant estimatedDate;
    @Column(nullable = true)
    private Instant deliveryDate;

    @Column(columnDefinition = "TINYINT(1) NOT NULL DEFAULT FALSE")
    private boolean isExchangeAvailable = false;
    @Column(columnDefinition = "TINYINT(1) NOT NULL DEFAULT FALSE")
    private boolean isCancellationAvailable = false;
    private int quantity = 1;

    private String trackingId;
    private String trackingUrl;

    @OneToMany(mappedBy = "orderShipment", cascade = CascadeType.ALL)
    private List<RDOrderShipmentItem> orderShipmentItems;

    @Enumerated(EnumType.STRING)
    private RDProductStatus shipmentStatus;

    @Enumerated(EnumType.STRING)
    RDPaymentStatus paymentStatus;

    private String deliveryServiceShipmentId;
    private String deliveryServiceOrderId;
    private String deliveryServiceStatus;
    private String returnDeliveryServiceShipmentId;
    private String returnDeliveryServiceOrderId;
    private String returnDeliveryServiceStatus;

    private Double returnShippingCost  = 0.0;
    @Enumerated(EnumType.STRING)
    RDDeliveryServices deliveryService;
    private String wbn;
    private double codChargePerShipment = 0.0;

    public RDDeliveryServices getDeliveryServices() {
        return deliveryService;
    }

    public void setDeliveryServices(RDDeliveryServices deliveryService) {
        this.deliveryService = deliveryService;
    }

    public Double getReturnShippingCost() {
        return returnShippingCost;
    }

    public void setReturnShippingCost(Double returnShippingCost) {
        this.returnShippingCost = returnShippingCost;
    }

    public RDOrderShipment() {
    }

    public RDOrderShipment(String partner, String shipmentId, Double totalAmount, RDProductStatus shipmentStatus,
                           RDOrder order, RDSeller seller, Instant estimatedDate, Instant deliveryDate,
                           boolean isExchangeAvailable, boolean isCancellationAvailable, int quantity,
                           String trackingId, String trackingUrl, List<RDOrderShipmentItem> orderShipmentItems, RDPaymentStatus paymentStatus) {
        this.partner = partner;
        this.shipmentId = shipmentId;
        this.totalAmount = totalAmount;
        this.shipmentStatus = shipmentStatus;
        this.order = order;
        this.seller = seller;
        this.estimatedDate = estimatedDate;
        this.deliveryDate = deliveryDate;
        this.isExchangeAvailable = isExchangeAvailable;
        this.isCancellationAvailable = isCancellationAvailable;
        this.quantity = quantity;
        this.trackingId = trackingId;
        this.trackingUrl = trackingUrl;
        this.orderShipmentItems = orderShipmentItems;
        this.paymentStatus = paymentStatus;
    }

    public RDOrderShipment(String partner, String shipmentId, Double totalAmount, Double totalShippingCost,
                           RDOrder order, RDSeller seller, Instant estimatedDate, Instant deliveryDate,
                           boolean isExchangeAvailable, boolean isCancellationAvailable, int quantity,
                           String trackingId, String trackingUrl, List<RDOrderShipmentItem> orderShipmentItems,
                           RDProductStatus shipmentStatus, RDPaymentStatus paymentStatus) {
        this.partner = partner;
        this.shipmentId = shipmentId;
        this.totalAmount = totalAmount;
        this.totalShippingCost = totalShippingCost;
        this.order = order;
        this.seller = seller;
        this.estimatedDate = estimatedDate;
        this.deliveryDate = deliveryDate;
        this.isExchangeAvailable = isExchangeAvailable;
        this.isCancellationAvailable = isCancellationAvailable;
        this.quantity = quantity;
        this.trackingId = trackingId;
        this.trackingUrl = trackingUrl;
        this.orderShipmentItems = orderShipmentItems;
        this.shipmentStatus = shipmentStatus;
        this.paymentStatus = paymentStatus;
    }

    public String getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(String shipmentId) {
        this.shipmentId = shipmentId;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = CommonUtils.roundDecimals(totalAmount);
    }

    public RDProductStatus getShipmentStatus() {
        return shipmentStatus;
    }

    public void setShipmentStatus(RDProductStatus shipmentStatus) {
        this.shipmentStatus = shipmentStatus;
    }

    public RDOrder getOrder() {
        return order;
    }

    public void setOrder(RDOrder order) {
        this.order = order;
    }

    public RDSeller getSeller() {
        return seller;
    }

    public void setSeller(RDSeller seller) {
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

    public List<RDOrderShipmentItem> getOrderShipmentItems() {
        return orderShipmentItems;
    }

    public void setOrderShipmentItems(List<RDOrderShipmentItem> orderShipmentItems) {
        this.orderShipmentItems = orderShipmentItems;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public RDPaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(RDPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public Double getTotalShippingCost() {
        return totalShippingCost;
    }

    public void setTotalShippingCost(Double totalShippingCost) {
        this.totalShippingCost = totalShippingCost;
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

    public String getReturnDeliveryServiceShipmentId() {
        return returnDeliveryServiceShipmentId;
    }

    public void setReturnDeliveryServiceShipmentId(String returnDeliveryServiceShipmentId) {
        this.returnDeliveryServiceShipmentId = returnDeliveryServiceShipmentId;
    }

    public String getReturnDeliveryServiceOrderId() {
        return returnDeliveryServiceOrderId;
    }

    public void setReturnDeliveryServiceOrderId(String returnDeliveryServiceOrderId) {
        this.returnDeliveryServiceOrderId = returnDeliveryServiceOrderId;
    }

    public String getReturnDeliveryServiceStatus() {
        return returnDeliveryServiceStatus;
    }

    public void setReturnDeliveryServiceStatus(String returnDeliveryServiceStatus) {
        this.returnDeliveryServiceStatus = returnDeliveryServiceStatus;
    }

    public String getWbn() {
        return wbn;
    }

    public void setWbn(String wbn) {
        this.wbn = wbn;
    }

    public double getCodChargePerShipment() {
        return codChargePerShipment;
    }

    public void setCodChargePerShipment(double codChargePerShipment) {
        this.codChargePerShipment = codChargePerShipment;
    }
}
