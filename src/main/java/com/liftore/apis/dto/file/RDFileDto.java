package com.liftore.apis.dto.file;

import com.liftore.apis.entity.RDFile;
import com.liftore.apis.enums.RDFileType;

public class RDFileDto {
    private String name;
    private String ext;
    private String url;
    private String prefix;
    private String displayName;
    private RDFileType fileType;
    private String width;
    private String height;
    public RDFileDto() {
    }

    public RDFileDto(String name, String ext, String url, String prefix) {
        this.name = name;
        this.ext = ext;
        this.url = url;
        this.prefix = prefix;
    }
    public RDFileDto(RDFile file){
        this.name = file.getName();
        this.ext = file.getExt();
        this.url = file.getUrl();
        this.prefix = file.getPrefix();
        this.displayName = file.getDisplayName();
        this.fileType = file.getFileType();
        this.width = file.getWidth();
        this.height = file.getHeight();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExt() {
        return ext;
    }

    public void setExt(String ext) {
        this.ext = ext;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public RDFileType getFileType() {
        return fileType;
    }

    public void setFileType(RDFileType fileType) {
        this.fileType = fileType;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getWidth() {
        return width;
    }

    public void setWidth(String width) {
        this.width = width;
    }

    public String getHeight() {
        return height;
    }

    public void setHeight(String height) {
        this.height = height;
    }
}
