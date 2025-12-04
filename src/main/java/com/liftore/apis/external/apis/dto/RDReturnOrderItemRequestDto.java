package com.liftore.apis.external.apis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RDReturnOrderItemRequestDto {
    @JsonProperty("name")
    private String name;

    @JsonProperty("qc_enable")
    private boolean qcEnable;

    @JsonProperty("qc_product_name")
    private String qcProductName;

    @JsonProperty("sku")
    private String sku;

    @JsonProperty("units")
    private Integer units;

    @JsonProperty("selling_price")
    private Double sellingPrice;

    @JsonProperty("qc_product_image")
    private String qcProductImage;

    @JsonProperty("return_reason")
    private String returnReason;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isQcEnable() {
        return qcEnable;
    }

    public void setQcEnable(boolean qcEnable) {
        this.qcEnable = qcEnable;
    }

    public String getQcProductName() {
        return qcProductName;
    }

    public void setQcProductName(String qcProductName) {
        this.qcProductName = qcProductName;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Integer getUnits() {
        return units;
    }

    public void setUnits(Integer units) {
        this.units = units;
    }

    public Double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(Double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }
    public String getQcProductImage() {
        return qcProductImage;
    }

    public void setQcProductImage(String qcProductImage) {
        this.qcProductImage = qcProductImage;
    }

    public String getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }
}
