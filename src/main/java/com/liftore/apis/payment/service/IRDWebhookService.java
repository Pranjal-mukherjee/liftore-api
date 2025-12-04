package com.liftore.apis.payment.service;

import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.payment.order.RDOrder;
import com.liftore.apis.payment.order.RDOrderShipment;

public interface IRDWebhookService {
    void updateAWB(String awb, RDOrderShipment orderShipment, String trackingURL);

    String handleWebhook(String payload, String signature, String serviceName);

    void updateOrderStatus(RDOrder order, RDProductStatus productStatus, boolean onlinePayment);
}
