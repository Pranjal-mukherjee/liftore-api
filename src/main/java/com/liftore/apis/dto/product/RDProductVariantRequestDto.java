package com.liftore.apis.dto.product;

import com.liftore.apis.dto.variant.RDProductVariantSpecificationRequestDto;

import java.util.List;
import java.util.Set;

public class RDProductVariantRequestDto {
    private Long variantId;
    private List<RDProductVariantAttributeRequestDto> productVariantAttributes;
    private String title;
    private String description;
    private String smallDescription;
    private Double discountPercentage = 0.0;
    private double mrp;
    private double price;
    private String mainImage;
    private String productImages;
    private Set<Long> sellers;
    private Double shippingWeight;
    private Integer packageLength;
    private Integer packageHeight;
    private Integer packageBreadth;
    private String ageGroup; // move to key specifications
    private Double sellerPrice;
    private int quantity;

    private RDProductDetailsRequestDto productDetails;
    private List<RDProductVariantSpecificationRequestDto> variantSpecifications;
    private List<String> variantFeatures;

    public Double getSellerPrice() {
        return sellerPrice;
    }

    public void setSellerPrice(Double sellerPrice) {
        this.sellerPrice = sellerPrice;
    }

    public List<RDProductVariantAttributeRequestDto> getProductVariantAttributes() {
        return productVariantAttributes;
    }

    public void setProductVariantAttribute(List<RDProductVariantAttributeRequestDto> productVariantAttributes) {
        this.productVariantAttributes = productVariantAttributes;
    }

    public String getSmallDescription() {
        return smallDescription;
    }

    public void setSmallDescription(String smallDescription) {
        this.smallDescription = smallDescription;
    }

    public Double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(Double discountPercentage) {
        this.discountPercentage = discountPercentage;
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

    public String getMainImage() {
        return mainImage;
    }

    public void setMainImage(String mainImage) {
        this.mainImage = mainImage;
    }

    public String getProductImages() {
        return productImages;
    }

    public void setProductImages(String productImages) {
        this.productImages = productImages;
    }

    public void setProductVariantAttributes(List<RDProductVariantAttributeRequestDto> productVariantAttributes) {
        this.productVariantAttributes = productVariantAttributes;
    }

    public Set<Long> getSellers() {
        return sellers;
    }

    public void setSellers(Set<Long> sellers) {
        this.sellers = sellers;
    }

    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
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

    public double getMrp() {
        return mrp;
    }

    public void setMrp(double mrp) {
        this.mrp = mrp;
    }

    public List<RDProductVariantSpecificationRequestDto> getVariantSpecifications() {
        return variantSpecifications;
    }

    public void setVariantSpecifications(List<RDProductVariantSpecificationRequestDto> variantSpecifications) {
        this.variantSpecifications = variantSpecifications;
    }

    public List<String> getVariantFeatures() {
        return variantFeatures;
    }

    public void setVariantFeatures(List<String> variantFeatures) {
        this.variantFeatures = variantFeatures;
    }

    public RDProductDetailsRequestDto getProductDetails() {
        return productDetails;
    }

    public void setProductDetails(RDProductDetailsRequestDto productDetails) {
        this.productDetails = productDetails;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}