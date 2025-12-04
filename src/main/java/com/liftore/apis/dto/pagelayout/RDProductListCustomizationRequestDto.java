package com.liftore.apis.dto.pagelayout;


import com.liftore.apis.enums.RDPage;
import jakarta.validation.constraints.NotBlank;

public class RDProductListCustomizationRequestDto {
    @NotBlank(message = "Key name can not be blank")
    private String keyName;
    @NotBlank(message = "Product Ids can not be blank")
    private String productIds;

    @NotBlank(message = "Page can not be blank")
    private RDPage page;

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