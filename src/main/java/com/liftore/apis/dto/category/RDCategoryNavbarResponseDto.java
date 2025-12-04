package com.liftore.apis.dto.category;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.liftore.apis.dto.file.RDFileDto;

import java.util.List;

public class RDCategoryNavbarResponseDto {

    @JsonIgnore
    private Long id;
    private String name;
    private String title;
    private String displayName;
    private String description;
    private String url;
    private RDFileDto backgroundImage;
    private RDFileDto bannerImage;
    private RDFileDto thumbnailImage;
    private List<RDCategoryNavbarResponseDto> children;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public void setUrl(String url) {
        this.url = url;
    }
    public List<RDCategoryNavbarResponseDto> getChildren() {
        return children;
    }

    public void setChildren(List<RDCategoryNavbarResponseDto> children) {
        this.children = children;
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

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}
