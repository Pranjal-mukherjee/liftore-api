package com.liftore.apis.payment.order;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.external.apis.service.IRDDeliveryService;
import com.razorpay.RazorpayException;
import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;
import org.springframework.data.domain.Page;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface IRDOrderService {

    RDOrder save(RDOrder order);

    IRDDeliveryService getDeliveryService(RDOrderShipment shipment);

    String placeOrder(HttpServletRequest request, String paymentType, Long addressId);

    List<RDOrderResponseDto> userOrders();

    boolean reverseOrder(RDOrderReverseActionRequestDto orderReverseActionRequestDto);

    Page<RDAllOrderResponseDto> findAllOrder(Integer pageNo, Integer size, RDProductStatus status);

    RDFinalOrderDto findByOrderDetailsById(String orderId);

    RDFinalOrderDto findByOrderDetailsByIdAndPaymentId(String orderId, String paymentId);

    String updateShippingItemStatus(Long itemId, RDShipmentStatusRequestDto shipmentStatusRequestDto);

    String updateOrderStatus(String orderId, RDOrderStatusRequestDto orderStatusRequestDto);

    Optional<RDOrder> findByOrderId(String orderId);

    Optional<RDOrder> findByOrderIdAndPaymentStatusAndOrderStatus(String orderId, RDPaymentStatus paymentStatus, RDProductStatus productStatus);

    RDFinalOrderDto findByOrderDetailsByPaymentId(String paymentId);

    boolean cancelOrder(Long id);

    RDOrderShipment findOrderShipmentByDeliveryServiceOrderId(String orderId);

    JSONObject createDeliveryServiceOrder(String shippingId, Instant pickupDateTime) throws RazorpayException, JsonProcessingException;

    void sendConfirmOrderPendingMessage(RDOrder order);

    JSONObject returnOrExchangeOrder(String shippingId, Instant pickupDateTime);

}
