package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.common.CommonUtils;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "rdes_product_variant")
@SQLRestriction("visibility = true")
@Indexed
public class RDProductVariant extends RDBaseEntity {

    @Column(columnDefinition = "TEXT")
    @FullTextField(analyzer = "standard")
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    @FullTextField(analyzer = "standard")
    private String smallDescription;
    private double mrp;
    @GenericField
    private double price;
    @Column(nullable = true)
    private Double discountPercentage;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "rdes_product_variant_main_image_mapping",
            joinColumns = @JoinColumn(name = "product_variant_id"), inverseJoinColumns = @JoinColumn(name = "file_id"))
    private List<RDFile> mainImage;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "rdes_product_variant_products_image_mapping",
            joinColumns = @JoinColumn(name = "product_variant_id"), inverseJoinColumns = @JoinColumn(name = "file_id"))
    private List<RDFile> productImages;

    @ManyToOne
    @JoinColumn(name = "product_id")
    // @IndexedEmbedded
    private RDProduct product;

    @OneToMany(mappedBy = "productVariant", cascade = CascadeType.ALL)
    @IndexedEmbedded(includePaths = {"attributeProperties.id"}, includeDepth = 2)
    @AssociationInverseSide(inversePath = @ObjectPath(@PropertyValue(propertyName = "productVariant")))
    private List<RDProductVariantAttribute> productVariantAttributes;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "rdes_variant_seller_mapping",
            joinColumns = @JoinColumn(name = "variant_id"), inverseJoinColumns = @JoinColumn(name = "seller_id"))
    private List<RDProductSeller> sellers;
    private Double shippingWeight;
    @Column(columnDefinition = "DOUBLE")
    private Integer packageLength;
    @Column(columnDefinition = "DOUBLE")
    private Integer packageHeight;
    @Column(columnDefinition = "DOUBLE")
    private Integer packageBreadth;
    private String ageGroup;
    private Double sellerPrice;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "productVariant")
    @IndexedEmbedded(includeDepth = 1, includePaths = {"variantValue"})
    @AssociationInverseSide(inversePath = @ObjectPath(@PropertyValue(propertyName = "productVariant")))
    private List<RDProductVariantSpecification> variantSpecifications;

    @ElementCollection
    @CollectionTable(name = "rdes_product_variant_feature", joinColumns = @JoinColumn(name = "variant_id"))
    @Column(name = "features", columnDefinition = "TEXT")
    private List<String> variantFeatures;

    public String getSmallDescription() {
        return smallDescription;
    }

    public void setSmallDescription(String smallDescription) {
        this.smallDescription = smallDescription;
    }

    public double getMrp() {
        return mrp;
    }

    public void setMrp(double mrp) {
        this.mrp = mrp;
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(Double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public List<RDFile> getMainImage() {
        return mainImage;
    }

    public void setMainImage(List<RDFile> mainImage) {
        this.mainImage = mainImage;
    }

    public List<RDFile> getProductImages() {
        return productImages;
    }

    public void setProductImages(List<RDFile> productImages) {
        this.productImages = productImages;
    }

    public RDProduct getProduct() {
        return product;
    }

    public void setProduct(RDProduct product) {
        this.product = product;
    }

    public List<RDProductVariantAttribute> getProductVariantAttributes() {
        return productVariantAttributes;
    }

    public void setProductVariantAttributes(List<RDProductVariantAttribute> productVariantAttributes) {
        this.productVariantAttributes = productVariantAttributes;
    }

    public List<RDProductSeller> getSellers() {
        return sellers;
    }

    public void setSellers(List<RDProductSeller> sellers) {
        this.sellers = sellers;
    }

    public Double getShippingWeight() {
        return shippingWeight;
    }

    public void setShippingWeight(Double shippingWeight) {
        this.shippingWeight = shippingWeight;
    }

    public Integer getPackageLength() {
        return packageLength;
    }

    public void setPackageLength(Integer packageLength) {
        this.packageLength = packageLength;
    }

    public Integer getPackageHeight() {
        return packageHeight;
    }

    public void setPackageHeight(Integer packageHeight) {
        this.packageHeight = packageHeight;
    }

    public Integer getPackageBreadth() {
        return packageBreadth;
    }

    public void setPackageBreadth(Integer packageBreadth) {
        this.packageBreadth = packageBreadth;
    }

    public String getAgeGroup() {
        return ageGroup;
    }

    public void setAgeGroup(String ageGroup) {
        this.ageGroup = ageGroup;
    }

    public List<RDProductVariantSpecification> getVariantSpecifications() {
        return variantSpecifications;
    }

    public Double getSellerPrice() {
        return sellerPrice;
    }

    public void setSellerPrice(Double sellerPrice) {
        this.sellerPrice = sellerPrice;
    }

    public void setVariantSpecifications(List<RDProductVariantSpecification> variantSpecifications) {
        this.variantSpecifications = variantSpecifications;
    }

    public List<String> getVariantFeatures() {
        return variantFeatures;
    }

    public void addProductSeller(RDProductSeller productSeller) {
        if (this.sellers == null) {
            this.sellers = new ArrayList<>();
        }
        this.sellers.add(productSeller);
    }


    public void setVariantFeatures(List<String> variantFeatures) {
        this.variantFeatures = variantFeatures;
    }

    public List<RDProductVariantSpecification> getVariantSpecifications(String value, RDProductVariant productVariant) {
        if (CommonUtils.isValidString(value)) {
            String[] values = value.split("\n");
            if (values.length > 0) {
                List<RDProductVariantSpecification> variantSpecifications = new ArrayList<>();
                for (int i = 0; i < values.length; i++) {
                    String[] keyValue = values[i].split(":", 2);
                    // limit 2 will ensure split into at most two parts
                    // if there are multiple colon in value it will assume as part of string
                    // example gender: men:women if will return gender and men:women

                    if (keyValue.length == 2) {
                        RDProductVariantSpecification variantSpecification = new RDProductVariantSpecification(keyValue[0], keyValue[1], productVariant);
                        variantSpecifications.add(variantSpecification);
                    }
                }
                return variantSpecifications;
            }
        }
        return null;
    }

    public List<String> getVariantFeatures(String value) {
        if (CommonUtils.isValidString(value)) {
            String[] values = value.split("\n");
            if (values.length > 0) {
                return new ArrayList<>(Arrays.asList(values));
            }
        }
        return null;
    }
    @GenericField
    @DocumentId
    public Long getId() {
        return super.getId();
    }
}