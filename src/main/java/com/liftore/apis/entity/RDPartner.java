package com.liftore.apis.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "rdes_partner")
public class RDPartner implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @Column(unique = true)
    private String partner;
    @Column(unique = true)
    private String email;
    private String password;
    private String mobileNumber;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean accountVerified = true;
    @Column(columnDefinition = "TINYINT(1) default 1")
    private boolean visibility = true;
    @OneToOne(mappedBy = "partner")
    private RDPartnerDetail partnerDetail;
    @Column(columnDefinition = "INTEGER DEFAULT 50")
    private int profitSharePercentage;
    private String domain;

    @ElementCollection
    private List<String> otherDomains;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("partner"));
    }

    @ElementCollection
    private List<Long> sellerIds;

    @ElementCollection
    private List<Long> categoryIds;

    @ElementCollection
    private List<Long> productIds;

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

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

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public boolean isAccountVerified() {
        return accountVerified;
    }

    public void setAccountVerified(boolean accountVerified) {
        this.accountVerified = accountVerified;
    }

    public boolean isVisibility() {
        return visibility;
    }

    public void setVisibility(boolean visibility) {
        this.visibility = visibility;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public RDPartnerDetail getPartnerDetail() {
        return partnerDetail;
    }

    public void setPartnerDetail(RDPartnerDetail partnerDetail) {
        this.partnerDetail = partnerDetail;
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

    public Integer getProfitSharePercentage() {
        return profitSharePercentage;
    }

    public void setProfitSharePercentage(Integer profitSharePercentage) {
        this.profitSharePercentage = profitSharePercentage;
    }

    public void setProfitSharePercentage(int profitSharePercentage) {
        this.profitSharePercentage = profitSharePercentage;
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