package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.enums.RDGender;
import com.liftore.apis.enums.RDState;
import jakarta.persistence.*;
import org.hibernate.search.engine.backend.types.ObjectStructure;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "rdes_product")
@Indexed
public class RDProduct extends RDBaseEntity {

    private UUID productCode;
    @Column(columnDefinition = "TEXT")
    @FullTextField(analyzer = "standard")
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(columnDefinition = "TEXT")
    @FullTextField(analyzer = "standard")
    private String smallDescription;
    @ManyToOne
    @JoinColumn(name = "main_image")
    private RDFile mainImage;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "rdes_product_brand_mapping",
            joinColumns = @JoinColumn(name = "product_id"), inverseJoinColumns = @JoinColumn(name = "brand_id"))
    @IndexedEmbedded(includePaths = {"name"}, includeDepth = 1)
    @AssociationInverseSide(inversePath = @ObjectPath(@PropertyValue(propertyName = "products")))
    private List<RDBrand> brand;
    @ManyToOne
    @JoinColumn(name = "main_category")
    private RDCategory mainCategory;

    @ManyToMany(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH}, fetch = FetchType.LAZY)
    @JoinTable(name = "rdes_product_category_mapping",
            joinColumns = @JoinColumn(name = "product_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "category_id", referencedColumnName = "id"))
    @IndexedEmbedded(includePaths = {"displayName"}, includeDepth = 1)
    @AssociationInverseSide(inversePath = @ObjectPath(@PropertyValue(propertyName = "products")))
    private List<RDCategory> categories;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean exchangeAvailable;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean returnAvailable;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    @IndexedEmbedded(structure = ObjectStructure.NESTED, includePaths = {"title", "smallDescription", "price", "productVariantAttributes.attributeProperties.id", "variantSpecifications.variantValue"}, includeDepth = 3)
    @AssociationInverseSide(inversePath = @ObjectPath(@PropertyValue(propertyName = "product")))
    private List<RDProductVariant> variants;

    @Enumerated(value = EnumType.STRING)
    private RDState state;
    @Column(columnDefinition = "TEXT")
    private String otherInformation;
    @Column(columnDefinition = "VARCHAR(1000)")
    private String productTags;
    @Column(columnDefinition = "TINYINT(1)")
    private boolean isRefurbished;
    private String refurbishedInformation;
    @Enumerated(EnumType.STRING)
    @GenericField
    private RDGender gender;
    @Column(columnDefinition = "VARCHAR(255)")
    private String returnCondition;
    @Column(columnDefinition = "VARCHAR(255)")
    private String exchangeCondition;
    private Double gst;
    @Column(columnDefinition = "DOUBLE DEFAULT 0")
    private Double overallRating = 0.0;


    public String getReturnCondition() {
        return returnCondition;
    }

    public void setReturnCondition(String returnCondition) {
        this.returnCondition = returnCondition;
    }


    public RDGender getGender() {
        return gender;
    }

    public void setGender(RDGender gender) {
        this.gender = gender;
    }


    public UUID getProductCode() {
        return productCode;
    }

    public void setProductCode(UUID productCode) {
        this.productCode = productCode;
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

    public RDFile getMainImage() {
        return mainImage;
    }

    public void setMainImage(RDFile mainImage) {
        this.mainImage = mainImage;
    }

    public List<RDBrand> getBrand() {
        return brand;
    }

    public void setBrand(List<RDBrand> brand) {
        this.brand = brand;
    }

    public RDCategory getMainCategory() {
        return mainCategory;
    }

    public void setMainCategory(RDCategory mainCategory) {
        this.mainCategory = mainCategory;
    }

    public List<RDCategory> getCategories() {
        return categories;
    }

    public void setCategories(List<RDCategory> categories) {
        this.categories = categories;
    }

    public boolean isExchangeAvailable() {
        return exchangeAvailable;
    }

    public void setExchangeAvailable(boolean exchangeAvailable) {
        this.exchangeAvailable = exchangeAvailable;
    }

    public boolean isReturnAvailable() {
        return returnAvailable;
    }

    public void setReturnAvailable(boolean returnAvailable) {
        this.returnAvailable = returnAvailable;
    }

    public List<RDProductVariant> getVariants() {
        return variants;
    }

    public void setVariants(List<RDProductVariant> variants) {
        this.variants = variants;
    }

    public RDState getState() {
        return state;
    }

    public void setState(RDState state) {
        this.state = state;
    }

    public String getOtherInformation() {
        return otherInformation;
    }

    public void setOtherInformation(String otherInformation) {
        this.otherInformation = otherInformation;
    }

    public String getProductTags() {
        return productTags;
    }

    public void setProductTags(String productTags) {
        this.productTags = productTags;
    }

    public boolean isRefurbished() {
        return isRefurbished;
    }

    public void setRefurbished(boolean refurbished) {
        isRefurbished = refurbished;
    }

    public String getRefurbishedInformation() {
        return refurbishedInformation;
    }

    public void setRefurbishedInformation(String refurbishedInformation) {
        this.refurbishedInformation = refurbishedInformation;
    }

    public Double getGst() {
        return gst;
    }

    public void setGst(Double GST) {
        this.gst = GST;
    }

    public String getSmallDescription() {
        return smallDescription;
    }

    public void setSmallDescription(String smallDescription) {
        this.smallDescription = smallDescription;
    }

    public String getExchangeCondition() {
        return exchangeCondition;
    }

    public void setExchangeCondition(String exchangeCondition) {
        this.exchangeCondition = exchangeCondition;
    }

    public Double getOverallRating() {
        return overallRating;
    }

    public void setOverallRating(Double overallRating) {
        this.overallRating = overallRating;
    }

    @GenericField
    @DocumentId
    public Long getId() {
        return super.getId();
    }
}