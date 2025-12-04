package com.liftore.apis.dashboard.dashboarddata.dto;

import com.liftore.apis.dashboard.dashboarddata.enums.RDSellerUploadStatus;
import com.liftore.apis.dto.file.RDFileDto;

import java.time.Instant;

public class RDSellerUploadResponseDto {
    private Long id;
    private RDSellerUploadStatus status;
    private RDFileDto file;
    private Instant createdAt;

    public RDSellerUploadStatus getStatus() {
        return status;
    }

    public void setStatus(RDSellerUploadStatus status) {
        this.status = status;
    }

    public RDFileDto getFile() {
        return file;
    }

    public void setFile(RDFileDto file) {
        this.file = file;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
