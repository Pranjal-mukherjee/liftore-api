package com.liftore.apis.dto.user.wishlist;

import com.liftore.apis.dto.product.RDProductBasicInfoDto;

public class RDUserWishlistResponseDetailDto {
    private Long id;
    private RDProductBasicInfoDto productBasicInfoDto;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RDProductBasicInfoDto getProductBasicInfoDto() {
        return productBasicInfoDto;
    }

    public void setProductBasicInfoDto(RDProductBasicInfoDto productBasicInfoDto) {
        this.productBasicInfoDto = productBasicInfoDto;
    }
}
