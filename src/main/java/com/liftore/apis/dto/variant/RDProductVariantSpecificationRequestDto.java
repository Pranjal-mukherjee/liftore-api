package com.liftore.apis.dto.variant;

public class RDProductVariantSpecificationRequestDto {
    private String variantKey;
    private String variantValue;
    private Long variantSpecId;

    public Long getVariantSpecId() {
        return variantSpecId;
    }

    public void setVariantSpecId(Long variantSpecId) {
        this.variantSpecId = variantSpecId;
    }

    public String getVariantKey() {
        return variantKey;
    }

    public void setVariantKey(String variantKey) {
        this.variantKey = variantKey;
    }

    public String getVariantValue() {
        return variantValue;
    }

    public void setVariantValue(String variantValue) {
        this.variantValue = variantValue;
    }
}