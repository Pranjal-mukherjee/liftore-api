package com.liftore.apis.dto.brand;

import com.liftore.apis.entity.RDFile;

public class RDProductBrandResponseDto {
    private Long id;
    private String name;
    private String tagline;
    private RDFile logo;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTagline() {
        return tagline;
    }

    public void setTagline(String tagline) {
        this.tagline = tagline;
    }

    public RDFile getLogo() {
        return logo;
    }

    public void setLogo(RDFile logo) {
        this.logo = logo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
