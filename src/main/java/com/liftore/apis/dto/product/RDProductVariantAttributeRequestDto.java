package com.liftore.apis.dto.product;

public class RDProductVariantAttributeRequestDto {
    private long id;
    private long attributeId;
    private long attributePropertyId;
    private String attributeValue;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getAttributeValue() {
        return attributeValue;
    }

    public void setAttributeValue(String attributeValue) {
        this.attributeValue = attributeValue;
    }

    public long getAttributeId() {
        return attributeId;
    }

    public void setAttributeId(long attributeId) {
        this.attributeId = attributeId;
    }

    public long getAttributePropertyId() {
        return attributePropertyId;
    }

    public void setAttributePropertyId(long attributePropertyId) {
        this.attributePropertyId = attributePropertyId;
    }
}
