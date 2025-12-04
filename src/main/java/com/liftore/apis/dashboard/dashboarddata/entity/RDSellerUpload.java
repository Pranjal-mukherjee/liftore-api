package com.liftore.apis.dashboard.dashboarddata.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.dashboard.dashboarddata.enums.RDSellerUploadStatus;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.entity.RDSeller;
import jakarta.persistence.*;

@Entity
@Table(name = "rdes_seller_product_upload")
public class RDSellerUpload extends RDBaseEntity {
    @ManyToOne
    @JoinColumn(name = "seller_id")
    private RDSeller seller;
    @Enumerated(EnumType.STRING)
    private RDSellerUploadStatus status;
    @Column(columnDefinition = "TEXT")
    private String notes;
    @OneToOne
    @JoinColumn(name = "file_id")
    private RDFile file;

    public RDSeller getSeller() {
        return seller;
    }

    public void setSeller(RDSeller seller) {
        this.seller = seller;
    }

    public RDSellerUploadStatus getStatus() {
        return status;
    }

    public void setStatus(RDSellerUploadStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public RDFile getFile() {
        return file;
    }

    public void setFile(RDFile file) {
        this.file = file;
    }
}
