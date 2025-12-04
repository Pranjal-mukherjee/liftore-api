package com.liftore.apis.dto.user;

import com.liftore.apis.enums.RDGender;

import java.util.List;

public class RDUserProfileResponseDto {
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private RDGender gender;
    private List<RDGender> genderList;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public List<RDGender> getGenderList() {
        return genderList;
    }

    public void setGenderList(List<RDGender> genderList) {
        this.genderList = genderList;
    }
}
