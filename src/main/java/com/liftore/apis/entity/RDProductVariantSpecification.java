package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.*;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.FullTextField;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.Indexed;

@Entity
@Table(name = "rdes_product_variant_specification")
@Indexed
public class RDProductVariantSpecification extends RDBaseEntity {

    @Column(columnDefinition = "TEXT")
    private String variantKey;
    @Column(columnDefinition = "TEXT")
    @FullTextField
    private String variantValue;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id")
    private RDProductVariant productVariant;

    public RDProductVariantSpecification() {
    }

    public RDProductVariantSpecification(String variantKey, String variantValue, RDProductVariant productVariant) {
        this.variantKey = variantKey;
        this.variantValue = variantValue;
        this.productVariant = productVariant;
    }

    public String getVariantKey() {
        return variantKey;
    }

    public void setVariantKey(String variantKey) {
        this.variantKey = variantKey;
    }

    public String getVariantValue() {
        return variantValue;
    }

    public void setVariantValue(String variantValue) {
        this.variantValue = variantValue;
    }

    public RDProductVariant getProductVariant() {
        return productVariant;
    }

    public void setProductVariant(RDProductVariant productVariant) {
        this.productVariant = productVariant;
    }


}
