package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dashboard.dashboarddata.entity.RDSellerUpload;
import com.liftore.apis.enums.RDSellerType;
import com.liftore.apis.payment.order.RDOrderShipment;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "rdes_seller")
public class RDSeller extends RDBaseEntity {
    private String firstName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private String pickupLocation;
    private Double sellerPricePercentage;
    @Column(columnDefinition = "INTEGER DEFAULT 0")
    private Integer shopperceCommissionPercentage;
    private String panNumber;
    private String gstIN;
    private String UTCode;
    private String foodSafetyNumber;
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "VARCHAR(255) DEFAULT 'COMMISSION_X'", nullable = false)
    private RDSellerType sellerType = RDSellerType.COMMISSION_X;
    @Column(columnDefinition = "INTEGER DEFAULT 10")
    private int sellerBearableLogisticPercentage;
    @Column(columnDefinition = "TINYINT(1) default false")
    private boolean isFixedCommission;
    @OneToOne
    @JoinColumn(name = "signature_id")
    private RDFile signature;

    @OneToMany(mappedBy = "seller")
    private List<RDOrderShipment> shipments;
    @OneToMany(mappedBy = "seller")
    private List<RDSellerUpload> sellerProductUploads;

    /**
     * @Lob annotation indicates that this field should be stored as a large object in the database.
     * This is appropriate for large text data (CLOB).
     * <p>
     * - If the field is a String or char[], it will be stored as a CLOB.
     * - If the field is a byte[] or Byte[], it will be stored as a BLOB.
     */
    @Lob
    private String address;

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

    public List<RDOrderShipment> getShipments() {
        return shipments;
    }

    public void setShipments(List<RDOrderShipment> shipments) {
        this.shipments = shipments;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public Double getSellerPricePercentage() {
        return sellerPricePercentage;
    }

    public void setSellerPricePercentage(Double sellerPricePercentage) {
        this.sellerPricePercentage = sellerPricePercentage;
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

    public RDFile getSignature() {
        return signature;
    }

    public void setSignature(RDFile signature) {
        this.signature = signature;
    }

    public boolean isFixedCommission() {
        return isFixedCommission;
    }

    public void setFixedCommission(boolean fixedCommission) {
        isFixedCommission = fixedCommission;
    }

    public String getFullName() {
        String fullName = this.firstName.trim();
        if (CommonUtils.isValidString(this.lastName)) {
            fullName += " " + this.lastName.trim();
        }
        return fullName;
    }

    public String getPickupLocationAddress() {
        String fullName = this.firstName.trim().replaceAll(" ", "-");
        if (CommonUtils.isValidString(this.lastName)) {
            fullName += "-" + this.lastName.trim().replaceAll(" ", "-");
        }
        return fullName.toLowerCase();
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

    public void setSellerBearableLogisticPercentage(int sellerPercentage) {
        this.sellerBearableLogisticPercentage = sellerPercentage;
    }

    public Integer getShopperceCommissionPercentage() {
        return shopperceCommissionPercentage;
    }

    public void setShopperceCommissionPercentage(Integer shopperceComissionPercentage) {
        this.shopperceCommissionPercentage = shopperceComissionPercentage;
    }

    public List<RDSellerUpload> getSellerProductUploads() {
        return sellerProductUploads;
    }

    public void setSellerProductUploads(List<RDSellerUpload> sellerProductUploads) {
        this.sellerProductUploads = sellerProductUploads;
    }
}