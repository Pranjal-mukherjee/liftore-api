package com.liftore.apis.authentication.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RDRegistrationRequest {
    @NotBlank(message = "First name is mandatory and cannot be blank")
    @JsonProperty("first_name")
    private String firstName;
    @JsonProperty("last_name")
    private String lastName;
    @NotEmpty(message = "Mobile number is mandatory and cannot be blank")
    @Pattern(regexp = "[0-9]{10}", message = "Please enter a valid mobile number")
    @JsonProperty("mobile_number")
    private String mobileNumber;
    private String email;
    @NotBlank(message = "Password can not be left blank !")
    @Size(min = 8)
    @JsonProperty("password")
    private String password;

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

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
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
}