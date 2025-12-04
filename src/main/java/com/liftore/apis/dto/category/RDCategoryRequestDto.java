package com.liftore.apis.dto.category;

import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public class RDCategoryRequestDto {

    @NotBlank(message = "Name is mandatory")
    private String name;
    @NotBlank(message = "Display name is mandatory")
    private String displayName;
    private String title;
    private String description;
    @NotBlank(message = "URL is mandatory")
    private String url;
    private Long parentId;
    private int sortingOrder = 1;
    private String backgroundImage;
    private String bannerImage;
    private String thumbnailImage;

    private Set<Long> attributeIds;

    private Set<Long> filterIds;

    public Set<Long> getFilterIds() {
        return filterIds;
    }

    public void setFilterIds(Set<Long> filterIds) {
        this.filterIds = filterIds;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getSortingOrder() {
        return sortingOrder;
    }

    public void setSortingOrder(int sortingOrder) {
        this.sortingOrder = sortingOrder;
    }

    public String getBackgroundImage() {
        return backgroundImage;
    }

    public void setBackgroundImage(String backgroundImage) {
        this.backgroundImage = backgroundImage;
    }

    public String getBannerImage() {
        return bannerImage;
    }

    public void setBannerImage(String bannerImage) {
        this.bannerImage = bannerImage;
    }

    public String getThumbnailImage() {
        return thumbnailImage;
    }

    public void setThumbnailImage(String thumbnailImage) {
        this.thumbnailImage = thumbnailImage;
    }

    public Set<Long> getAttributeIds() {
        return attributeIds;
    }

    public void setAttributeIds(Set<Long> attributeIds) {
        this.attributeIds = attributeIds;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
}