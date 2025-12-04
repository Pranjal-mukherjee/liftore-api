package com.liftore.apis.external.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.enums.RDAPIServiceType;
import com.liftore.apis.enums.RDDeliveryServiceName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "rdes_delivery_service")
public class RDAPIRecordService extends RDBaseEntity {
    private RDDeliveryServiceName serviceName;
    private RDAPIServiceType type;
    @Column(columnDefinition = "TEXT")
    private String domainURL;
    private String email;
    private String password;
    @Column(columnDefinition = "TEXT")
    private String token;
    private Instant expiresAt;
    private Long companyId;
    private String firstName;
    private String lastName;

    public RDDeliveryServiceName getServiceName() {
        return serviceName;
    }

    public void setServiceName(RDDeliveryServiceName serviceName) {
        this.serviceName = serviceName;
    }

    public RDAPIServiceType getType() {
        return type;
    }

    public void setType(RDAPIServiceType type) {
        this.type = type;
    }

    public String getDomainURL() {
        return domainURL;
    }

    public void setDomainURL(String domainURL) {
        this.domainURL = domainURL;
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

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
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
}
