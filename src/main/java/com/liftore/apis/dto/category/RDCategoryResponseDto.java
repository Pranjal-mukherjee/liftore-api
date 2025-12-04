package com.liftore.apis.dto.category;

import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.attribute.RDAttributeResponseDto;
import com.liftore.apis.dto.filter.RDFilterAttributeResponseDto;

import java.util.List;

public class RDCategoryResponseDto {

    private long id;
    private String name;
    private String displayName;
    private String title;
    private String description;
    private String url;
    private Long parentId;
    private RDFileDto backgroundImage;
    private RDFileDto bannerImage;
    private RDFileDto thumbnailImage;
    private List<RDAttributeResponseDto> attributes;
    private List<RDFilterAttributeResponseDto> filters;

    public List<RDFilterAttributeResponseDto> getFilters() {
        return filters;
    }

    public void setFilters(List<RDFilterAttributeResponseDto> filters) {
        this.filters = filters;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public RDFileDto getBackgroundImage() {
        return backgroundImage;
    }

    public void setBackgroundImage(RDFileDto backgroundImage) {
        this.backgroundImage = backgroundImage;
    }

    public RDFileDto getBannerImage() {
        return bannerImage;
    }

    public void setBannerImage(RDFileDto bannerImage) {
        this.bannerImage = bannerImage;
    }

    public RDFileDto getThumbnailImage() {
        return thumbnailImage;
    }

    public void setThumbnailImage(RDFileDto thumbnailImage) {
        this.thumbnailImage = thumbnailImage;
    }

    public List<RDAttributeResponseDto> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<RDAttributeResponseDto> attributes) {
        this.attributes = attributes;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}
