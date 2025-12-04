package com.liftore.apis.dto.product;

import com.liftore.apis.entity.RDProductVariant;

public class RDGoogleProductVariantFeedDto {
    private RDProductVariant productVariant;
    private String partnerName;

    public RDGoogleProductVariantFeedDto() {

    }

    public RDGoogleProductVariantFeedDto(RDProductVariant productVariant, String partnerName) {
        this.productVariant = productVariant;
        this.partnerName = partnerName;
    }

    public RDProductVariant getProductVariant() {
        return productVariant;
    }

    public void setProductVariant(RDProductVariant productVariant) {
        this.productVariant = productVariant;
    }

    public String getPartnerName() {
        return partnerName;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }
}
