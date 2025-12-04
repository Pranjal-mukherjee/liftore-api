package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.enums.RDFilterAttributeProperty;
import jakarta.persistence.*;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.DocumentId;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.GenericField;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.Indexed;

import java.util.List;

@Entity
@Table(name = "rdes_attribute_property")
@Indexed
public class RDAttributeProperty extends RDBaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attribute_id", nullable = false)
    private RDAttribute attribute;
    @Enumerated(EnumType.STRING)
    private RDFilterAttributeProperty type;
    @ManyToMany(mappedBy = "attributeProperties")
    private List<RDProductVariantAttribute> productVariantAttributeList;

    public RDFilterAttributeProperty getType() {
        return type;
    }

    public void setType(RDFilterAttributeProperty type) {
        this.type = type;
    }



    public RDAttributeProperty() {
    }

    public RDAttributeProperty(String name, RDAttribute attribute) {
        this.name = name;
        this.attribute = attribute;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public RDAttribute getAttribute() {
        return attribute;
    }

    public void setAttribute(RDAttribute attribute) {
        this.attribute = attribute;
    }

    public List<RDProductVariantAttribute> getProductVariantAttributeList() {
        return productVariantAttributeList;
    }

    public void setProductVariantAttributeList(List<RDProductVariantAttribute> productVariantAttributeList) {
        this.productVariantAttributeList = productVariantAttributeList;
    }
    @GenericField
    @DocumentId
    public Long getId() {
        return super.getId();
    }
}
