package com.liftore.apis.authentication.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RDAuthenticationResponse {

    private String firstName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private String token;
    private Boolean isNumberVerified;
    private long addressId;

    public RDAuthenticationResponse() {
    }

    public RDAuthenticationResponse(String firstName, String lastName, String mobileNumber, String token) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.mobileNumber = mobileNumber;
        this.token = token;
    }

    public RDAuthenticationResponse(String firstName, String lastName, String email, String mobileNumber, String token) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.mobileNumber = mobileNumber;
        this.token = token;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean getNumberVerified() {
        return isNumberVerified;
    }

    @JsonProperty("isNumberVerified")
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