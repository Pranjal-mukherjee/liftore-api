package com.liftore.apis.payment.order;

import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;

public class RDOrderStatusRequestDto {
    private RDProductStatus orderStatus;
    private RDPaymentStatus paymentStatus;


    public RDProductStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(RDProductStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public RDPaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(RDPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

}
