package com.liftore.apis.external.apis.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.liftore.apis.enums.RDDeliveryServices;
import com.liftore.apis.external.apis.dto.RDCreateOrderRequestDto;
import com.liftore.apis.external.apis.dto.RDReturnOrderRequestDto;
import com.liftore.apis.payment.order.RDOrderShipment;
import com.razorpay.RazorpayException;
import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public interface IRDDeliveryService {
    //calculate delivery charge

    Double getOrderServiceLowestRate(Integer deliveryPostcode, Double weight, Integer length, Integer breadth, Integer height, Integer pickupPostcode,boolean cod);

    Boolean orderServiceAbility(Long variantId, Integer deliveryPostcode, Integer quantity);

    JSONObject createOrder(RDOrderShipment shipment, Instant pickupDateTime) throws RazorpayException, JsonProcessingException;

    JSONObject cancelOrder(Integer shipmentId, String wbn);

    void downloadLabelPDF(String deliveryShipmentId, String shipmentId, String saveLocation,String wbn);

    JSONObject returnOrder(RDOrderShipment shipment, Instant pickupDateTime);
    RDDeliveryServices getDeliveryServiceType();
}
