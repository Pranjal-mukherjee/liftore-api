package com.liftore.apis.dto.attribute;

import com.liftore.apis.entity.RDAttributeProperty;
import java.util.List;

public class RDCategoryAttributeResponseDto {
    private long id;
    private String name;
    private String displayName;
    private List<RDAttributePropertyResponseDto> properties;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public List<RDAttributePropertyResponseDto> getProperties() {
        return properties;
    }

    public void setProperties(List<RDAttributePropertyResponseDto> properties) {
        this.properties = properties;
    }
}