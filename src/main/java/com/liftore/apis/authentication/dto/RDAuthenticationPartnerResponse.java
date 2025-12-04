package com.liftore.apis.authentication.dto;

public class RDAuthenticationPartnerResponse extends RDAuthenticationResponse {
    private String partner;
    public RDAuthenticationPartnerResponse(String firstName, String lastName, String mobileNumber, String token, String partner) {
        super(firstName, lastName, mobileNumber, token);
        this.partner = partner;
    }

    public RDAuthenticationPartnerResponse(String firstName, String lastName, String email, String mobileNumber, String token, String partner) {
        super(firstName, lastName, email, mobileNumber, token);
        this.partner = partner;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }
}
