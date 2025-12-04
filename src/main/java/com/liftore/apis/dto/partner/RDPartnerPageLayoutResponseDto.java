package com.liftore.apis.dto.partner;

import com.liftore.apis.enums.RDPage;
import com.liftore.apis.enums.RDSection;

public class RDPartnerPageLayoutResponseDto {
    private Long id;
    private RDPage page;
    private RDSection section;
    private String displayName;
    private String keyName;
    private String backgroundColor;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public void setKeyName(String keyName) {
        this.keyName = keyName;
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
}
