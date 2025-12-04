package com.liftore.apis.external.apis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class RDCreateOrderItemRequestDto {
    @NotBlank
    @JsonProperty("name")
    private String name;

    @NotBlank
    @JsonProperty("sku")
    private String sku;

    @NotNull
    @JsonProperty("units")
    private Integer units;

    @NotNull
    @JsonProperty("selling_price")
    private Integer sellingPrice;

    @NotNull
    @JsonProperty("tax")
    private Integer tax;

    public @NotNull Integer getTax() {
        return tax;
    }

    public void setTax(@NotNull Integer tax) {
        this.tax = tax;
    }

    public @NotBlank String getName() {
        return name;
    }

    public void setName(@NotBlank String name) {
        this.name = name;
    }

    public @NotBlank String getSku() {
        return sku;
    }

    public void setSku(@NotBlank String sku) {
        this.sku = sku;
    }

    public @NotNull Integer getUnits() {
        return units;
    }

    public void setUnits(@NotNull Integer units) {
        this.units = units;
    }

    public @NotNull Integer getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(@NotNull Integer sellingPrice) {
        this.sellingPrice = sellingPrice;
    }
}
