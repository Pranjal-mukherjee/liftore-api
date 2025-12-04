package com.liftore.apis.dto.seller;

import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.enums.RDSellerType;

public class RDSellerResponseDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private String address;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private String pickupLocation;
    private Double sellerPricePercentage;
    private String panNumber;
    private String gstIN;
    private String UTCode;
    private String foodSafetyNumber;
    private RDFileDto signature;
    private boolean isFixedCommission;

    private RDSellerType sellerType;
    private int sellerBearableLogisticPercentage;
    private Integer shopperceCommissionPercentage;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getPanNumber() {
        return panNumber;
    }

    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }

    public String getGstIN() {
        return gstIN;
    }

    public void setGstIN(String gstIN) {
        this.gstIN = gstIN;
    }

    public String getUTCode() {
        return UTCode;
    }

    public void setUTCode(String UTCode) {
        this.UTCode = UTCode;
    }

    public String getFoodSafetyNumber() {
        return foodSafetyNumber;
    }

    public void setFoodSafetyNumber(String foodSafetyNumber) {
        this.foodSafetyNumber = foodSafetyNumber;
    }

    public RDFileDto getSignature() {
        return signature;
    }

    public void setSignature(RDFileDto signature) {
        this.signature = signature;
    }

    public boolean isFixedCommission() {
        return isFixedCommission;
    }

    public void setFixedCommission(boolean fixedCommission) {
        isFixedCommission = fixedCommission;
    }

    public Double getSellerPricePercentage() {
        return sellerPricePercentage;
    }

    public void setSellerPricePercentage(Double sellerPricePercentage) {
        this.sellerPricePercentage = sellerPricePercentage;
    }

    public RDSellerType getSellerType() {
        return sellerType;
    }

    public void setSellerType(RDSellerType sellerType) {
        this.sellerType = sellerType;
    }

    public int getSellerBearableLogisticPercentage() {
        return sellerBearableLogisticPercentage;
    }

    public void setSellerBearableLogisticPercentage(int sellerBearableLogisticPercentage) {
        this.sellerBearableLogisticPercentage = sellerBearableLogisticPercentage;
    }

    public Integer getShopperceCommissionPercentage() {
        return shopperceCommissionPercentage;
    }

    public void setShopperceCommissionPercentage(Integer shopperceCommissionPercentage) {
        this.shopperceCommissionPercentage = shopperceCommissionPercentage;
    }
}