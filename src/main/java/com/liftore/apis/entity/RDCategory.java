package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.*;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.FullTextField;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.Indexed;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rdes_category")
@Indexed
public class RDCategory extends RDBaseEntity {
    private String name;
    @FullTextField(analyzer = "standard")
    private String displayName;
    private String hierarchy;
    private String title;
    @Column(columnDefinition = "VARCHAR(1020)")
    private String description;
    private String url;
    @Column(nullable = true)
    private Long parentId;
    private int sortingOrder = 1;
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "background_image_id")
    private RDFile backgroundImage;
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "banner_image_id")
    private RDFile bannerImage;
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "thumbnail_image_id")
    private RDFile thumbnailImage;

    @ManyToMany
    @JoinTable(name = "rdes_product_category_mapping", joinColumns = @JoinColumn(name = "category_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "product_id", referencedColumnName = "id"))
    private List<RDProduct> products;

    @ManyToMany(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinTable(name = "rdes_category_attribute_mapping", joinColumns = {@JoinColumn(name = "category_id", referencedColumnName = "id")}, inverseJoinColumns = {@JoinColumn(name = "attribute_id", referencedColumnName = "id")})
    private List<RDAttribute> attributes;

    @ManyToMany(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinTable(name = "rdes_category_filter_mapping", joinColumns = {@JoinColumn(name = "category_id", referencedColumnName = "id")}, inverseJoinColumns = {@JoinColumn(name = "filter_id", referencedColumnName = "id")})

    private List<RDFilterAttribute> filters;

    @Column(columnDefinition = "TINYINT(0) DEFAULT TRUE")
    private boolean isLastChild = false;

    public List<RDFilterAttribute> getFilters() {
        return filters;
    }

    public void setFilters(List<RDFilterAttribute> filters) {
        this.filters = filters;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getParentId() {
        return parentId;
    }

    public List<RDProduct> getProducts() {
        return products;
    }

    public void setProduct(List<RDProduct> products) {
        this.products = products;
    }

    public List<RDAttribute> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<RDAttribute> attributes) {
        this.attributes = attributes;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public RDFile getBackgroundImage() {
        return backgroundImage;
    }

    public void setBackgroundImage(RDFile backgroundImage) {
        this.backgroundImage = backgroundImage;
    }

    public RDFile getBannerImage() {
        return bannerImage;
    }

    public void setBannerImage(RDFile bannerImage) {
        this.bannerImage = bannerImage;
    }

    public RDFile getThumbnailImage() {
        return thumbnailImage;
    }

    public void setThumbnailImage(RDFile thumbnailImage) {
        this.thumbnailImage = thumbnailImage;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public int getSortingOrder() {
        return sortingOrder;
    }

    public void setSortingOrder(int sortingOrder) {
        this.sortingOrder = sortingOrder;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setProducts(List<RDProduct> products) {
        this.products = products;
    }

    public boolean isLastChild() {
        return isLastChild;
    }

    public void setLastChild(boolean lastChild) {
        isLastChild = lastChild;
    }

    public void addAttribute(RDAttribute attribute) {
        if (attribute != null) {
            if (this.attributes == null) {
                this.attributes = new ArrayList<>();
                this.attributes.add(attribute);
            } else {
                if (this.attributes.stream().anyMatch(a -> !a.getId().equals(attribute.getId()))) {
                    this.attributes.add(attribute);
                }
            }
        }
    }

    public void updateAttributes(List<RDAttribute> newAttributes) {
        if (newAttributes != null) {
            List<Long> newAttributeIds = newAttributes.stream().map(RDAttribute::getId).toList();

            if (this.attributes != null) {
                this.attributes.removeIf(attribute -> !newAttributeIds.contains(attribute.getId()));
            }

            for (RDAttribute newAttribute : newAttributes) {
                if (newAttribute != null && this.attributes.stream().noneMatch(a -> a.getId().equals(newAttribute.getId()))) {
                    this.attributes.add(newAttribute);
                }
            }
        }
    }

    public void updateFilters(List<RDFilterAttribute> filterAttributes) {
        if (filterAttributes != null) {
            List<Long> filterAttributeIds = filterAttributes.stream().map(RDFilterAttribute::getId).toList();

            if (this.filters != null) {
                this.filters.removeIf(filter -> !filterAttributeIds.contains(filter.getId()));
            }

            for (RDFilterAttribute filterAttribute : filterAttributes) {
                if (filterAttribute != null && this.filters.stream().noneMatch(a -> a.getId().equals(filterAttribute.getId()))) {
                    this.filters.add(filterAttribute);
                }
            }
        }
    }

    public String getHierarchy() {
        return hierarchy;
    }

    public void setHierarchy(String hierarchy) {
        this.hierarchy = hierarchy;
    }
}