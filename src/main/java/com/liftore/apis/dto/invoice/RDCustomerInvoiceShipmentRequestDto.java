package com.liftore.apis.dto.invoice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class RDCustomerInvoiceShipmentRequestDto {
    private String invoiceId;
    private String issuedOn;
    private String sellerName;
    private String sellerAddress;
    private String sellerState;
    private String sellerCity;
    private String sellerCountry;
    private String sellerPostalCode;
    private String sellerMobile;
    private String billerName;
    private String billerMobile;
    private String billerCountry;
    private String billerState;
    private String billerCity;
    private String billerAddress;
    private String billerPincode;
    private String shipmentName;
    private String shipmentMobile;
    private String shipmentCountry;
    private String shipmentState;
    private String shipmentCity;
    private String shipmentAddress;
    private String shipmentPincode;
    private String taxType;
    private List<RDCustomerInvoiceShipmentItemRequestDto> items;
    private Double totalShipmentPrice;
    private Double deliveryCharge;
    private Double invoiceTotal;
    private String amountInWords;
    private String panNo;
    private String gstIn;
    private String fssai;
    private Double codCharge;

    public String getAmountInWords() {
        return amountInWords;
    }

    public void setAmountInWords(String amountInWords) {
        this.amountInWords = amountInWords;
    }

    public String getTaxType() {
        return taxType;
    }

    public void setTaxType(String taxType) {
        this.taxType = taxType;
    }

    public String getShipmentName() {
        return shipmentName;
    }

    public void setShipmentName(String shipmentName) {
        this.shipmentName = shipmentName;
    }

    public String getShipmentMobile() {
        return shipmentMobile;
    }

    public void setShipmentMobile(String shipmentMobile) {
        this.shipmentMobile = shipmentMobile;
    }

    public String getShipmentCountry() {
        return shipmentCountry;
    }

    public void setShipmentCountry(String shipmentCountry) {
        this.shipmentCountry = shipmentCountry;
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

    public String getShipmentAddress() {
        return shipmentAddress;
    }

    public void setShipmentAddress(String shipmentAddress) {
        this.shipmentAddress = shipmentAddress;
    }

    public String getShipmentPincode() {
        return shipmentPincode;
    }

    public void setShipmentPincode(String shipmentPincode) {
        this.shipmentPincode = shipmentPincode;
    }

    public String getPanNo() {
        return panNo;
    }

    public void setPanNo(String panNo) {
        this.panNo = panNo;
    }

    public String getGstIn() {
        return gstIn;
    }

    public void setGstIn(String gstIn) {
        this.gstIn = gstIn;
    }

    public String getFssai() {
        return fssai;
    }

    public void setFssai(String fssai) {
        this.fssai = fssai;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getIssuedOn() {
        return issuedOn;
    }

    public void setIssuedOn(String issuedOn) {
        this.issuedOn = issuedOn;
    }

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

    public String getBillerName() {
        return billerName;
    }

    public void setBillerName(String billerName) {
        this.billerName = billerName;
    }

    public String getBillerMobile() {
        return billerMobile;
    }

    public void setBillerMobile(String billerMobile) {
        this.billerMobile = billerMobile;
    }

    public String getBillerAddress() {
        return billerAddress;
    }

    public void setBillerAddress(String billerAddress) {
        this.billerAddress = billerAddress;
    }

    public String getBillerPincode() {
        return billerPincode;
    }

    public void setBillerPincode(String billerPincode) {
        this.billerPincode = billerPincode;
    }

    public List<RDCustomerInvoiceShipmentItemRequestDto> getItems() {
        return items;
    }

    public void setItems(List<RDCustomerInvoiceShipmentItemRequestDto> items) {
        this.items = items;
    }

    public Double getTotalShipmentPrice() {
        return totalShipmentPrice;
    }

    public void setTotalShipmentPrice(Double totalShipmentPrice) {
        this.totalShipmentPrice = totalShipmentPrice;
    }

    public Double getDeliveryCharge() {
        return deliveryCharge;
    }

    public void setDeliveryCharge(Double deliveryCharge) {
        this.deliveryCharge = deliveryCharge;
    }

    public String getSellerCity() {
        return sellerCity;
    }

    public void setSellerCity(String sellerCity) {
        this.sellerCity = sellerCity;
    }

    public String getBillerCountry() {
        return billerCountry;
    }

    public void setBillerCountry(String billerCountry) {
        this.billerCountry = billerCountry;
    }

    public String getBillerState() {
        return billerState;
    }

    public void setBillerState(String billerState) {
        this.billerState = billerState;
    }

    public String getBillerCity() {
        return billerCity;
    }

    public void setBillerCity(String billerCity) {
        this.billerCity = billerCity;
    }

    public Double getInvoiceTotal() {
        return invoiceTotal;
    }

    public void setInvoiceTotal(Double invoiceTotal) {
        this.invoiceTotal = invoiceTotal;
    }

    public Double getCodCharge() {
        return codCharge;
    }

    public void setCodCharge(Double codCharge) {
        this.codCharge = codCharge;
    }
}
