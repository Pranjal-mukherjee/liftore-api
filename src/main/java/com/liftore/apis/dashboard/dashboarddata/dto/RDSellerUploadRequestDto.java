package com.liftore.apis.dashboard.dashboarddata.dto;

import com.liftore.apis.dashboard.dashboarddata.enums.RDSellerUploadStatus;

public class RDSellerUploadRequestDto {
    private String notes;
    private RDSellerUploadStatus status;

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
    public RDSellerUploadStatus getStatus() {
        return status;
    }
    public void setStatus(RDSellerUploadStatus status) {
        this.status = status;
    }
}
