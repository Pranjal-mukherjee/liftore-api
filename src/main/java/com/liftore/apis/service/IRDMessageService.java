package com.liftore.apis.service;

import com.liftore.apis.enums.RDMessageTemplateType;
import com.liftore.apis.enums.RDPaymentMode;
import com.liftore.apis.payment.order.RDOrder;

public interface IRDMessageService {

    void sendConfirmOrderMessage(RDOrder order);

    boolean sendOTPMessage(String mobileNumber, String otpString, RDMessageTemplateType type);

    boolean sendOrderConfirmationPendingMessage(String mobileNumber, Double amount, RDPaymentMode paymentMode, String partnerName);

    boolean sendOrderConfirmationMessage(String mobileNumber, String orderId, String tentativeDeliveryDate, String partnerName);
}
