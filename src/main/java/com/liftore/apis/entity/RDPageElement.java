package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.enums.RDSection;
import com.liftore.apis.enums.RDTheme;
import jakarta.persistence.*;

@Entity
@Table(name = "rdes_page_layout")
public class RDPageElement extends RDBaseEntity {

    private String partner;

    @Enumerated(EnumType.STRING)
    private RDTheme theme;
    @Enumerated(EnumType.STRING)
    private RDPage page;
    @Enumerated(EnumType.STRING)
    private RDSection section;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String content;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String otherInfo;

    private String keyName;

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public RDTheme getTheme() {
        return theme;
    }

    public void setTheme(RDTheme theme) {
        this.theme = theme;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getOtherInfo() {
        return otherInfo;
    }

    public void setOtherInfo(String otherInfo) {
        this.otherInfo = otherInfo;
    }

    public String getKeyName() {
        return keyName;
    }

    public void setKeyName(String keyName) {
        this.keyName = keyName;
    }
}
