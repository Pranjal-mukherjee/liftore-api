package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.payment.order.RDOrder;
import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "rdes_customer_invoice")
public class RDCustomerInvoice extends RDBaseEntity {
    @Column(columnDefinition = "TEXT")
    private String invoiceId;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private RDUser user;
    private String shipmentID;
    private String shipmentPDFUrl;
    private Double totalShipmentAmount;
    @ManyToOne
    @JoinColumn(name = "order_id")
    private RDOrder order;


    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public RDUser getUser() {
        return user;
    }

    public void setUser(RDUser user) {
        this.user = user;
    }

    public String getShipmentID() {
        return shipmentID;
    }

    public void setShipmentID(String shipmentID) {
        this.shipmentID = shipmentID;
    }

    public String getShipmentPDFUrl() {
        return shipmentPDFUrl;
    }

    public void setShipmentPDFUrl(String shipmentPDFUrl) {
        this.shipmentPDFUrl = shipmentPDFUrl;
    }

    public Double getTotalShipmentAmount() {
        return totalShipmentAmount;
    }

    public void setTotalShipmentAmount(Double totalShipmentAmount) {
        this.totalShipmentAmount = totalShipmentAmount;
    }

    public RDOrder getOrder() {
        return order;
    }

    public void setOrder(RDOrder order) {
        this.order = order;
    }
}
