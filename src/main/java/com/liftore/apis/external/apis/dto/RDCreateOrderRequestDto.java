package com.liftore.apis.external.apis.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.liftore.apis.enums.RDPaymentMode;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class RDCreateOrderRequestDto {
    @NotBlank
    @JsonProperty("order_id")
    private String orderId;

    @NotBlank
    @JsonProperty("order_date")
    private String orderDate;

    @NotBlank
    @JsonProperty("pickup_location")
    private String pickupLocation;

    @NotBlank
    @JsonProperty("billing_customer_name")
    private String billingCustomerName;

    @NotBlank
    @JsonProperty("billing_last_name")
    private String billingLastName;

    @NotBlank
    @JsonProperty("billing_address")
    private String billingAddress;

    @NotBlank
    @JsonProperty("billing_city")
    private String billingCity;

    @NotNull
    @JsonProperty("billing_pincode")
    private Integer billingPincode;

    @NotBlank
    @JsonProperty("billing_state")
    private String billingState;

    @NotBlank
    @JsonProperty("billing_country")
    private String billingCountry;

    @NotBlank
    @Email
    @JsonProperty("billing_email")
    private String billingEmail;

    @NotNull
    @JsonProperty("billing_phone")
    private Long billingPhone;

    @NotNull
    @JsonProperty("shipping_is_billing")
    private Boolean shippingIsBilling;

    @JsonProperty("shipping_customer_name")
    private String shippingCustomerFirstName;

    @JsonProperty("shipping_last_name")
    private String shippingCustomerLastName;

    @JsonProperty("shipping_address")
    private String shippingAddress;

    @JsonProperty("shipping_city")
    private String shippingCity;

    @JsonProperty("shipping_pincode")
    private Integer shippingPincode;

    @JsonProperty("shipping_country")
    private String shippingCountry;

    @JsonProperty("shipping_state")
    private String shippingState;

    @JsonProperty("shipping_email")
    private String shippingEmail;

    @JsonProperty("shipping_phone")
    private Long shippingPhone;

    @NotNull
    @JsonProperty("order_items")
    private List<RDCreateOrderItemRequestDto> orderItems;

    @NotBlank
    @JsonProperty("payment_method")
    private String paymentMethod;

    @NotNull
    @JsonProperty("sub_total")
    private Integer subTotal;

    @NotNull
    @JsonProperty("length")
    private Float length;

    @NotNull
    @JsonProperty("breadth")
    private Float breadth;

    @NotNull
    @JsonProperty("height")
    private Float height;

    @NotNull
    @JsonProperty("weight")
    private Float weight;

    @NotNull
    @JsonProperty("shipping_charges")
    private Integer shippingCharges;

    public @NotBlank String getOrderId() {
        return orderId;
    }

    public void setOrderId(@NotBlank String orderId) {
        this.orderId = orderId;
    }

    public @NotBlank String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(@NotBlank String orderDate) {
        this.orderDate = orderDate;
    }

    public @NotBlank String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(@NotBlank String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public @NotBlank String getBillingCustomerName() {
        return billingCustomerName;
    }

    public void setBillingCustomerName(@NotBlank String billingCustomerName) {
        this.billingCustomerName = billingCustomerName;
    }

    public @NotBlank String getBillingAddress() {
        return billingAddress;
    }

    public void setBillingAddress(@NotBlank String billingAddress) {
        this.billingAddress = billingAddress;
    }

    public @NotBlank String getBillingCity() {
        return billingCity;
    }

    public void setBillingCity(@NotBlank String billingCity) {
        this.billingCity = billingCity;
    }

    public @NotNull Integer getBillingPincode() {
        return billingPincode;
    }

    public void setBillingPincode(@NotNull Integer billingPincode) {
        this.billingPincode = billingPincode;
    }

    public @NotBlank String getBillingState() {
        return billingState;
    }

    public void setBillingState(@NotBlank String billingState) {
        this.billingState = billingState;
    }

    public @NotBlank String getBillingCountry() {
        return billingCountry;
    }

    public void setBillingCountry(@NotBlank String billingCountry) {
        this.billingCountry = billingCountry;
    }

    public @NotBlank @Email String getBillingEmail() {
        return billingEmail;
    }

    public void setBillingEmail(@NotBlank @Email String billingEmail) {
        this.billingEmail = billingEmail;
    }

    public @NotNull Long getBillingPhone() {
        return billingPhone;
    }

    public void setBillingPhone(@NotNull Long billingPhone) {
        this.billingPhone = billingPhone;
    }

    public @NotNull Boolean getShippingIsBilling() {
        return shippingIsBilling;
    }

    public void setShippingIsBilling(@NotNull Boolean shippingIsBilling) {
        this.shippingIsBilling = shippingIsBilling;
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

    public Integer getShippingPincode() {
        return shippingPincode;
    }

    public void setShippingPincode(Integer shippingPincode) {
        this.shippingPincode = shippingPincode;
    }

    public String getShippingCountry() {
        return shippingCountry;
    }

    public void setShippingCountry(String shippingCountry) {
        this.shippingCountry = shippingCountry;
    }

    public String getShippingState() {
        return shippingState;
    }

    public void setShippingState(String shippingState) {
        this.shippingState = shippingState;
    }

    public String getShippingEmail() {
        return shippingEmail;
    }

    public void setShippingEmail(String shippingEmail) {
        this.shippingEmail = shippingEmail;
    }

    public Long getShippingPhone() {
        return shippingPhone;
    }

    public void setShippingPhone(Long shippingPhone) {
        this.shippingPhone = shippingPhone;
    }

    public @NotNull List<RDCreateOrderItemRequestDto> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(@NotNull List<RDCreateOrderItemRequestDto> orderItems) {
        this.orderItems = orderItems;
    }

    public @NotBlank String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(@NotBlank String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public @NotNull Integer getSubTotal() {
        return subTotal;
    }

    public void setSubTotal(@NotNull Integer subTotal) {
        this.subTotal = subTotal;
    }

    public @NotNull Float getLength() {
        return length;
    }

    public void setLength(@NotNull Float length) {
        this.length = length;
    }

    public @NotNull Float getBreadth() {
        return breadth;
    }

    public void setBreadth(@NotNull Float breadth) {
        this.breadth = breadth;
    }

    public @NotNull Float getHeight() {
        return height;
    }

    public void setHeight(@NotNull Float height) {
        this.height = height;
    }

    public @NotNull Float getWeight() {
        return weight;
    }

    public void setWeight(@NotNull Float weight) {
        this.weight = weight;
    }

    public String getShippingCustomerFirstName() {
        return shippingCustomerFirstName;
    }

    public void setShippingCustomerFirstName(String shippingCustomerFirstName) {
        this.shippingCustomerFirstName = shippingCustomerFirstName;
    }

    public String getShippingCustomerLastName() {
        return shippingCustomerLastName;
    }

    public void setShippingCustomerLastName(String shippingCustomerLastName) {
        this.shippingCustomerLastName = shippingCustomerLastName;
    }

    public @NotBlank String getBillingLastName() {
        return billingLastName;
    }

    public void setBillingLastName(@NotBlank String billingLastName) {
        this.billingLastName = billingLastName;
    }

    public @NotNull Integer getShippingCharges() {
        return shippingCharges;
    }

    public void setShippingCharges(@NotNull Integer shippingCharges) {
        this.shippingCharges = shippingCharges;
    }
}
