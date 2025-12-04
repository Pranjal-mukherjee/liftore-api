package com.liftore.apis.dto.partner;

public class RDPartnerListingDto {
    private Long id;
    private String name;
    private String partner;
    private String email;
    private String domain;
    private Long partnerDetailId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public Long getPartnerDetailId() {
        return partnerDetailId;
    }

    public void setPartnerDetailId(Long partnerDetailId) {
        this.partnerDetailId = partnerDetailId;
    }
}
