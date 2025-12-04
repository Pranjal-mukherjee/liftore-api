package com.liftore.apis.external.apis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class RDReturnOrderRequestDto {
    @JsonProperty("order_id")
    private String orderId;

    @JsonProperty("order_date")
    private String orderDate;

    @JsonProperty("pickup_customer_name")
    private String pickupCustomerName;

    @JsonProperty("pickup_last_name")
    private String pickupLastName;

    @JsonProperty("pickup_address")
    private String pickupAddress;

    @JsonProperty("pickup_city")
    private String pickupCity;

    @JsonProperty("pickup_state")
    private String pickupState;

    @JsonProperty("pickup_country")
    private String pickupCountry;

    @JsonProperty("pickup_pincode")
    private Integer pickupPincode;

    @JsonProperty("pickup_email")
    private String pickupEmail;

    @JsonProperty("pickup_phone")
    private Long pickupPhone;

    @JsonProperty("shipping_customer_name")
    private String shippingCustomerName;

    @JsonProperty("shipping_last_name")
    private String shippingLastName;

    @JsonProperty("shipping_address")
    private String shippingAddress;

    @JsonProperty("shipping_city")
    private String shippingCity;

    @JsonProperty("shipping_state")
    private String shippingState;

    @JsonProperty("shipping_country")
    private String shippingCountry;

    @JsonProperty("shipping_pincode")
    private Integer shippingPincode;

    @JsonProperty("shipping_email")
    private String shippingEmail;

    @JsonProperty("shipping_isd_code")
    private String shippingIsdCode;

    @JsonProperty("shipping_phone")
    private Long shippingPhone;

    @JsonProperty("order_items")
    private List<RDReturnOrderItemRequestDto> orderItems;

    @JsonProperty("payment_method")
    private String paymentMethod;

    @JsonProperty("sub_total")
    private Integer subTotal;

    @JsonProperty("length")
    private Float length;

    @JsonProperty("breadth")
    private Float breadth;

    @JsonProperty("height")
    private Float height;

    @JsonProperty("weight")
    private Float weight;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public String getPickupCustomerName() {
        return pickupCustomerName;
    }

    public void setPickupCustomerName(String pickupCustomerName) {
        this.pickupCustomerName = pickupCustomerName;
    }

    public String getPickupLastName() {
        return pickupLastName;
    }

    public void setPickupLastName(String pickupLastName) {
        this.pickupLastName = pickupLastName;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public String getPickupCity() {
        return pickupCity;
    }

    public void setPickupCity(String pickupCity) {
        this.pickupCity = pickupCity;
    }

    public String getPickupState() {
        return pickupState;
    }

    public void setPickupState(String pickupState) {
        this.pickupState = pickupState;
    }

    public String getPickupCountry() {
        return pickupCountry;
    }

    public void setPickupCountry(String pickupCountry) {
        this.pickupCountry = pickupCountry;
    }

    public Integer getPickupPincode() {
        return pickupPincode;
    }

    public void setPickupPincode(Integer pickupPincode) {
        this.pickupPincode = pickupPincode;
    }

    public String getPickupEmail() {
        return pickupEmail;
    }

    public void setPickupEmail(String pickupEmail) {
        this.pickupEmail = pickupEmail;
    }

    public Long getPickupPhone() {
        return pickupPhone;
    }

    public void setPickupPhone(Long pickupPhone) {
        this.pickupPhone = pickupPhone;
    }

    public String getShippingCustomerName() {
        return shippingCustomerName;
    }

    public void setShippingCustomerName(String shippingCustomerName) {
        this.shippingCustomerName = shippingCustomerName;
    }

    public String getShippingLastName() {
        return shippingLastName;
    }

    public void setShippingLastName(String shippingLastName) {
        this.shippingLastName = shippingLastName;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getShippingCity() {
        return shippingCity;
    }

    public void setShippingCity(String shippingCity) {
        this.shippingCity = shippingCity;
    }

    public String getShippingState() {
        return shippingState;
    }

    public void setShippingState(String shippingState) {
        this.shippingState = shippingState;
    }

    public String getShippingCountry() {
        return shippingCountry;
    }

    public void setShippingCountry(String shippingCountry) {
        this.shippingCountry = shippingCountry;
    }

    public Integer getShippingPincode() {
        return shippingPincode;
    }

    public void setShippingPincode(Integer shippingPincode) {
        this.shippingPincode = shippingPincode;
    }

    public String getShippingEmail() {
        return shippingEmail;
    }

    public void setShippingEmail(String shippingEmail) {
        this.shippingEmail = shippingEmail;
    }

    public String getShippingIsdCode() {
        return shippingIsdCode;
    }

    public void setShippingIsdCode(String shippingIsdCode) {
        this.shippingIsdCode = shippingIsdCode;
    }

    public Long getShippingPhone() {
        return shippingPhone;
    }

    public void setShippingPhone(Long shippingPhone) {
        this.shippingPhone = shippingPhone;
    }

    public List<RDReturnOrderItemRequestDto> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<RDReturnOrderItemRequestDto> orderItems) {
        this.orderItems = orderItems;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Integer getSubTotal() {
        return subTotal;
    }

    public void setSubTotal(Integer subTotal) {
        this.subTotal = subTotal;
    }

    public Float getLength() {
        return length;
    }

    public void setLength(Float length) {
        this.length = length;
    }

    public Float getBreadth() {
        return breadth;
    }

    public void setBreadth(Float breadth) {
        this.breadth = breadth;
    }

    public Float getHeight() {
        return height;
    }

    public void setHeight(Float height) {
        this.height = height;
    }

    public Float getWeight() {
        return weight;
    }

    public void setWeight(Float weight) {
        this.weight = weight;
    }
}
