package com.liftore.apis.dto.partnerproduct;

import com.liftore.apis.entity.RDProduct;

public class RDPartnerProductAISuggestionDto {
    private long partnerProductId;
    private RDProduct product;

    public RDPartnerProductAISuggestionDto() {
    }

    public RDPartnerProductAISuggestionDto(long partnerProductId, RDProduct product) {
        this.partnerProductId = partnerProductId;
        this.product = product;
    }

    public long getPartnerProductId() {
        return partnerProductId;
    }

    public void setPartnerProductId(long partnerProductId) {
        this.partnerProductId = partnerProductId;
    }

    public RDProduct getProduct() {
        return product;
    }

    public void setProduct(RDProduct product) {
        this.product = product;
    }
}
