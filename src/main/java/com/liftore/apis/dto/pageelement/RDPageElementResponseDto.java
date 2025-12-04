package com.liftore.apis.dto.pageelement;

import com.liftore.apis.enums.RDPage;
import com.liftore.apis.enums.RDSection;
import com.liftore.apis.enums.RDTheme;

public class RDPageElementResponseDto {

    private Long id;
    private String partner;
    private RDTheme theme;
    private RDPage page;
    private RDSection section;
    private String content;
    private String otherInfo;
    private String keyName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
