package com.liftore.apis.dto.seller;

import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.enums.RDSellerType;

import java.util.List;

public class RDSellerDetailsResponseDto {
    private Long id;
    private List<RDFileDto> mainImage;
    private String productTitle;
    private Double price;
    private Double sellerPrice;
    private Long quantity;
    private String skuCode;
    private Long variantId;
    private Long productId;
    private Double mrp;
    private RDSellerType sellerType;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<RDFileDto> getMainImage() {
        return mainImage;
    }

    public void setMainImage(List<RDFileDto> mainImage) {
        this.mainImage = mainImage;
    }

    public String getProductTitle() {
        return productTitle;
    }

    public void setProductTitle(String productTitle) {
        this.productTitle = productTitle;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getSellerPrice() {
        return sellerPrice;
    }

    public void setSellerPrice(Double sellerPrice) {
        this.sellerPrice = sellerPrice;
    }

    public Long getQuantity() {
        return quantity;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }
    public Long getVariantId() {
        return variantId;
    }
    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }
    public Long getProductId() {
        return productId;
    }
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    public Double getMrp() {
        return mrp;
    }
    public void setMrp(Double mrp) {
        this.mrp = mrp;
    }

    public RDSellerType getSellerType() {
        return sellerType;
    }

    public void setSellerType(RDSellerType sellerType) {
        this.sellerType = sellerType;
    }
}
