package com.liftore.apis.payment.service;

import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.payment.order.RDOrder;
import com.liftore.apis.payment.order.RDOrderShipment;
import com.liftore.apis.payment.order.RDOrderShipmentItem;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;

import java.util.List;

public interface IRDRazorpayService  {
    void refundProcess(RDOrderShipment shipment, List<RDOrderShipmentItem> listOfRejectedItemsForShipment, RDProductStatus status) throws RazorpayException;

    boolean refundPayment(RDOrder order, String reason);
}
