package com.liftore.apis.dashboard.sellerUser.dto;

import com.liftore.apis.dto.seller.RDSellerBasicDataDto;

public class RDSellerUserResponseDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private RDSellerBasicDataDto seller;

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

    public RDSellerBasicDataDto getSeller() {
        return seller;
    }

    public void setSeller(RDSellerBasicDataDto seller) {
        this.seller = seller;
    }
}
