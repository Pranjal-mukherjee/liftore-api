package com.liftore.apis;

import com.liftore.apis.payment.order.RDFinalOrderDto;
import com.liftore.apis.payment.order.RDOrderResponseDto;
import com.liftore.apis.payment.order.RDOrderService;
import com.liftore.apis.payment.serviceimpl.RDRazorpayService;
import com.liftore.apis.payment.serviceimpl.RDWebhookService;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class RDOrderServiceTest {
    @Autowired
    private RDRazorpayService razorpayService;
    @Autowired
    private RDOrderService orderService;
    @Autowired
    private RDWebhookService webhookService;

    @Test
    public void findByPaymentId() throws JSONException {
//        String jsonString = "{\"contains\":[\"payment\"],\"account_id\":\"acc_OxkBczbrf8pBCE\",\"payload\":{\"payment\":{\"entity\":{\"notes\":{\"username\":\"Manoj Rawat Rawat\"},\"fee\":null,\"description\":null,\"created_at\":1729763520,\"amount_refunded\":0,\"bank\":null,\"error_reason\":null,\"provider\":null,\"error_description\":null,\"acquirer_data\":{\"rrn\":\"429815652066\"},\"captured\":false,\"contact\":\"+918006105904\",\"invoice_id\":null,\"currency\":\"INR\",\"id\":\"pay_PCpe0oCCYkxDSf\",\"international\":false,\"email\":\"manoj@hocalwire.com\",\"reward\":null,\"amount\":150,\"amount_transferred\":0,\"refund_status\":null,\"wallet\":null,\"method\":\"upi\",\"vpa\":\"manojrawat612@oksbi\",\"error_source\":null,\"error_step\":null,\"tax\":null,\"card_id\":null,\"upi\":{\"payer_account_type\":\"bank_account\",\"vpa\":\"manojrawat612@oksbi\"},\"error_code\":null,\"order_id\":\"order_PCpdrb3mLyQ5tS\",\"entity\":\"payment\",\"status\":\"authorized\"}}}},\"created_at\":1729763540,\"event\":\"payment.authorized\",\"entity\":\"event\"}";
//
//        webhookService.processRazorpayWebhook(jsonString);
    }

    @Test
    void initiateRefund() throws RazorpayException {
//        Refund refund = razorpayService.initiateRefund("Testing refund", 168.0, "order_PDB4kizXyzf9yl", "pay_PDB6Yr1sPSelES");
//        System.out.println(refund);
    }

    @Test
    void findAllOrderByUser() {
//        List<RDOrderResponseDto> orders = orderService.userOrders();
//        System.out.println(orders);
    }

    @Test
    void findOrderByUser() {
//        String orderId = "order_PESjnE2ylv6OqO";
//        String paymentId = "pay_PESk6GXI4clnob";
//        RDFinalOrderDto data = orderService.findByOrderDetailsByIdAndPaymentId(orderId, paymentId);
//        System.out.println(data);
    }
}
