package com.liftore.apis.dto.brand;

public class RDBrandBasicDataDto {
    private long id;
    private String name;
    private String tagline;

    public RDBrandBasicDataDto(long id, String name, String tagline) {
        this.id = id;
        this.name = name;
        this.tagline = tagline;
    }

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
}