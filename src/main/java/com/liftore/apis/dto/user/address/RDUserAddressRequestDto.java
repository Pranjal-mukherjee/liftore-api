package com.liftore.apis.dto.user.address;

import jakarta.validation.constraints.NotBlank;

public class RDUserAddressRequestDto {
    private boolean isDefault;
    @NotBlank(message = "Full name is mandatory and cannot be blank")
    private String fullName;
    @NotBlank(message = "Phone number is mandatory and cannot be blank")
    private String mobileNumber;
    private String email;
    @NotBlank(message = "Pin is mandatory and cannot be blank")
    private String pinCode;
    private String address;
    private String district;
    private String state;
    private String addressType;
    private String landmark;
    private Boolean shippingIsBilling = true;
    private RDUserAddressRequestDto billingAddress;

    public RDUserAddressRequestDto getShippingAddress() {
        return billingAddress;
    }

    public void setShippingAddress(RDUserAddressRequestDto billingAddress) {
        this.billingAddress = billingAddress;
    }

    public Boolean getShippingIsBilling() {
        return shippingIsBilling;
    }

    public void setShippingIsBilling(Boolean shippingIsBilling) {
        this.shippingIsBilling = shippingIsBilling;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean aDefault) {
        isDefault = aDefault;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPinCode() {
        return pinCode;
    }

    public void setPinCode(String pinCode) {
        this.pinCode = pinCode;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getAddressType() {
        return addressType;
    }

    public void setAddressType(String addressType) {
        this.addressType = addressType;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }
}