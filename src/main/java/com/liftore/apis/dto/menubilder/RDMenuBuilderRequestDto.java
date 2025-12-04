package com.liftore.apis.dto.menubilder;

import com.liftore.apis.enums.RDMenuType;
import jakarta.validation.constraints.NotBlank;

public class RDMenuBuilderRequestDto {
   @NotBlank(message = "Display name can not be blank")
    private String displayName;
   private String partner;
    @NotBlank(message = "Menu type is mandatory")
    private RDMenuType menuType;
    @NotBlank(message = "Menu type is mandatory")
    private Long categoryId;

    @NotBlank(message = "URL can not be blank")
    private String url;
    private Integer orderIndex;
    private String iconMediaName;
    private Long parentId;

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public @NotBlank(message = "Menu type is mandatory") RDMenuType getMenuType() {
        return menuType;
    }

    public void setMenuType(@NotBlank(message = "Menu type is mandatory") RDMenuType menuType) {
        this.menuType = menuType;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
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

    public String getIconMediaName() {
        return iconMediaName;
    }

    public void setIconMediaName(String iconMediaName) {
        this.iconMediaName = iconMediaName;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
}