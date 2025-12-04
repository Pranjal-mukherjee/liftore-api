package com.liftore.apis.dto.variant;

import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.product.RDProductSellerResponseDto;
import jakarta.persistence.Column;

import java.util.List;
import java.util.UUID;

public class RDProductVariantResponseDto {
    private Long cartId;
    private Long id;
    private String title;
    private String description;
    private double mrp;
    private Double price;
    private double discountPercentage;
    private List<RDFileDto> mainImage;
    private List<RDFileDto> productImages;
    private List<RDProductVariantAttributeResponseDto> productVariantAttributes;
    private List<RDProductSellerResponseDto> sellers;
    private Integer selectedQuantity;
    private Long productId;
    private UUID productCode;
    private List<RDProductVariantSpecificationResponseDto> variantSpecifications;
    private List<String> variantFeatures;
    private Long stockQuantity;
    private Double shippingWeight;
    private Integer packageLength;
    private Integer packageHeight;
    private Integer packageBreadth;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Double getPrice() {
        return price;
    }


    public void setPrice(Double price) {
        this.price = price;
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public List<RDFileDto> getMainImage() {
        return mainImage;
    }

    public void setMainImage(List<RDFileDto> mainImage) {
        this.mainImage = mainImage;
    }

    public List<RDFileDto> getProductImages() {
        return productImages;
    }

    public void setProductImages(List<RDFileDto> productImages) {
        this.productImages = productImages;
    }

    public List<RDProductVariantAttributeResponseDto> getProductVariantAttributes() {
        return productVariantAttributes;
    }

    public void setProductVariantAttributes(List<RDProductVariantAttributeResponseDto> productVariantAttributes) {
        this.productVariantAttributes = productVariantAttributes;
    }

    public List<RDProductSellerResponseDto> getSellers() {
        return sellers;
    }

    public void setSellers(List<RDProductSellerResponseDto> sellers) {
        this.sellers = sellers;
    }

    public Integer getSelectedQuantity() {
        return selectedQuantity;
    }

    public void setSelectedQuantity(Integer selectedQuantity) {
        this.selectedQuantity = selectedQuantity;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getCartId() {
        return cartId;
    }

    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    public UUID getProductCode() {
        return productCode;
    }

    public void setProductCode(UUID productCode) {
        this.productCode = productCode;
    }

    public double getMrp() {
        return mrp;
    }

    public void setMrp(double mrp) {
        this.mrp = mrp;
    }

    public List<RDProductVariantSpecificationResponseDto> getVariantSpecifications() {
        return variantSpecifications;
    }

    public void setVariantSpecifications(List<RDProductVariantSpecificationResponseDto> variantSpecifications) {
        this.variantSpecifications = variantSpecifications;
    }

    public List<String> getVariantFeatures() {
        return variantFeatures;
    }

    public void setVariantFeatures(List<String> variantFeatures) {
        this.variantFeatures = variantFeatures;
    }

    public Long getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Long stockQuantity) {
        this.stockQuantity = stockQuantity;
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
}