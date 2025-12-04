package com.liftore.apis.dashboard.dashboarddata.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.enums.RDProductStatus;

import java.time.Instant;

public class RDSellerDataListDto {

    private String orderId;
    private String shipmentId;
    private String customerName;
    private String customerStateName;
    private int quantity;
    @JsonProperty(value = "orderDate")
    private Instant createdAt;
    private Double price;
    private Double totalAmount;
    private RDProductStatus status;
    private RDFileDto mainImage;
    private String title;
    private Double mrp;
    private String sku;

    public RDSellerDataListDto(String orderId, String shipmentId, String customerName,
                               String customerStateName, int quantity, Instant createdAt,
                               Double price, Double totalAmount, RDProductStatus status) {
        this.orderId = orderId;
        this.shipmentId = shipmentId;
        this.customerName = customerName;
        this.customerStateName = customerStateName;
        this.quantity = quantity;
        this.createdAt = createdAt;
        this.price = price;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public RDSellerDataListDto(String orderId, String shipmentId, String customerName,
                               String customerStateName, int quantity, Instant createdAt,
                               Double price, Double totalAmount, RDProductStatus status, RDProductVariant variant,String sku) {
        this.orderId = orderId;
        this.shipmentId = shipmentId;
        this.customerName = customerName;
        this.customerStateName = customerStateName;
        this.quantity = quantity;
        this.createdAt = createdAt;
        this.price = price;
        this.totalAmount = CommonUtils.roundDecimals(totalAmount);
        this.status = status;
        this.title = variant.getTitle();
        this.mrp = variant.getMrp();
        if (variant.getMainImage() != null && !variant.getMainImage().isEmpty()) {
            RDFile mainImage = variant.getMainImage().getFirst();
            this.mainImage = new RDFileDto(mainImage.getName(), mainImage.getExt(), mainImage.getUrl(), mainImage.getPrefix());
        }
        this.sku = sku;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(String shipmentId) {
        this.shipmentId = shipmentId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerStateName() {
        return customerStateName;
    }

    public void setCustomerStateName(String customerStateName) {
        this.customerStateName = customerStateName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public RDProductStatus getStatus() {
        return status;
    }

    public void setStatus(RDProductStatus status) {
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public RDFileDto getMainImage() {
        return mainImage;
    }

    public void setMainImage(RDFileDto mainImage) {
        this.mainImage = mainImage;
    }

    public Double getMrp() {
        return mrp;
    }

    public void setMrp(Double mrp) {
        this.mrp = mrp;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }
}
