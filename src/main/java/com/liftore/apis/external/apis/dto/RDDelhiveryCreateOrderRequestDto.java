package com.liftore.apis.external.apis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RDDelhiveryCreateOrderRequestDto {
    @JsonProperty("name")
    private String name;

    @JsonProperty("add")
    private String address;

    @JsonProperty("pin")
    private String pin;

    @JsonProperty("city")
    private String city;

    @JsonProperty("state")
    private String state;

    @JsonProperty("country")
    private String country;

    @JsonProperty("phone")
    private String phone;

    @JsonProperty("order")
    private String orderId;

    @JsonProperty("payment_mode")
    private String paymentMode;

    @JsonProperty("return_pin")
    private String returnPin;

    @JsonProperty("return_city")
    private String returnCity;

    @JsonProperty("return_phone")
    private String returnPhone;

    @JsonProperty("return_add")
    private String returnAddress;

    @JsonProperty("return_state")
    private String returnState;

    @JsonProperty("return_country")
    private String returnCountry;

    @JsonProperty("products_desc")
    private String productDescription;

    @JsonProperty("cod_amount")
    private String codAmount;

    @JsonProperty("order_date")
    private String orderDate;

    @JsonProperty("total_amount")
    private Integer totalAmount;

    @JsonProperty("seller_add")
    private String sellerAddress;

    @JsonProperty("seller_name")
    private String sellerName;

    @JsonProperty("quantity")
    private String quantity;

    @JsonProperty("shipment_width")
    private String shipmentWidth;
    @JsonProperty("shipment_length")
    private String shipmentLength;

    @JsonProperty("shipment_height")
    private String shipmentHeight;

    @JsonProperty("weight")
    private String weight;

    @JsonProperty("seller_gst_tin")
    private String sellerGstIn;

    @JsonProperty("shipping_mode")
    private String shippingMode;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public Integer getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public String getSellerGstIn() {
        return sellerGstIn;
    }

    public void setSellerGstIn(String sellerGstIn) {
        this.sellerGstIn = sellerGstIn;
    }

    public String getReturnPin() {
        return returnPin;
    }

    public void setReturnPin(String returnPin) {
        this.returnPin = returnPin;
    }

    public String getReturnAddress() {
        return returnAddress;
    }

    public void setReturnAddress(String returnAddress) {
        this.returnAddress = returnAddress;
    }

    public String getReturnPhone() {
        return returnPhone;
    }

    public void setReturnPhone(String returnPhone) {
        this.returnPhone = returnPhone;
    }

    public String getReturnCity() {
        return returnCity;
    }

    public void setReturnCity(String returnCity) {
        this.returnCity = returnCity;
    }

    public String getReturnState() {
        return returnState;
    }

    public void setReturnState(String returnState) {
        this.returnState = returnState;
    }

    public String getSellerAddress() {
        return sellerAddress;
    }

    public void setSellerAddress(String sellerAddress) {
        this.sellerAddress = sellerAddress;
    }

    public String getSellerName() {
        return sellerName;
    }

    public void setSellerName(String sellerName) {
        this.sellerName = sellerName;
    }

    public String getReturnCountry() {
        return returnCountry;
    }

    public void setReturnCountry(String returnCountry) {
        this.returnCountry = returnCountry;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCodAmount() {
        return codAmount;
    }

    public void setCodAmount(String codAmount) {
        this.codAmount = codAmount;
    }

    public String getShipmentLength() {
        return shipmentLength;
    }

    public void setShipmentLength(String shipmentLength) {
        this.shipmentLength = shipmentLength;
    }

    public String getShipmentWidth() {
        return shipmentWidth;
    }

    public void setShipmentWidth(String shipmentWidth) {
        this.shipmentWidth = shipmentWidth;
    }

    public String getShipmentHeight() {
        return shipmentHeight;
    }

    public void setShipmentHeight(String shipmentHeight) {
        this.shipmentHeight = shipmentHeight;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public String getShippingMode() {
        return shippingMode;
    }

    public void setShippingMode(String shippingMode) {
        this.shippingMode = shippingMode;
    }
}
