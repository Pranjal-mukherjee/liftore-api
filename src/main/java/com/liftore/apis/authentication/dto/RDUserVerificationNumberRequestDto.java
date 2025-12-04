package com.liftore.apis.authentication.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class RDUserVerificationNumberRequestDto {
    @NotBlank(message = "Mobile number is mandatory and cannot be blank")
    @Pattern(regexp = "[0-9]{10}", message = "Please enter a valid mobile number")
    @JsonProperty("mobile_number")
    private String mobileNumber;

    private String token;

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
