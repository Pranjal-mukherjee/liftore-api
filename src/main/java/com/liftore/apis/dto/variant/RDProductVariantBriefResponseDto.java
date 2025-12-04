package com.liftore.apis.dto.variant;

import java.util.List;

public class RDProductVariantBriefResponseDto {
    private Long id;
    private String title;
    private Double price;
    private List<RDProductVariantAttributeResponseDto> productVariantAttributes;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public List<RDProductVariantAttributeResponseDto> getProductVariantAttributes() {
        return productVariantAttributes;
    }

    public void setProductVariantAttributes(List<RDProductVariantAttributeResponseDto> productVariantAttributes) {
        this.productVariantAttributes = productVariantAttributes;
    }
}
