package com.liftore.apis.dto.user;

import com.liftore.apis.enums.RDGender;

import java.time.Instant;

public class RDUserResponseDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String partner;
    private String mobileNumber;
    private Instant createdAt;
    private boolean isNumberVerified;
    private RDGender gender;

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

    public RDGender getGender() {
        return gender;
    }

    public void setGender(RDGender gender) {
        this.gender = gender;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isNumberVerified() {
        return isNumberVerified;
    }

    public void setNumberVerified(boolean numberVerified) {
        isNumberVerified = numberVerified;
    }
}
