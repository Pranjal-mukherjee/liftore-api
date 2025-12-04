package com.liftore.apis.dto.product;

import com.liftore.apis.dto.category.RDCategoryBasicDataDto;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.seller.RDSellerResponseDto;

public class RDPartnerCreationProductResponseDto {

    private Long productId;
    private String title;
    private String smallDescription;
    private RDCategoryBasicDataDto category;
    private RDFileDto mainImage;
    private RDSellerResponseDto seller;


    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSmallDescription() {
        return smallDescription;
    }

    public void setSmallDescription(String smallDescription) {
        this.smallDescription = smallDescription;
    }

    public RDCategoryBasicDataDto getCategory() {
        return category;
    }

    public void setCategory(RDCategoryBasicDataDto category) {
        this.category = category;
    }

    public RDFileDto getMainImage() {
        return mainImage;
    }

    public RDSellerResponseDto getSeller() {
        return seller;
    }

    public void setSeller(RDSellerResponseDto seller) {
        this.seller = seller;
    }

    public void setMainImage(RDFileDto mainImage) {
        this.mainImage = mainImage;
    }

}
