package com.liftore.apis.payment.order;

import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.enums.RDOrderReverseActionRequestType;
import com.liftore.apis.enums.RDOrderReverseActionStatus;
import com.liftore.apis.enums.RDPaymentMode;
import com.liftore.apis.enums.RDPaymentStatus;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "rdes_order_reverse_action")
public class RDOrderReverseAction extends RDBaseEntity {

    private Long orderPrimaryId;
    private Long productId;
    private Long variantId;
    private String partner;
    private Double returnAmount;
    @Column(columnDefinition = "TEXT")
    private String reason;
    private String other;

    @ManyToMany
    @JoinTable(name = "rdes_order_reverse_action_image_mapping",
            joinColumns = @JoinColumn(name = "order_reverse_id"),
            inverseJoinColumns = @JoinColumn(name = "image_id"))
    private List<RDFile> images;
    @ManyToOne
    @JoinColumn(name = "main_image_url_id")
    private RDFile mainImage;

    @OneToOne
    @JoinColumn(name = "order_shipment_item_id")
    private RDOrderShipmentItem orderShipmentItem;

    @Enumerated(EnumType.STRING)
    private RDOrderReverseActionStatus reverseActionStatus;
    @Enumerated(EnumType.STRING)
    private RDPaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    private RDOrderReverseActionRequestType requestType;

    private Double shippingWeight;
    @Column(columnDefinition = "DOUBLE")
    private Integer packageLength;
    @Column(columnDefinition = "DOUBLE")
    private Integer packageHeight;
    @Column(columnDefinition = "DOUBLE")
    private Integer packageBreadth;
    private RDPaymentMode paymentMode;
    private String productName;
    private String skuCode;
    @OneToOne
    private RDProductVariant newProductVariant;
    private Integer reverseQuantity;

    public RDFile getMainImage() {
        return mainImage;
    }

    public void setMainImage(RDFile mainImage) {
        this.mainImage = mainImage;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public RDPaymentMode getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(RDPaymentMode paymentMode) {
        this.paymentMode = paymentMode;
    }

    public Double getShippingWeight() {
        return shippingWeight;
    }

    public void setShippingWeight(Double shippingWeight) {
        this.shippingWeight = shippingWeight;
    }

    public Integer getPackageLength() {
        return packageLength;
    }

    public void setPackageLength(Integer packageLength) {
        this.packageLength = packageLength;
    }

    public Integer getPackageHeight() {
        return packageHeight;
    }

    public void setPackageHeight(Integer packageHeight) {
        this.packageHeight = packageHeight;
    }

    public Integer getPackageBreadth() {
        return packageBreadth;
    }

    public void setPackageBreadth(Integer packageBreadth) {
        this.packageBreadth = packageBreadth;
    }
    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public Double getReturnAmount() {
        return returnAmount;
    }

    public void setReturnAmount(Double returnAmount) {
        this.returnAmount = returnAmount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public List<RDFile> getImages() {
        return images;
    }

    public void setImages(List<RDFile> images) {
        this.images = images;
    }

    public RDOrderShipmentItem getOrderShipmentItem() {
        return orderShipmentItem;
    }

    public void setOrderShipmentItem(RDOrderShipmentItem orderShipmentItem) {
        this.orderShipmentItem = orderShipmentItem;
    }

    public RDOrderReverseActionStatus getReverseActionStatus() {
        return reverseActionStatus;
    }

    public void setReverseActionStatus(RDOrderReverseActionStatus reverseActionStatus) {
        this.reverseActionStatus = reverseActionStatus;
    }

    public Long getOrderPrimaryId() {
        return orderPrimaryId;
    }

    public void setOrderPrimaryId(Long orderPrimaryId) {
        this.orderPrimaryId = orderPrimaryId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }

    public RDPaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(RDPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public RDOrderReverseActionRequestType getRequestType() {
        return requestType;
    }

    public void setRequestType(RDOrderReverseActionRequestType requestType) {
        this.requestType = requestType;
    }


    public String getSkuCode() {
        return skuCode;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public RDProductVariant getNewProductVariant() {
        return newProductVariant;
    }

    public void setNewProductVariant(RDProductVariant productVariant) {
        this.newProductVariant = productVariant;
    }

    public Integer getReverseQuantity() {
        return reverseQuantity;
    }

    public void setReverseQuantity(Integer returnQuantity) {
        this.reverseQuantity = returnQuantity;
    }

    public String getOther() {
        return other;
    }

    public void setOther(String other) {
        this.other = other;
    }
}