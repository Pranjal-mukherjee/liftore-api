package com.liftore.apis.dto.rating;

import com.liftore.apis.dto.file.RDFileDto;

public class RDRatingProductDetailsDto{
    private String title;
    private RDFileDto mainImage;
    private String brand;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public RDFileDto getMainImage() {
        return mainImage;
    }

    public void setMainImage(RDFileDto mainImage) {
        this.mainImage = mainImage;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }
}
