package com.liftore.apis.authentication.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.liftore.apis.enums.RDMessageTemplateType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class RDOTPVerificationRequest {

    @NotBlank(message = "OTP can not be blank")
    @Pattern(regexp = "^[0-9]{6}$", message = "Invalid OTP format")
    private String otp;

    @NotBlank(message = "Mobile number can not be blank")
    @JsonProperty("mobile_number")
    private String mobileNumber;
    private RDMessageTemplateType type;

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public RDMessageTemplateType getType() {
        return type;
    }

    public void setType(RDMessageTemplateType type) {
        this.type = type;
    }
}