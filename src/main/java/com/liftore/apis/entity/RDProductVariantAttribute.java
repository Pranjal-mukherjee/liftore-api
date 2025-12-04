package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.*;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.*;

import java.util.List;

@Entity
@Table(name = "rdes_product_variant_attribute")
@Indexed
public class RDProductVariantAttribute extends RDBaseEntity {

    @ManyToOne
    @JoinColumn(name = "product_variant_id")
    private RDProductVariant productVariant;

    @ManyToMany
    @JoinTable(name = "rdes_product_variant_attribute_mapping",
            joinColumns = @JoinColumn(name = "product_variant_attribute_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "attribute_id", referencedColumnName = "id"))
    private List<RDAttribute> attributes;

    @ManyToMany
    @JoinTable(name = "rdes_product_variant_attribute_property_mapping",
            joinColumns = @JoinColumn(name = "variant_attribute_property_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "property_id", referencedColumnName = "id"))
    @IndexedEmbedded(includePaths = "id",includeDepth = 1)
    @AssociationInverseSide(inversePath = @ObjectPath(@PropertyValue(propertyName = "productVariantAttributeList")))
    private List<RDAttributeProperty> attributeProperties;

    private String attributeValue;

    public String getAttributeValue() {
        return attributeValue;
    }

    public void setAttributeValue(String attributeValue) {
        this.attributeValue = attributeValue;
    }

    public RDProductVariant getProductVariant() {
        return productVariant;
    }

    public void setProductVariant(RDProductVariant productVariant) {
        this.productVariant = productVariant;
    }

    public List<RDAttribute> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<RDAttribute> attributes) {
        this.attributes = attributes;
    }

    public List<RDAttributeProperty> getAttributeProperties() {
        return attributeProperties;
    }

    public void setAttributeProperties(List<RDAttributeProperty> attributeProperties) {
        this.attributeProperties = attributeProperties;
    }
}