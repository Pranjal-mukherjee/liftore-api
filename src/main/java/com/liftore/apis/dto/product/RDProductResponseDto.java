package com.liftore.apis.dto.product;

import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.brand.RDProductBrandResponseDto;
import com.liftore.apis.dto.category.RDCategoryResponseDto;
import com.liftore.apis.dto.variant.RDProductVariantResponseDto;
import com.liftore.apis.enums.RDGender;

import java.util.List;
import java.util.UUID;

public class RDProductResponseDto {
    private long id;
    private UUID productCode;
    private String title;
    private String description;
    private String smallDescription;
    private List<RDProductBrandResponseDto> brand;
    private RDCategoryResponseDto mainCategory;
    private List<RDProductVariantResponseDto> variants;
    private List<RDCategoryResponseDto> categories;
    private boolean isRefurbished;
    private String refurbishedInformation;
    private boolean exchangeAvailable;
    private boolean returnAvailable;
    private String otherInformation;
    private String productTags;
    private String state;
    private RDFileDto mainImage;
    private RDGender gender;
    private String returnCondition;
    private Double gst;
    private Double overallRating;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public List<RDProductBrandResponseDto> getBrand() {
        return brand;
    }

    public void setBrand(List<RDProductBrandResponseDto> brand) {
        this.brand = brand;
    }

    public RDCategoryResponseDto getMainCategory() {
        return mainCategory;
    }

    public void setMainCategory(RDCategoryResponseDto mainCategory) {
        this.mainCategory = mainCategory;
    }

    public List<RDProductVariantResponseDto> getVariants() {
        return variants;
    }

    public void setVariants(List<RDProductVariantResponseDto> variants) {
        this.variants = variants;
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

    public RDFileDto getMainImage() {
        return mainImage;
    }

    public void setMainImage(RDFileDto mainImage) {
        this.mainImage = mainImage;
    }

    public List<RDCategoryResponseDto> getCategories() {
        return categories;
    }

    public void setCategories(List<RDCategoryResponseDto> categories) {
        this.categories = categories;
    }

    public RDGender getGender() {
        return gender;
    }

    public void setGender(RDGender gender) {
        this.gender = gender;
    }

    public String getReturnCondition() {
        return returnCondition;
    }

    public void setReturnCondition(String returnCondition) {
        this.returnCondition = returnCondition;
    }

    public Double getGst() {
        return gst;
    }

    public void setGst(Double gst) {
        this.gst = gst;
    }

    public Double getOverallRating() {
        return overallRating;
    }

    public void setOverallRating(Double overallRating) {
        this.overallRating = overallRating;
    }

    public String getSmallDescription() {
        return smallDescription;
    }

    public void setSmallDescription(String smallDescription) {
        this.smallDescription = smallDescription;
    }
}
