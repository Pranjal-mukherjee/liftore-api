package com.liftore.apis.dashboard.publisheruser.dto;

import com.liftore.apis.dto.partner.RDPartnerBasicInfoDto;

public class RDPublisherUserResponseDto {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private RDPartnerBasicInfoDto partner;
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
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
    public RDPartnerBasicInfoDto getPartner() {
        return partner;
    }
    public void setPartner(RDPartnerBasicInfoDto partner) {
        this.partner = partner;
    }
}
