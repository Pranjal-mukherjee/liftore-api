package com.liftore.apis.dto.filter;

import java.util.List;

public class RDFilterDataResponseDto {
    private String displayName;
    private String type;
    private String inputType;
    private List<RDFilterValueDto> values;

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getInputType() {
        return inputType;
    }

    public void setInputType(String inputType) {
        this.inputType = inputType;
    }

    public List<RDFilterValueDto> getValues() {
        return values;
    }

    public void setValues(List<RDFilterValueDto> values) {
        this.values = values;
    }
}
