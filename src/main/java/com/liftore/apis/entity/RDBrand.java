package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.*;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.FullTextField;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.Indexed;

import java.util.List;

@Entity
@Table(name = "rdes_brand")
@Indexed
public class RDBrand extends RDBaseEntity {
    @FullTextField(analyzer = "standard")
    private String name;
    private String tagline;

    @OneToOne
    @JoinTable(name = "rdes_brand_logo_mapping",
            joinColumns = @JoinColumn(name = "brand_id"), inverseJoinColumns = @JoinColumn(name = "logo_id"))
    private RDFile logo;
    @ManyToMany(mappedBy = "brand")
    private List<RDProduct> products;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTagline() {
        return tagline;
    }

    public void setTagline(String tagline) {
        this.tagline = tagline;
    }

    public RDFile getLogo() {
        return logo;
    }

    public void setLogo(RDFile logo) {
        this.logo = logo;
    }
    public List<RDProduct> getProducts() {
        return products;
    }
    public void setProducts(List<RDProduct> products) {
        this.products = products;
    }
}
