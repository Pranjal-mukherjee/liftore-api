package com.liftore.apis.dto.common;


public class RDProductPriceShareDto {
    private double shippingCostAmount;
    private double paymentGatewayChargeAmount;
    private Double shopProfit;
    private Double shopperceProfit;


    public RDProductPriceShareDto(double shippingCostAmount, double paymentGatewayChargeAmount, Double shopProfit, Double shopperceProfit) {
        this.shippingCostAmount = shippingCostAmount;
        this.paymentGatewayChargeAmount = paymentGatewayChargeAmount;
        this.shopProfit = shopProfit;
        this.shopperceProfit = shopperceProfit;
    }

    public double getShippingCostAmount() {
        return shippingCostAmount;
    }

    public void setShippingCostAmount(double shippingCostAmount) {
        this.shippingCostAmount = shippingCostAmount;
    }

    public double getPaymentGatewayChargeAmount() {
        return paymentGatewayChargeAmount;
    }

    public void setPaymentGatewayChargeAmount(double paymentGatewayChargeAmount) {
        this.paymentGatewayChargeAmount = paymentGatewayChargeAmount;
    }

    public Double getShopProfit() {
        return shopProfit;
    }

    public void setShopProfit(Double shopProfit) {
        this.shopProfit = shopProfit;
    }

    public Double getShopperceProfit() {
        return shopperceProfit;
    }

    public void setShopperceProfit(Double shopperceProfit) {
        this.shopperceProfit = shopperceProfit;
    }

    @Override
    public String toString() {
        return "RDProductPriceShareDto{" +
                "shippingCostAmount=" + shippingCostAmount +
                ", paymentGatewayChargeAmount=" + paymentGatewayChargeAmount +
                '}';
    }

}
