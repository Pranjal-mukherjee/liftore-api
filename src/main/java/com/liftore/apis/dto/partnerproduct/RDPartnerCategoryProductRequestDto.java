package com.liftore.apis.dto.partnerproduct;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class RDPartnerCategoryProductRequestDto {

    private Long partnerCategoryId;
    @NotEmpty(message = "Please select a partner")
    private long partnerId;
    @Size(min = 1, message = "Please select at-least one category")
    private Set<Long> categoryIds;

    public Long getPartnerCategoryId() {
        return partnerCategoryId;
    }

    public void setPartnerCategoryId(Long partnerCategoryId) {
        this.partnerCategoryId = partnerCategoryId;
    }

    public long getPartnerId() {
        return partnerId;
    }

    public void setPartnerId(long partnerId) {
        this.partnerId = partnerId;
    }

    public Set<Long> getCategoryIds() {
        return categoryIds;
    }

    public void setCategoryIds(Set<Long> categoryIds) {
        this.categoryIds = categoryIds;
    }
}