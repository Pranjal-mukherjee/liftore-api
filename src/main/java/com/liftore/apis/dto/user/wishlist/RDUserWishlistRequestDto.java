package com.liftore.apis.dto.user.wishlist;

import jakarta.validation.constraints.NotNull;

public class RDUserWishlistRequestDto {
    @NotNull(message = "Product id is mandatory")
    private Long productId;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }
}
