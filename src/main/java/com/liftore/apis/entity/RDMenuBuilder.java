package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.enums.RDMenuType;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "rdes_menu_builder")
public class RDMenuBuilder extends RDBaseEntity {

    @Column(name = "display_name", nullable = false)
    private String displayName;
    private String partner;

    @Enumerated(EnumType.STRING)
    @Column(name = "menu_type", nullable = false)
    private RDMenuType menuType;

    private Long categoryId;

    private String url;

    private Integer orderIndex = 1;

    @ManyToOne
    @JoinColumn(name = "icon_id")
    private RDFile iconMediaName;
    private Long parentId;

    @Transient
    private List<RDMenuBuilder> children;

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public RDMenuType getMenuType() {
        return menuType;
    }

    public void setMenuType(RDMenuType menuType) {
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

    public RDFile getIconMediaName() {
        return iconMediaName;
    }

    public void setIconMediaName(RDFile iconMediaName) {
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

    public List<RDMenuBuilder> getChildren() {
        return children;
    }

    public void setChildren(List<RDMenuBuilder> children) {
        this.children = children;
    }
}