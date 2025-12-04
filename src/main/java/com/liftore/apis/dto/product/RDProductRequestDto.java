package com.liftore.apis.dto.product;

import com.liftore.apis.enums.RDGender;

import java.util.List;

public class RDProductRequestDto {
    public RDGender gender;
    private String title;
    private String description;
    private String smallDescription;
    private Long categoryId;
    private Long brandId;
    private boolean isExchangeAvailable;
    private boolean isReturnAvailable;
    private String returnCondition;
    private String exchangeCondition;
    private String otherInformation;
    private String productTags;
    private String state;
    private boolean isRefurbished;
    private String refurbishedInformation;
    private String mainImage;
    private Double gst;
    private List<RDProductVariantRequestDto> productVariants;

    public String getSmallDescription() {
        return smallDescription;
    }

    public void setSmallDescription(String smallDescription) {
        this.smallDescription = smallDescription;
    }

    public RDGender getGender() {
        return gender;
    }

    public void setGender(RDGender gender) {
        this.gender = gender;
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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }

    public boolean isExchangeAvailable() {
        return isExchangeAvailable;
    }

    public void setExchangeAvailable(boolean exchangeAvailable) {
        isExchangeAvailable = exchangeAvailable;
    }

    public boolean isReturnAvailable() {
        return isReturnAvailable;
    }

    public void setReturnAvailable(boolean returnAvailable) {
        isReturnAvailable = returnAvailable;
    }

    public List<RDProductVariantRequestDto> getProductVariants() {
        return productVariants;
    }

    public void setProductVariants(List<RDProductVariantRequestDto> productVariants) {
        this.productVariants = productVariants;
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

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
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

    public String getMainImage() {
        return mainImage;
    }

    public void setMainImage(String mainImage) {
        this.mainImage = mainImage;
    }

    public Double getGst() {
        return gst;
    }

    public void setGst(Double gst) {
        this.gst = gst;
    }

    public String getReturnCondition() {
        return returnCondition;
    }

    public void setReturnCondition(String returnCondition) {
        this.returnCondition = returnCondition;
    }

    public String getExchangeCondition() {
        return exchangeCondition;
    }

    public void setExchangeCondition(String exchangeCondition) {
        this.exchangeCondition = exchangeCondition;
    }
}
