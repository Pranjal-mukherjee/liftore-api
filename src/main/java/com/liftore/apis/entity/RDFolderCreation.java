package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "rdes_folder_creation")
public class RDFolderCreation extends RDBaseEntity {

    @Column(nullable = false)
    private String folderName;

    @Column(nullable = false)
    private String folderDescription;

    @Column(nullable = false)
    private Long parentId;

    public String getFolderName() {
        return folderName;
    }

    public void setFolderName(String folderName) {
        this.folderName = folderName;
    }

    public String getFolderDescription() {
        return folderDescription;
    }

    public void setFolderDescription(String folderDescription) {
        this.folderDescription = folderDescription;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
}