package com.liftore.apis.dataimport;

import com.liftore.apis.enums.RDGender;
import org.json.JSONArray;

public class RDProductImportDto {

    private String productTitle;
    private String size;
    private String color;
    private String variantTitle;
    private String skuCode;
    private String description;
    private String features;
    private Double productWeight;
    private Double shippingWeight;
    private String brand;
    private String categoryName;
    private String categoryDisplayName;
    private String subCategoryName;
    private String subCategoryDisplayName;
    private String ageGroup;
    private RDGender gender;
    private String returnStatement;
    private Integer quantity;
    private Double gst;
    private String shippingTime;
    private String warranty;
    private String material;
    private Double finalPrice;
    private Integer packageLength;
    private Integer packageBreadth;
    private Integer packageHeight;
    private String imageURL;
    private String videoLink;
    private String smallDescription;
    private Boolean isReturnAvailable;
    private Boolean isExchangeAvailable;
    private String exchangeStatement;
    private String keySearchTerms;
    private double mrp;
    private double sellerPrice;
    private JSONArray ratingArray;

    public String getProductTitle() {
        return productTitle;
    }

    public void setProductTitle(String productTitle) {
        this.productTitle = productTitle;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getVariantTitle() {
        return variantTitle;
    }

    public void setVariantTitle(String variantTitle) {
        this.variantTitle = variantTitle;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFeatures() {
        return features;
    }

    public void setFeatures(String features) {
        this.features = features;
    }

    public Double getProductWeight() {
        return productWeight;
    }

    public void setProductWeight(Double productWeight) {
        this.productWeight = productWeight;
    }

    public Double getShippingWeight() {
        return shippingWeight;
    }

    public void setShippingWeight(Double shippingWeight) {
        this.shippingWeight = shippingWeight;
    }


    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getAgeGroup() {
        return ageGroup;
    }

    public void setAgeGroup(String ageGroup) {
        this.ageGroup = ageGroup;
    }

    public RDGender getGender() {
        return gender;
    }

    public void setGender(RDGender gender) {
        this.gender = gender;
    }

    public String getReturnStatement() {
        return returnStatement;
    }

    public void setReturnStatement(String returnStatement) {
        this.returnStatement = returnStatement;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getGst() {
        return gst;
    }

    public void setGst(Double gst) {
        this.gst = gst;
    }

    public String getShippingTime() {
        return shippingTime;
    }

    public void setShippingTime(String shippingTime) {
        this.shippingTime = shippingTime;
    }

    public String getWarranty() {
        return warranty;
    }

    public void setWarranty(String warranty) {
        this.warranty = warranty;
    }


    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public Double getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(Double finalPrice) {
        this.finalPrice = finalPrice;
    }

    public Integer getPackageLength() {
        return packageLength;
    }

    public void setPackageLength(Integer packageLength) {
        this.packageLength = packageLength;
    }

    public Integer getPackageBreadth() {
        return packageBreadth;
    }

    public void setPackageBreadth(Integer packageBreadth) {
        this.packageBreadth = packageBreadth;
    }

    public Integer getPackageHeight() {
        return packageHeight;
    }

    public void setPackageHeight(Integer packageHeight) {
        this.packageHeight = packageHeight;
    }

    public String getImageURL() {
        return imageURL;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = imageURL;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryDisplayName() {
        return categoryDisplayName;
    }

    public void setCategoryDisplayName(String categoryDisplayName) {
        this.categoryDisplayName = categoryDisplayName;
    }

    public String getSubCategoryName() {
        return subCategoryName;
    }

    public void setSubCategoryName(String subCategoryName) {
        this.subCategoryName = subCategoryName;
    }

    public String getSubCategoryDisplayName() {
        return subCategoryDisplayName;
    }

    public void setSubCategoryDisplayName(String subCategoryDisplayName) {
        this.subCategoryDisplayName = subCategoryDisplayName;
    }

    public String getVideoLink() {
        return videoLink;
    }

    public void setVideoLink(String videoLink) {
        this.videoLink = videoLink;
    }

    public String getSmallDescription() {
        return smallDescription;
    }

    public void setSmallDescription(String smallDescription) {
        this.smallDescription = smallDescription;
    }

    public Boolean getReturnAvailable() {
        return isReturnAvailable;
    }

    public void setReturnAvailable(Boolean returnAvailable) {
        isReturnAvailable = returnAvailable;
    }

    public Boolean getExchangeAvailable() {
        return isExchangeAvailable;
    }

    public void setExchangeAvailable(Boolean exchangeAvailable) {
        isExchangeAvailable = exchangeAvailable;
    }

    public String getExchangeStatement() {
        return exchangeStatement;
    }

    public void setExchangeStatement(String exchangeStatement) {
        this.exchangeStatement = exchangeStatement;
    }

    public String getKeySearchTerms() {
        return keySearchTerms;
    }

    public void setKeySearchTerms(String keySearchTerms) {
        this.keySearchTerms = keySearchTerms;
    }

    public double getMrp() {
        return mrp;
    }

    public void setMrp(double mrp) {
        this.mrp = mrp;
    }

    public double getSellerPrice() {
        return sellerPrice;
    }

    public void setSellerPrice(double sellerPrice) {
        this.sellerPrice = sellerPrice;
    }

    public JSONArray getRatingArray() {
        return ratingArray;
    }

    public void setRatingArray(JSONArray ratingArray) {
        this.ratingArray = ratingArray;
    }
}
