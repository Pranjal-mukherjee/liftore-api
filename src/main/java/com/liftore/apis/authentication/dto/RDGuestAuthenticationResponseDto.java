package com.liftore.apis.authentication.dto;

public class RDGuestAuthenticationResponseDto {
    private String firstName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private String token;
    private Boolean isNumberVerified;
    private long addressId;

    public RDGuestAuthenticationResponseDto() {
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

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Boolean getNumberVerified() {
        return isNumberVerified;
    }

    public void setNumberVerified(Boolean numberVerified) {
        isNumberVerified = numberVerified;
    }

    public long getAddressId() {
        return addressId;
    }

    public void setAddressId(long addressId) {
        this.addressId = addressId;
    }
}
