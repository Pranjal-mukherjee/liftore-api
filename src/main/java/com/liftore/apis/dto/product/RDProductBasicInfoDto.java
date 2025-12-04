package com.liftore.apis.dto.product;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.payment.order.RDOrderReverseActionResponseDto;

import java.util.UUID;

public class RDProductBasicInfoDto {
    private Long id;
    private Long productId;
    private UUID productCode;
    private String title;
    private RDFileDto mainImage;
    private Double overallRating;
    private Double price;
    private Double mrp;
    private String trackingId;
    private String trackingUrl;
    private RDProductStatus shipmentItemStatus;
    private RDOrderReverseActionResponseDto orderReverseAction;
    private long quantity;
    private boolean isReturnAvailable;
    private boolean isExchangeAvailable;
    private String shipmentId;
    private String categoryName;
    private String brandName;
    private Long variantId;

    public RDProductBasicInfoDto() {
    }

    public RDProductBasicInfoDto(Long id, UUID productCode, String title, RDFileDto mainImage,
                                 Double overallRating, Double price, Double mrp, String categoryName, String brandName) {
        this.id = id;
        this.productCode = productCode;
        this.title = title;
        this.mainImage = mainImage;
        this.overallRating = overallRating;
        this.price = price;
        this.mrp = mrp;
        this.categoryName = categoryName;
        this.brandName = brandName;
    }

    public RDProductBasicInfoDto(Long id, Long productId, UUID productCode, String title, RDFileDto mainImage, Double overallRating,
                                 Double price, String trackingId, String trackingUrl, RDOrderReverseActionResponseDto orderReverseAction,
                                 RDProductStatus shipmentItemStatus, String categoryName, String brandName) {
        this.id = id;
        this.productId = productId;
        this.productCode = productCode;
        this.title = title;
        this.mainImage = mainImage;
        this.overallRating = overallRating;
        this.price = price;
        this.trackingId = trackingId;
        this.trackingUrl = trackingUrl;
        this.orderReverseAction = orderReverseAction;
        this.shipmentItemStatus = shipmentItemStatus;
        this.categoryName = categoryName;
        this.brandName = brandName;
    }

    public Double getMrp() {
        return mrp;
    }

    public void setMrp(Double mrp) {
        this.mrp = mrp;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getProductCode() {
        return productCode;
    }

    public void setProductCode(UUID productCode) {
        this.productCode = productCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public RDFileDto getMainImage() {
        return mainImage;
    }

    public void setMainImage(RDFileDto mainImage) {
        this.mainImage = mainImage;
    }

    public Double getOverallRating() {
        if (overallRating != null) {
            return CommonUtils.roundDecimalsToTwoPlaces(overallRating);
        }
        return overallRating;
    }

    public void setOverallRating(Double overallRating) {
        this.overallRating = overallRating;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getTrackingId() {
        return trackingId;
    }

    public void setTrackingId(String trackingId) {
        this.trackingId = trackingId;
    }

    public String getTrackingUrl() {
        return trackingUrl;
    }

    public void setTrackingUrl(String trackingUrl) {
        this.trackingUrl = trackingUrl;
    }

    public RDOrderReverseActionResponseDto getOrderReverseAction() {
        return orderReverseAction;
    }

    public void setOrderReverseAction(RDOrderReverseActionResponseDto orderReverseAction) {
        this.orderReverseAction = orderReverseAction;
    }

    public RDProductStatus getShipmentItemStatus() {
        return shipmentItemStatus;
    }

    public void setShipmentItemStatus(RDProductStatus shipmentItemStatus) {
        this.shipmentItemStatus = shipmentItemStatus;
    }

    public long getQuantity() {
        return quantity;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }

    public boolean isReturnAvailable() {
        return isReturnAvailable;
    }

    public void setReturnAvailable(boolean returnAvailable) {
        isReturnAvailable = returnAvailable;
    }

    public boolean isExchangeAvailable() {
        return isExchangeAvailable;
    }

    public void setExchangeAvailable(boolean exchangeAvailable) {
        isExchangeAvailable = exchangeAvailable;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(String shipmentId) {
        this.shipmentId = shipmentId;
    }
    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }
    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }

}
