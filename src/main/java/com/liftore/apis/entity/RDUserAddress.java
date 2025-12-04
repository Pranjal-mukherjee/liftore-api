package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "rdes_user_address")
public class RDUserAddress extends RDBaseEntity {
    @ManyToOne(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinColumn(name = "user_id", nullable = false)
    private RDUser user;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean isDefault;
    private String fullName;
    private String mobileNumber;
    private String email;
    private String pinCode;
    private String address;
    private String district;
    private String state;
    @Column(columnDefinition = "TINYINT(1) DEFAULT 1")
    private Boolean shippingIsBilling;
    @Enumerated(EnumType.STRING)
    private ADDRESS_TYPE addressType;

    @Column(columnDefinition = "TEXT")
    private String landmark;

    @OneToOne(mappedBy = "userAddress", cascade = CascadeType.ALL)
    private RDBillingUserAddress billingUserAddress;


    public enum ADDRESS_TYPE {
        HOME,
        WORK,
        OTHER
    }



    public Boolean getShippingIsBilling() {
        return shippingIsBilling;
    }

    public void setShippingIsBilling(Boolean shippingIsBilling) {
        this.shippingIsBilling = shippingIsBilling;
    }

    public RDBillingUserAddress getBillingUserAddress() {
        return billingUserAddress;
    }

    public void setBillingUserAddress(RDBillingUserAddress billingUserAddress) {
        this.billingUserAddress = billingUserAddress;
    }

    public RDUser getUser() {
        return user;
    }

    public void setUser(RDUser user) {
        this.user = user;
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

    public ADDRESS_TYPE getAddressType() {
        return addressType;
    }

    public void setAddressType(ADDRESS_TYPE addressType) {
        this.addressType = addressType;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }
}