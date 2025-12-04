package com.liftore.apis.dto.brand;

import com.liftore.apis.dto.file.RDFileDto;

public class RDBrandResponseDto {
    private long id;
    private String name;
    private String tagline;
    private RDFileDto logo;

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

    public String getTagline() {
        return tagline;
    }

    public void setTagline(String tagline) {
        this.tagline = tagline;
    }

    public RDFileDto getLogo() {
        return logo;
    }

    public void setLogo(RDFileDto logo) {
        this.logo = logo;
    }
}
