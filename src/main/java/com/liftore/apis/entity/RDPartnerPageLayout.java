package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.enums.RDSection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "rdes_partner_page_layout")
public class RDPartnerPageLayout extends RDBaseEntity {

    @Enumerated(EnumType.STRING)
    private RDPage page;

    @Enumerated(EnumType.STRING)
    private RDSection section;

    private String displayName;
    private String keyName;
    private String backgroundColor;

    public RDPage getPage() {
        return page;
    }

    public void setPage(RDPage page) {
        this.page = page;
    }

    public RDSection getSection() {
        return section;
    }

    public void setSection(RDSection section) {
        this.section = section;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getKeyName() {
        return keyName;
    }

    public void setKeyName(String key) {
        this.keyName = key;
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
}
