package com.liftore.apis.dto.filter;

import com.liftore.apis.enums.RDGender;

public class RDFilterAttributePropertyDto {
    private Long colorId;
    private String colorName;
    private Long sizeId;
    private String sizeName;
    private Double price;
    private RDGender gender;

    public RDFilterAttributePropertyDto(Long colorId, String colorName, Long sizeId, String sizeName, Double price, RDGender gender) {
        this.colorId = colorId;
        this.colorName = colorName;
        this.sizeId = sizeId;
        this.sizeName = sizeName;
        this.price = price;
        this.gender = gender;
    }

    public Long getColorId() {
        return colorId;
    }

    public String getColorName() {
        return colorName;
    }

    public Long getSizeId() {
        return sizeId;
    }

    public String getSizeName() {
        return sizeName;
    }

    public Double getPrice() {
        return price;
    }

    public RDGender getGender() {
        return gender;
    }
}
