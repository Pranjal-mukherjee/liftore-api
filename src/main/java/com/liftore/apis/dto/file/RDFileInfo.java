package com.liftore.apis.dto.file;

public class RDFileInfo {
    private String fullName;
    private String name;
    private String extension;
    private String width;
    private String height;
    private float compressionQuality;

    public RDFileInfo() {
    }

    public RDFileInfo(String fullName, String name, String extension, String width, String height, float compressionQuality) {
        this.fullName = fullName;
        this.name = name;
        this.extension = extension;
        this.width = width;
        this.height = height;
        this.compressionQuality = compressionQuality;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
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

    public float getCompressionQuality() {
        return compressionQuality;
    }

    public void setCompressionQuality(float compressionQuality) {
        this.compressionQuality = compressionQuality;
    }
}
