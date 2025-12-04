package com.liftore.apis.dto.user;

import com.liftore.apis.enums.RDGender;
import jakarta.validation.constraints.NotNull;

public class RDUserProfileRequestDto {
    @NotNull(message = "First name can not be blank")
    private String firstName;
    private String lastName;
    private String email;
    private RDGender gender;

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public RDGender getGender() {
        return gender;
    }

    public void setGender(RDGender gender) {
        this.gender = gender;
    }
}
