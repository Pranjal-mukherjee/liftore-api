package com.liftore.apis.dashboard.dashboarddata.dto;

import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.enums.RDProductStatus;

import java.time.Instant;

public class RDPartnerDataListDto extends RDSellerDataListDto{
    private Double shopperceLogistics;
    private Double shopProfit;
    private Double razorpayCost;
    private Double finalPrice;

    public RDPartnerDataListDto(String orderId, String shipmentId, String customerName, String customerStateName,
                                int quantity, Instant createdAt, Double price, Double totalAmount, RDProductStatus status, Double shopperceLogistics, Double shopProfit, Double razorpayCost, Double finalPrice, RDProductVariant variant,String sku) {
        super(orderId, shipmentId, customerName, customerStateName, quantity, createdAt, price, totalAmount, status,variant,sku);
        this.shopperceLogistics = shopperceLogistics;
        this.shopProfit = shopProfit;
        this.razorpayCost = razorpayCost;
        this.finalPrice = finalPrice;
    }

}
