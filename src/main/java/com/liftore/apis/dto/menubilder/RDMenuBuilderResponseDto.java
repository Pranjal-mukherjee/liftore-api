package com.liftore.apis.dto.menubilder;

import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.category.RDCategoryBasicDataDto;

import java.util.List;

public class RDMenuBuilderResponseDto {
    private Long id;
    private String displayName;
    private String partner;
    private String menuType;
    private String url;
    private Integer orderIndex;
    private RDFileDto iconMediaName;
    private RDCategoryBasicDataDto category;
    private RDMenuBuilderResponseDto parentMenuBuilder;
    private List<RDMenuBuilderResponseDto> children;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getMenuType() {
        return menuType;
    }

    public void setMenuType(String menuType) {
        this.menuType = menuType;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }

    public RDFileDto getIconMediaName() {
        return iconMediaName;
    }

    public void setIconMediaName(RDFileDto iconMediaName) {
        this.iconMediaName = iconMediaName;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public List<RDMenuBuilderResponseDto> getChildren() {
        return children;
    }

    public void setChildren(List<RDMenuBuilderResponseDto> children) {
        this.children = children;
    }

    public RDCategoryBasicDataDto getCategory() {
        return category;
    }

    public void setCategory(RDCategoryBasicDataDto category) {
        this.category = category;
    }

    public RDMenuBuilderResponseDto getParentMenuBuilder() {
        return parentMenuBuilder;
    }

    public void setParentMenuBuilder(RDMenuBuilderResponseDto parentMenuBuilder) {
        this.parentMenuBuilder = parentMenuBuilder;
    }
}
