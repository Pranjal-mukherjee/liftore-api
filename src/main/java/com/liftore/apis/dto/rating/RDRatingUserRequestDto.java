package com.liftore.apis.dto.rating;

import com.liftore.apis.dto.review.RDRatingUpdateRequestDto;
import com.liftore.apis.dto.user.RDUserResponseDto;

public class RDRatingUserRequestDto extends RDRatingUpdateRequestDto {
   private RDUserResponseDto user;

    public RDUserResponseDto getUser() {
        return user;
    }

    public void setUser(RDUserResponseDto user) {
        this.user = user;
    }
}
