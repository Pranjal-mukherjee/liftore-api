package com.liftore.apis.dto.rating;

import java.util.List;

public class RDCountAndAvgRatingResponseDto {
    private Long ratingCount;
    private Double avgRating;
    private List<RDCountSpecificRatingResponseDto> countOfStar;
    private RDRatingProductDetailsDto productDetails;

    public RDCountAndAvgRatingResponseDto(Long ratingCount, Double avgRating) {
        this.ratingCount = ratingCount;
        this.avgRating = avgRating;
    }

    public Long getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(Long ratingCount) {
        this.ratingCount = ratingCount;
    }

    public Double getAvgRating() {
        return avgRating;
    }

    public void setAvgRating(Double avgRating) {
        this.avgRating = avgRating;
    }

    public List<RDCountSpecificRatingResponseDto> getCountOfStar() {
        return countOfStar;
    }

    public void setCountOfStar(List<RDCountSpecificRatingResponseDto> countOfStar) {
        this.countOfStar = countOfStar;
    }

    public RDRatingProductDetailsDto getProductDetails() {
        return productDetails;
    }

    public void setProductDetails(RDRatingProductDetailsDto productDetails) {
        this.productDetails = productDetails;
    }
}
