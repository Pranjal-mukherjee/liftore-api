package com.liftore.apis.payment.order;

import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.seller.RDSellerResponseDto;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;

import java.util.UUID;

public class RDOrderProductBasicInfoDto {
    private Long id;
    private Long productId;
    private UUID productCode;
    private String title;
    private RDFileDto mainImage;
    private Double price;
    private Double sellerPrice;
    private String trackingId;
    private String trackingUrl;
    private RDProductStatus productStatus;
    private RDPaymentStatus paymentStatus;
    private RDSellerResponseDto seller;

    public RDOrderProductBasicInfoDto() {
    }

    public RDOrderProductBasicInfoDto(Long id, UUID productCode, String title, RDFileDto mainImage,
                                      Double price, Double sellerPrice, String trackingId, String trackingUrl,
                                      RDProductStatus productStatus, RDPaymentStatus paymentStatus,
                                      RDSellerResponseDto seller) {
        this.id = id;
        this.productCode = productCode;
        this.title = title;
        this.mainImage = mainImage;
        this.price = price;
        this.sellerPrice = sellerPrice;
        this.trackingId = trackingId;
        this.trackingUrl = trackingUrl;
        this.productStatus = productStatus;
        this.paymentStatus = paymentStatus;
        this.seller = seller;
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

    public Double getSellerPrice() {
        return sellerPrice;
    }

    public void setSellerPrice(Double sellerPrice) {
        this.sellerPrice = sellerPrice;
    }

    public RDProductStatus getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(RDProductStatus productStatus) {
        this.productStatus = productStatus;
    }

    public RDPaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(RDPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public RDSellerResponseDto getSeller() {
        return seller;
    }

    public void setSeller(RDSellerResponseDto seller) {
        this.seller = seller;
    }
}