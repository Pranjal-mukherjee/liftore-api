package com.liftore.apis.authentication.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.liftore.apis.enums.RDMessageTemplateType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class RDResendOTPRequest {
    @NotBlank(message = "Mobile number is mandatory and cannot be blank")
    @Pattern(regexp = "[0-9]{10}", message = "Please enter a valid mobile number")
    @JsonProperty("mobile_number")
    private String mobileNumber;
    private RDMessageTemplateType type;

    public @NotBlank(message = "Mobile number is mandatory and cannot be blank") @Pattern(regexp = "[0-9]{10}", message = "Please enter a valid mobile number") String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(@NotBlank(message = "Mobile number is mandatory and cannot be blank") @Pattern(regexp = "[0-9]{10}", message = "Please enter a valid mobile number") String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public RDMessageTemplateType getType() {
        return type;
    }

    public void setType(RDMessageTemplateType type) {
        this.type = type;
    }
}
