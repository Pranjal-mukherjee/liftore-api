package com.liftore.apis.dto.category;

public class RDCategoryBasicDataDto {
    private Long id;
    private String displayName;
    private String url;

    public RDCategoryBasicDataDto() {
    }

    public RDCategoryBasicDataDto(Long id, String displayName, String url) {
        this.id = id;
        this.displayName = displayName;
        this.url = url;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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
}