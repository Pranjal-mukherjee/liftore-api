package com.liftore.apis.authentication.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RDAuthenticationRequest {
    @NotBlank(message = "Mobile number is mandatory and cannot be blank")
    @Pattern(regexp = "[0-9]{10}", message = "Please enter a valid mobile number")
    @JsonProperty("mobile_number")
    private String mobileNumber;

    @NotBlank(message = "Password is mandatory and cannot be blank")
    @Size(min = 8 , message = "Password length should be minimum of 8 characters!")
    private String password;
    public String getMobileNumber() {
        return mobileNumber;
    }
    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public @NotBlank(message = "Mobile number is mandatory and cannot be blank") @Size(min = 8, message = "Password length should be minimum of 8 characters!") String getPassword() {
        return password;
    }

    public void setPassword(@NotBlank(message = "Password is mandatory and cannot be blank") @Size(min = 8, message = "Password length should be minimum of 8 characters!") String password) {
        this.password = password;
    }
}