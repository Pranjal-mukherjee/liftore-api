package com.liftore.apis.dto.user;

import com.liftore.apis.entity.RDUser;

public class RDUserBasicInfoResponseDto {
    private Long id;
    private String firstName;
    private String lastName;
    public RDUserBasicInfoResponseDto(RDUser user) {
        this.id = user.getId();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
    }

    public RDUserBasicInfoResponseDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
