package com.liftore.apis.authentication.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(name = "rdes_otp_request_limits",
        uniqueConstraints = @UniqueConstraint(columnNames = {"mobile_number", "request_date"}))
public class RDOTPRequestLimit extends RDBaseEntity {


    @Column(name = "mobile_number", nullable = false, length = 15)
    private String mobileNumber;

    @Column(name = "request_date", nullable = false)
    private LocalDate requestDate;

    @Column(name = "request_count", nullable = false)
    private Integer requestCount = 0;

    // Constructors
    public RDOTPRequestLimit() {
    }

    public RDOTPRequestLimit(String mobileNumber, LocalDate requestDate, Integer requestCount) {
        this.mobileNumber = mobileNumber;
        this.requestDate = requestDate;
        this.requestCount = requestCount;
    }


    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDate requestDate) {
        this.requestDate = requestDate;
    }

    public Integer getRequestCount() {
        return requestCount;
    }

    public void setRequestCount(Integer requestCount) {
        this.requestCount = requestCount;
    }

    // Increment the request count
    public void incrementRequestCount() {
        if (this.requestCount == null) {
            this.requestCount = 0;
        }
        this.requestCount++;
    }
}

