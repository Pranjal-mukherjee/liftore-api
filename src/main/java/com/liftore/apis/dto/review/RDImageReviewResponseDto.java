package com.liftore.apis.dto.review;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.rating.RDRatingResponseDto;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.entity.RDRating;

public class RDImageReviewResponseDto {
    @JsonProperty(value = "image")
    private RDFileDto image;
    @JsonProperty(value = "rating")
    private RDRatingResponseDto rating;

    public RDImageReviewResponseDto(RDFile image, RDRating rating) {
        this.image = new RDFileDto(image);
        this.rating = new RDRatingResponseDto(rating);
    }

    public RDImageReviewResponseDto() {
    }
}
