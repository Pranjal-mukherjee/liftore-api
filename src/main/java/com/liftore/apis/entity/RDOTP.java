package com.liftore.apis.entity;

import com.liftore.apis.enums.RDAuthType;
import com.liftore.apis.enums.RDMessageTemplateType;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "rdes_otp")
public class RDOTP {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String otp;
    private Instant expiry;
    private String username;
    private String partner;
    @Enumerated(EnumType.STRING)
    private RDAuthType authType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private RDUser user;
    @Enumerated(EnumType.STRING)
    private RDMessageTemplateType type;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public Instant getExpiry() {
        return expiry;
    }

    public void setExpiry(Instant expiry) {
        this.expiry = expiry;
    }

    public RDUser getUser() {
        return user;
    }

    public void setUser(RDUser user) {
        this.user = user;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public RDAuthType getAuthType() {
        return authType;
    }

    public void setAuthType(RDAuthType authType) {
        this.authType = authType;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public RDMessageTemplateType getType() {
        return type;
    }

    public void setType(RDMessageTemplateType type) {
        this.type = type;
    }
}