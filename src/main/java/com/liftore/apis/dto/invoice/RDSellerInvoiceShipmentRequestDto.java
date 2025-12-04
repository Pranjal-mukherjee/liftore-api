package com.liftore.apis.dto.invoice;

import com.liftore.apis.common.CommonUtils;

import java.util.List;

public class RDSellerInvoiceShipmentRequestDto {
    private String sellerName;
    private String sellerAddress;
    private String sellerState;
    private String sellerCity;
    private String sellerCountry;
    private String sellerPostalCode;
    private String sellerMobile;
    private String gstIn;
    private String estimatedDate;
    private Double finalPrice;
    private String amountInWords;
    private List<RDSellerInvoiceShipmentItemRequestDto> items;

    public String getSellerName() {
        return sellerName;
    }

    public void setSellerName(String sellerName) {
        this.sellerName = sellerName;
    }

    public String getSellerAddress() {
        return sellerAddress;
    }

    public void setSellerAddress(String sellerAddress) {
        this.sellerAddress = sellerAddress;
    }

    public String getSellerState() {
        return sellerState;
    }

    public void setSellerState(String sellerState) {
        this.sellerState = sellerState;
    }

    public String getSellerCity() {
        return sellerCity;
    }

    public void setSellerCity(String sellerCity) {
        this.sellerCity = sellerCity;
    }

    public String getSellerCountry() {
        return sellerCountry;
    }

    public void setSellerCountry(String sellerCountry) {
        this.sellerCountry = sellerCountry;
    }

    public String getSellerPostalCode() {
        return sellerPostalCode;
    }

    public void setSellerPostalCode(String sellerPostalCode) {
        this.sellerPostalCode = sellerPostalCode;
    }

    public String getSellerMobile() {
        return sellerMobile;
    }

    public void setSellerMobile(String sellerMobile) {
        this.sellerMobile = sellerMobile;
    }

    public String getGstIn() {
        return gstIn;
    }

    public void setGstIn(String gstIn) {
        this.gstIn = gstIn;
    }

    public String getEstimatedDate() {
        return estimatedDate;
    }

    public void setEstimatedDate(String estimatedDate) {
        this.estimatedDate = estimatedDate;
    }

    public Double getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(Double finalPrice) {
        this.finalPrice = CommonUtils.roundDecimalsToTwoPlaces(finalPrice);
    }

    public String getAmountInWords() {
        return amountInWords;
    }

    public void setAmountInWords(String amountInWords) {
        this.amountInWords = amountInWords;
    }

    public List<RDSellerInvoiceShipmentItemRequestDto> getItems() {
        return items;
    }

    public void setItems(List<RDSellerInvoiceShipmentItemRequestDto> items) {
        this.items = items;
    }
}
