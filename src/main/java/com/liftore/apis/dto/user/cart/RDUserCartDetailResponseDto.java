package com.liftore.apis.dto.user.cart;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dto.variant.RDProductVariantResponseDto;

import java.util.List;
import java.util.UUID;

public class RDUserCartDetailResponseDto {
    private List<RDProductVariantResponseDto> productVariants;
    private Double totalProductPrice;
    private Double couponDiscount;
    private Double shippingCost;
    private Double overallPrice;
    private boolean isServiceAvailable;

    public List<RDProductVariantResponseDto> getProductVariants() {
        return productVariants;
    }

    public void setProductVariants(List<RDProductVariantResponseDto> productVariants) {
        this.productVariants = productVariants;
    }

    public Double getTotalProductPrice() {
        return totalProductPrice;
    }

    public void setTotalProductPrice(Double totalProductPrice) {
        this.totalProductPrice = CommonUtils.roundDecimals(totalProductPrice);
    }

    public Double getCouponDiscount() {
        return couponDiscount;
    }

    public void setCouponDiscount(Double couponDiscount) {
        this.couponDiscount = CommonUtils.roundDecimals(couponDiscount);
    }

    public Double getShippingCost() {
        return shippingCost;
    }

    public void setShippingCost(Double shippingCost) {
        this.shippingCost = CommonUtils.roundDecimals(shippingCost);
    }

    public Double getOverallPrice() {
        return overallPrice;
    }

    public void setOverallPrice(Double overallPrice) {
        this.overallPrice = CommonUtils.roundDecimals(overallPrice);
    }

    public boolean isServiceAvailable() {
        return isServiceAvailable;
    }

    public void setServiceAvailable(boolean serviceAvailable) {
        isServiceAvailable = serviceAvailable;
    }
}