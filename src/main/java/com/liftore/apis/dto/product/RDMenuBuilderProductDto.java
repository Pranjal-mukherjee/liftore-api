package com.liftore.apis.dto.product;

import com.liftore.apis.dto.category.RDCategoryInformationDto;
import org.springframework.data.domain.Page;

public class RDMenuBuilderProductDto {
    private Page<RDProductBasicInfoDto> productBasicInfos;
    private RDCategoryInformationDto categoryBasicData;

    public Page<RDProductBasicInfoDto> getProductBasicInfos() {
        return productBasicInfos;
    }

    public void setProductBasicInfos(Page<RDProductBasicInfoDto> productBasicInfos) {
        this.productBasicInfos = productBasicInfos;
    }

    public RDCategoryInformationDto getCategoryBasicData() {
        return categoryBasicData;
    }

    public void setCategoryBasicData(RDCategoryInformationDto categoryBasicData) {
        this.categoryBasicData = categoryBasicData;
    }
}
