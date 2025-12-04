package com.liftore.apis.dto.partner;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class RDPartnerRequestDto {
    @NotBlank(message = "Name could not blank")
    private String name;
    @NotBlank(message = "Partner name could not blank")
    private String partner;
    @NotBlank(message = "Email could not blank")
    private String email;

    private String password;
    @NotBlank(message = "Mobile number could not blank")
    private String mobileNumber;
    private String domain;

    private List<String> otherDomains;

    private List<Long> sellerIds;
    private List<Long> categoryIds;
    private List<Long> productIds;

    public @NotBlank(message = "Name could not blank") String getName() {
        return name;
    }

    public void setName(@NotBlank(message = "Name could not blank") String name) {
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public List<Long> getSellerIds() {
        return sellerIds;
    }

    public void setSellerIds(List<Long> sellerIds) {
        this.sellerIds = sellerIds;
    }

    public List<Long> getCategoryIds() {
        return categoryIds;
    }

    public void setCategoryIds(List<Long> categoryIds) {
        this.categoryIds = categoryIds;
    }

    public List<Long> getProductIds() {
        return productIds;
    }

    public void setProductIds(List<Long> productIds) {
        this.productIds = productIds;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public List<String> getOtherDomains() {
        return otherDomains;
    }

    public void setOtherDomains(List<String> otherDomains) {
        this.otherDomains = otherDomains;
    }
}