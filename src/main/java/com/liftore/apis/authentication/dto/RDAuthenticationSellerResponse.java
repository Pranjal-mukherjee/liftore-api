package com.liftore.apis.authentication.dto;

public class RDAuthenticationSellerResponse extends RDAuthenticationResponse {
    private String seller;

    public RDAuthenticationSellerResponse(String firstName, String lastName, String mobileNumber, String token, String seller) {
        super(firstName, lastName, mobileNumber, token);
        this.seller = seller;
    }

    public RDAuthenticationSellerResponse(String firstName, String lastName, String email, String mobileNumber, String token, String seller) {
        super(firstName, lastName, email, mobileNumber, token);
        this.seller = seller;
    }

    public String getSeller() {
        return seller;
    }

    public void setSeller(String seller) {
        this.seller = seller;
    }
}