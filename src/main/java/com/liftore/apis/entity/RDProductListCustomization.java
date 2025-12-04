package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.enums.RDPage;
import jakarta.persistence.*;

@Entity
@Table(name = "rdes_page_layout_customization")
public class RDProductListCustomization extends RDBaseEntity {

    @Column(nullable = false)
    private String keyName;

    @Column(nullable = false)
    private String partner;

    @Column(nullable = false)
    private String productIds;

    @Enumerated(EnumType.STRING)
    private RDPage page;

    public String getKeyName() {
        return keyName;
    }

    public void setKeyName(String keyName) {
        this.keyName = keyName;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public String getProductIds() {
        return productIds;
    }

    public void setProductIds(String productIds) {
        this.productIds = productIds;
    }

    public RDPage getPage() {
        return page;
    }

    public void setPage(RDPage page) {
        this.page = page;
    }
}