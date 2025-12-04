package com.liftore.apis.dto.pagelayout;

import com.liftore.apis.enums.RDPage;

public class RDProductListCustomizationResponseDto {
    private Long id;
    private String keyName;
    private String productIds;
    private RDPage page;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getKeyName() {
        return keyName;
    }

    public void setKeyName(String keyName) {
        this.keyName = keyName;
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