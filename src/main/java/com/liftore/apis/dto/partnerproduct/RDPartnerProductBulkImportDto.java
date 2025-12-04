package com.liftore.apis.dto.partnerproduct;

import com.liftore.apis.enums.RDImportType;

import java.util.List;

public class RDPartnerProductBulkImportDto {
    private List<Long> products;
    private List<Long> partners;
    private RDImportType type;
    public List<Long> getProducts() {
        return products;
    }
    public void setProducts(List<Long> products) {
        this.products = products;
    }
    public List<Long> getPartners() {
        return partners;
    }
    public void setPartners(List<Long> partners) {
        this.partners = partners;
    }

    public RDImportType getType() {
        return type;
    }

    public void setType(RDImportType type) {
        this.type = type;
    }
}
