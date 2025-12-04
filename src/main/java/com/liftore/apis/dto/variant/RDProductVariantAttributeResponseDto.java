package com.liftore.apis.dto.variant;


import com.liftore.apis.dto.attribute.RDAttributePropertyResponseDto;
import com.liftore.apis.dto.attribute.RDAttributeResponseDto;

import java.util.List;

public class RDProductVariantAttributeResponseDto {
    private List<RDAttributeResponseDto> attributes;
    private List<RDAttributePropertyResponseDto> attributeProperties;

    public List<RDAttributeResponseDto> getAttributes() {
        return attributes;
    }
    private String attributeValue;

    public void setAttributes(List<RDAttributeResponseDto> attributes) {
        this.attributes = attributes;
    }

    public List<RDAttributePropertyResponseDto> getAttributeProperties() {
        return attributeProperties;
    }

    public void setAttributeProperties(List<RDAttributePropertyResponseDto> attributeProperties) {
        this.attributeProperties = attributeProperties;
    }

    public String getAttributeValue() {
        return attributeValue;
    }

    public void setAttributeValue(String attributeValue) {
        this.attributeValue = attributeValue;
    }
}
