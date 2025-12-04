package com.liftore.apis.dto.partner;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class RDPartnerCreationProductRequestDto {
    @NotEmpty(message = "Seller ids are required")
    @NotNull(message = "Seller ids are required")
    private List<Long> sellerIds;

    @NotEmpty(message = "Category ids are required")
    @NotNull(message = "Category ids are required")
    private List<Long> categoryIds;

    public List<Long> getSellerIds() {
        return sellerIds;
    }

    public void setSellerIds(List<Long> sellerIds) {
        this.sellerIds = sellerIds;
    }

    public List<Long> getCategoryIds() {
        return categoryIds;
    }

    public void setCategoryIds(List<Long> categoryIds) {
        this.categoryIds = categoryIds;
    }
}