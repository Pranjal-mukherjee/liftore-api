package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rdes_attribute")
public class RDAttribute extends RDBaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @OneToMany(mappedBy = "attribute", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RDAttributeProperty> properties;

    @ManyToMany(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinTable(name = "rdes_category_attribute_mapping",
            joinColumns = {@JoinColumn(name = "attribute_id", referencedColumnName = "id")},
            inverseJoinColumns = {@JoinColumn(name = "category_id", referencedColumnName = "id")}
    )
    private List<RDCategory> categories;

    public RDAttribute() {
    }

    public RDAttribute(String name, String displayName) {
        this.name = name;
        this.displayName = displayName;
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

    public List<RDAttributeProperty> getProperties() {
        return properties;
    }

    public void setProperties(List<RDAttributeProperty> properties) {
        this.properties = properties;
    }

    public List<RDCategory> getCategories() {
        return categories;
    }

    public void setCategories(List<RDCategory> categories) {
        this.categories = categories;
    }

    public void addCategory(RDCategory category) {
        if (category != null) {
            if (this.categories == null) {
                this.categories = new ArrayList<>();
            }
            categories.add(category);
        }
    }
}
