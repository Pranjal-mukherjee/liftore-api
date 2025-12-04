package com.liftore.apis.dto.invoice;

import com.liftore.apis.common.CommonUtils;

public class RDSellerInvoiceShipmentItemRequestDto {
    private int sNo;
    private String name;
    private int qty;
    private Double rate;
    private Double gstAmount;
    private Double total;

    public int getsNo() {
        return sNo;
    }

    public void setsNo(int sNo) {
        this.sNo = sNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getRate() {
        return rate;
    }

    public void setRate(Double rate) {
        this.rate = CommonUtils.roundDecimalsToTwoPlaces(rate);
    }


    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = CommonUtils.roundDecimalsToTwoPlaces(total);
    }

    public Double getGstAmount() {
        return gstAmount;
    }

    public void setGstAmount(Double gstAmount) {
        this.gstAmount = CommonUtils.roundDecimalsToTwoPlaces(gstAmount);
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }
}
