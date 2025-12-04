package com.liftore.apis.dto.category;

import com.liftore.apis.dto.attribute.RDAttributeResponseDto;

import java.util.List;

public class RDCategoryAttributesResponseDto {
    private long id;
    private String displayName;
    private String url;
    private List<RDAttributeResponseDto> attributes;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public List<RDAttributeResponseDto> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<RDAttributeResponseDto> attributes) {
        this.attributes = attributes;
    }
}
