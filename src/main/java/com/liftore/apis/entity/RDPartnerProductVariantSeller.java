package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.enums.RDGender;
import jakarta.persistence.*;

@Entity
@Table(name = "rdes_partner_product_variant_seller")
public class RDPartnerProductVariantSeller extends RDBaseEntity {

    private Long productId;
    private Long variantId;
    private Double price;
    private Double mrp;
    private Double sellerPriceAmount;
    private boolean isGSTIncluded;
    private Double discountPercentage;
    private int quantity;
    private Long sellerId;
    private String partner;
    private Long attributeColorId;
    private Long attributeSizeId;
    private String attributeColorName;
    private String attributeSizeName;
    private String attributeValue;
    private Long originalCategoryId;
    @Column(columnDefinition = "TEXT")
    private String searchKeyword;
    @Enumerated(EnumType.STRING)
    private RDGender gender;

    public RDPartnerProductVariantSeller() {
    }

    public RDPartnerProductVariantSeller(Long productId, Long variantId, Double price, Double sellerPriceAmount,
                                         boolean isGSTIncluded, Double discountPercentage, int quantity,
                                         Long sellerId, String partner, Long attributeColorId, Long attributeSizeId,
                                         String attributeValue, String searchKeyword) {
        this.productId = productId;
        this.variantId = variantId;
        this.price = price;
        this.sellerPriceAmount = sellerPriceAmount;
        this.isGSTIncluded = isGSTIncluded;
        this.discountPercentage = discountPercentage;
        this.quantity = quantity;
        this.sellerId = sellerId;
        this.partner = partner;
        this.attributeColorId = attributeColorId;
        this.attributeSizeId = attributeSizeId;
        this.attributeValue = attributeValue;
        this.searchKeyword = searchKeyword;
    }

    public RDGender getGender() {
        return gender;
    }

    public void setGender(RDGender gender) {
        this.gender = gender;
    }

    public String getAttributeColorName() {
        return attributeColorName;
    }

    public void setAttributeColorName(String attributeColorName) {
        this.attributeColorName = attributeColorName;
    }

    public String getAttributeSizeName() {
        return attributeSizeName;
    }

    public void setAttributeSizeName(String attributeSizeName) {
        this.attributeSizeName = attributeSizeName;
    }

    public Long getOriginalCategoryId() {
        return originalCategoryId;
    }

    public void setOriginalCategoryId(Long originalCategoryId) {
        this.originalCategoryId = originalCategoryId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(Double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public Long getAttributeColorId() {
        return attributeColorId;
    }

    public void setAttributeColorId(Long attributeColorId) {
        this.attributeColorId = attributeColorId;
    }

    public Long getAttributeSizeId() {
        return attributeSizeId;
    }

    public void setAttributeSizeId(Long attributeSizeId) {
        this.attributeSizeId = attributeSizeId;
    }

    public String getAttributeValue() {
        return attributeValue;
    }

    public void setAttributeValue(String attributeValue) {
        this.attributeValue = attributeValue;
    }

    public String getSearchKeyword() {
        return searchKeyword;
    }

    public void setSearchKeyword(String searchKeyword) {
        this.searchKeyword = searchKeyword;
    }

    public Double getSellerPriceAmount() {
        return sellerPriceAmount;
    }

    public void setSellerPriceAmount(Double sellerPriceAmount) {
        this.sellerPriceAmount = sellerPriceAmount;
    }

    public boolean isGSTIncluded() {
        return isGSTIncluded;
    }

    public void setGSTIncluded(boolean GSTIncluded) {
        isGSTIncluded = GSTIncluded;
    }

    public Double getMrp() {
        return mrp;
    }

    public void setMrp(Double mrp) {
        this.mrp = mrp;
    }
}
