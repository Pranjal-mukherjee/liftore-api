package com.liftore.apis.dto.rating;


public class RDCountSpecificRatingResponseDto {
    private String star;
    private Long countOfStar;

    public RDCountSpecificRatingResponseDto(String star, Long countOfStar) {
        this.star = star;
        this.countOfStar = countOfStar;
    }

    public String getStar() {
        return star;
    }

    public void setStar(String star) {
        this.star = star;
    }

    public Long getCountOfStar() {
        return countOfStar;
    }

    public void setCountOfStar(Long countOfStar) {
        this.countOfStar = countOfStar;
    }
}
