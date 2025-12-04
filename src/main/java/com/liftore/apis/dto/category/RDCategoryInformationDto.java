package com.liftore.apis.dto.category;

import com.liftore.apis.dto.file.RDFileDto;

public class RDCategoryInformationDto {
    private String displayName;
    private String url;
    private String description;
    private RDFileDto bannerImage;
    private RDFileDto categoryImage;

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public RDFileDto getBannerImage() {
        return bannerImage;
    }

    public void setBannerImage(RDFileDto bannerImage) {
        this.bannerImage = bannerImage;
    }

    public RDFileDto getCategoryImage() {
        return categoryImage;
    }

    public void setCategoryImage(RDFileDto categoryImage) {
        this.categoryImage = categoryImage;
    }
}