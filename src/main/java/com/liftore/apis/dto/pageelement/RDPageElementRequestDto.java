package com.liftore.apis.dto.pageelement;

import com.liftore.apis.enums.RDPage;
import com.liftore.apis.enums.RDSection;
import com.liftore.apis.enums.RDTheme;
import jakarta.validation.constraints.NotNull;

public class RDPageElementRequestDto {

    @NotNull(message = "Theme is mandatory")
    private RDTheme theme;
    @NotNull(message = "Page is mandatory")
    private RDPage page;
    @NotNull(message = "Section is mandatory")
    private RDSection section;
    private String content;
    private String otherInfo;
    private String keyName;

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
