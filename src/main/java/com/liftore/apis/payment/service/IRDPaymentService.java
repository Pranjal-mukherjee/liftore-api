package com.liftore.apis.payment.service;

import com.liftore.apis.payment.dto.RDRazorPayRequestDto;
import com.liftore.apis.payment.order.RDFinalOrderDto;
import jakarta.servlet.http.HttpServletRequest;

public interface IRDPaymentService {
    RDRazorPayRequestDto getPaymentDetailsByOrderId(String orderId);

    RDFinalOrderDto verifyPayment(HttpServletRequest request);
}
