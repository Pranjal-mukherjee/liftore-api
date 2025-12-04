package com.liftore.apis.payment.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.payment.order.*;
import com.liftore.apis.payment.service.IRDRazorpayService;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RDRazorpayService implements IRDRazorpayService {

    @Value("${access.key.razorpay}")
    private String ACCESS_KEY_RAZORPAY;
    @Value("${secret.key.razorpay}")
    private String SECRET_KEY_RAZORPAY;


    private Logger logger = LoggerFactory.getLogger(RDRazorpayService.class);
    private final RDOrderRepository orderRepository;
    private final RDOrderShipmentRepository shipmentRepository;


    public RDRazorpayService(RDOrderRepository orderRepository, RDOrderShipmentRepository shipmentRepository) {
        this.orderRepository = orderRepository;
        this.shipmentRepository = shipmentRepository;
    }

    @Override
    public void refundProcess(RDOrderShipment shipment, List<RDOrderShipmentItem> listOfRejectedItemsForShipment, RDProductStatus status) throws RazorpayException {
        Double totalRefundAmount = 0.0;
        for (RDOrderShipmentItem orderShipmentItem : listOfRejectedItemsForShipment) {
            totalRefundAmount += orderShipmentItem.getTotalPrice();
        }
        if (totalRefundAmount > 0.0) {
            initiateRefund(status.name(), totalRefundAmount, shipment.getOrder().getOrderId(), shipment.getOrder().getPaymentId());
        }
    }

    @Override
    public boolean refundPayment(RDOrder order, String reason) {
        try {
            if (order != null && order.isOnlinePayment() && order.getOrderStatus() != RDProductStatus.DISPATCHED && order.getOrderStatus() != RDProductStatus.DELIVERED) {
                String orderId = order.getOrderId();
                String paymentId = order.getPaymentId();
                if (!CommonUtils.isValidString(paymentId)) {
                    logger.error("Razor pay refund: Payment Id not found");
                    return false;
                }
                Double amount = order.getTotalAmount();

                Refund refund = initiateRefund(reason, amount, orderId, paymentId);
                if (refund != null) {
                    order.setPaymentStatus(RDPaymentStatus.REFUNDED_INITIATED);
                    order.setOrderStatus(RDProductStatus.CANCELLED);
                    order.getOrderShipments().forEach(shipment -> {
                        shipment.setPaymentStatus(RDPaymentStatus.REFUNDED_INITIATED);
                        shipment.setShipmentStatus(RDProductStatus.CANCELLED);
                        shipmentRepository.save(shipment);
                    });
                    orderRepository.save(order);
                }
                return true;
            } else {
                logger.error("Razor pay refund: Payment can not be refunded once it is delivered or dispatched");
                return false;
            }
        } catch (Exception e) {
            throw new RDBaseException("Internal Server Error " + e, HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    public Refund initiateRefund(String reason, Double amount, String orderId, String paymentId) throws RazorpayException {
        JSONObject refundRequest = new JSONObject();
        amount = CommonUtils.roundDecimals(amount * 100);
        refundRequest.put("amount", amount);
        refundRequest.put("order_id", orderId);
        refundRequest.put("notes", new JSONObject().put("reason", reason));

        logger.info("Razor Pay Refund: Calling razor pay refund");

        RazorpayClient razorpay = new RazorpayClient(ACCESS_KEY_RAZORPAY, SECRET_KEY_RAZORPAY);
        return razorpay.payments.refund(paymentId, refundRequest);
    }

    public Refund checkStatusRefund(String refundId) throws RazorpayException {
        logger.info("Razor Pay Refund: Calling razor pay refund status");

        RazorpayClient razorpay = new RazorpayClient(ACCESS_KEY_RAZORPAY, SECRET_KEY_RAZORPAY);
        return razorpay.refunds.fetch(refundId);
    }
}
