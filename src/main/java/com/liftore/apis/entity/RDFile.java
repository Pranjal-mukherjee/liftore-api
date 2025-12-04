package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.enums.RDFileType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.Where;

@Entity
@Table(name = "rdes_file")
@SQLRestriction("visibility = true")
public class RDFile extends RDBaseEntity {
    private String name;
    private String width;
    private String height;
    private String ext;
    private String serverLocation;
    private String url;
    private String prefix;
    private String displayName;
    @Enumerated(EnumType.STRING)
    private RDFileType fileType;

    public RDFile() {
    }

    public RDFile(String name, String width, String height, String ext,
                  String serverLocation, String url) {
        this(name, width, height, ext, serverLocation, url, "/images");
    }

    public RDFile(String name, String width, String height, String ext,
                  String serverLocation, String url, String prefix) {
        this.name = name;
        this.width = width;
        this.height = height;
        this.ext = ext;
        this.serverLocation = serverLocation;
        this.url = url;
        this.prefix = prefix;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public String getExt() {
        return ext;
    }

    public void setExt(String ext) {
        this.ext = ext;
    }

    public String getServerLocation() {
        return serverLocation;
    }

    public void setServerLocation(String serverLocation) {
        this.serverLocation = serverLocation;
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
}