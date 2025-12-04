package com.liftore.apis.dto.product;

import com.liftore.apis.dto.brand.RDProductBrandResponseDto;
import com.liftore.apis.dto.category.RDCategoryResponseDto;
import com.liftore.apis.dto.file.RDFileDto;

import java.util.List;

public class RDProductBriefResponseDto {
    private long id;
    private String title;
    private List<RDProductBrandResponseDto> brand;
    private RDCategoryResponseDto mainCategory;
    private RDFileDto mainImage;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
    public List<RDProductBrandResponseDto> getBrand() {
        return brand;
    }

    public void setBrand(List<RDProductBrandResponseDto> brand) {
        this.brand = brand;
    }

    public RDCategoryResponseDto getMainCategory() {
        return mainCategory;
    }

    public void setMainCategory(RDCategoryResponseDto mainCategory) {
        this.mainCategory = mainCategory;
    }

    public RDFileDto getMainImage() {
        return mainImage;
    }

    public void setMainImage(RDFileDto mainImage) {
        this.mainImage = mainImage;
    }
}
