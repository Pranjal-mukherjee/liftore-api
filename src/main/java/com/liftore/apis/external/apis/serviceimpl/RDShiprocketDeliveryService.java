package com.liftore.apis.external.apis.serviceimpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.*;
import com.liftore.apis.enums.*;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.external.apis.dto.RDCreateOrderItemRequestDto;
import com.liftore.apis.external.apis.dto.RDCreateOrderRequestDto;
import com.liftore.apis.external.apis.dto.RDReturnOrderItemRequestDto;
import com.liftore.apis.external.apis.dto.RDReturnOrderRequestDto;
import com.liftore.apis.external.apis.service.IRDDeliveryService;
import com.liftore.apis.payment.order.*;
import com.liftore.apis.payment.service.IRDRazorpayService;
import com.liftore.apis.payment.service.IRDWebhookService;
import com.liftore.apis.repository.RDProductSellerRepository;
import com.liftore.apis.repository.RDProductVariantRepository;
import com.liftore.apis.service.*;
import com.razorpay.RazorpayException;
import jakarta.mail.MessagingException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.UnsupportedEncodingException;
import java.time.Duration;
import java.time.Instant;
import java.util.*;


@Service(value = "shiprocketService")
public class RDShiprocketDeliveryService implements IRDDeliveryService {
    private final Logger logger = LoggerFactory.getLogger(RDShiprocketDeliveryService.class);
    private final RDShiprocketAuthService shiprocketAuthService;
    private final WebClient webClient;
    private final IRDProductVariantService productVariantService;
    private final IRDSellerService sellerService;
    private final String BASE_URL = "https://apiv2.shiprocket.in/v1/";
    private final IRDFileService fileService;
    private final IRDConfigService configService;
    private final RDOrderShipmentRepository orderShipmentRepository;
    private final IRDPartnerProductVariantSellerService partnerProductVariantSellerService;
    private final IRDRazorpayService razorpayService;
    private final IRDMessageService messageService;
    private final RDProductVariantRepository productVariantRepository;
    @Value("${shopperce.website.url}")
    private String imagePath;
    private final RDOrderShipmentItemRepository orderShipmentItemRepository;
    private final IRDWebhookService webhookService;
    private final RDOrderRepository orderRepository;
    private final IRDEmailSendingService emailSendingService;
    private final IRDProductSellerService productSellerService;
    public RDShiprocketDeliveryService(RDShiprocketAuthService shiprocketAuthService, WebClient webClient, IRDProductVariantService productVariantService, IRDSellerService sellerService, IRDFileService fileService, IRDConfigService configService, RDOrderShipmentRepository orderShipmentRepository, IRDPartnerProductVariantSellerService partnerProductVariantSellerService, IRDRazorpayService razorpayService, IRDMessageService messageService, RDProductVariantRepository productVariantRepository, RDOrderShipmentItemRepository orderShipmentItemRepository, IRDWebhookService webhookService, RDOrderRepository orderRepository, IRDEmailSendingService emailSendingService, IRDProductSellerService productSellerService) {

        this.shiprocketAuthService = shiprocketAuthService;
        this.webClient = webClient;
        this.productVariantService = productVariantService;
        this.sellerService = sellerService;
        this.fileService = fileService;
        this.configService = configService;
        this.orderShipmentRepository = orderShipmentRepository;
        this.partnerProductVariantSellerService = partnerProductVariantSellerService;
        this.razorpayService = razorpayService;
        this.messageService = messageService;
        this.productVariantRepository = productVariantRepository;
        this.orderShipmentItemRepository = orderShipmentItemRepository;
        this.webhookService = webhookService;
        this.orderRepository = orderRepository;
        this.emailSendingService = emailSendingService;
        this.productSellerService = productSellerService;
    }


    @Override
    public Double getOrderServiceLowestRate(Integer deliveryPostcode, Double weight, Integer length, Integer breadth, Integer height, Integer pickupPostcode, boolean cod) {
        JSONObject orderServiceCost = getJsonObject(deliveryPostcode, weight, length, breadth, height, pickupPostcode, cod);
        if (orderServiceCost != null && !orderServiceCost.isEmpty()) {
            return getLowestRateCourier(orderServiceCost);
        }
        return null;
    }

    public Long getCourierId(Integer deliveryPostcode, Double weight, Integer length, Integer breadth, Integer height, Integer pickupPostcode, boolean cod) {
        JSONObject orderServiceCost = getJsonObject(deliveryPostcode, weight, length, breadth, height, pickupPostcode, cod);
        if (orderServiceCost != null && !orderServiceCost.isEmpty()) {
            Double rate = getLowestRateCourier(orderServiceCost);
            try {
                JSONObject dataObject = orderServiceCost.getJSONObject("data");
                JSONArray couriersArray = dataObject.getJSONArray("available_courier_companies");
                for (int i = 0; i < couriersArray.length(); i++) {
                    JSONObject courier = couriersArray.getJSONObject(i);
                    if (courier.optDouble("rate") == rate) {
                        return courier.optLong("courier_company_id");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    @Override
    public Boolean orderServiceAbility(Long variantId, Integer deliveryPostcode, Integer quantity) {
        if (!CommonUtils.isValidInteger(quantity)) quantity = 1;
        JSONObject orderServiceCost = getOrderServiceCost(variantId, deliveryPostcode, quantity);
        if (orderServiceCost != null && !orderServiceCost.isEmpty()) {
            return true;
        }
        return false;
    }


    @Override
    public JSONObject createOrder(RDOrderShipment shipment, Instant pickupDateTime) throws RazorpayException {
        //api data generation


        RDSeller seller = shipment.getSeller();
        RDCreateOrderRequestDto createOrderRequestDto = new RDCreateOrderRequestDto();
        createOrderRequestDto.setOrderId(shipment.getShipmentId());
        createOrderRequestDto.setOrderDate(CommonUtils.getCurrentISTTime(null));
        String pickupSellerAddressLocation = seller.getPickupLocation();
        if (!CommonUtils.isValidString(pickupSellerAddressLocation)) {
            pickupSellerAddressLocation = seller.getPickupLocationAddress();
            if (!CommonUtils.isValidString(pickupSellerAddressLocation)) {
                throw new RDBaseException("Pickup address is missing", HttpStatus.INTERNAL_SERVER_ERROR.value());
            }
        }

        createOrderRequestDto.setPickupLocation(pickupSellerAddressLocation);
        RDOrder order = shipment.getOrder();
        if (order != null) {
            String[] billingFullName = order.getShipTo().split(" ");
            createOrderRequestDto.setBillingCustomerName(billingFullName[0]);
            createOrderRequestDto.setBillingLastName(billingFullName[billingFullName.length - 1]);
            String billingAddress = order.getShipmentAddress();
            createOrderRequestDto.setBillingAddress(billingAddress);
            String billingDistrict = order.getShipmentCity();
            createOrderRequestDto.setBillingCity(billingDistrict);
            createOrderRequestDto.setBillingCountry("India");
            long billingPhoneNumber = CommonUtils.getLong(order.getShipmentMobileNumber());
            createOrderRequestDto.setBillingPhone(billingPhoneNumber);
            String billingEmail = order.getShipmentEmail();
            createOrderRequestDto.setBillingEmail(billingEmail);
            String billingPincode = order.getShipmentPincode();
            createOrderRequestDto.setBillingPincode(CommonUtils.getInteger(billingPincode));
            String billingState = order.getShipmentState();
            createOrderRequestDto.setBillingState(billingState);
            if (!order.getShippingIsBilling()) {
                createOrderRequestDto.setShippingIsBilling(false);
                createOrderRequestDto.setShippingPincode(CommonUtils.getInteger(order.getBillingPincode()));
                createOrderRequestDto.setShippingState(order.getBillingState());
                createOrderRequestDto.setShippingPhone(CommonUtils.getLong(order.getBillingMobileNumber()));
                createOrderRequestDto.setShippingEmail(order.getBillingEmail());
                createOrderRequestDto.setShippingCountry("India");
                createOrderRequestDto.setShippingCity(order.getBillingCity());
                String[] fullBillingName = order.getBillTo().split(" ");
                createOrderRequestDto.setShippingCustomerFirstName(fullBillingName[0]);
                createOrderRequestDto.setShippingCustomerLastName(fullBillingName[billingFullName.length - 1]);
                createOrderRequestDto.setShippingAddress(order.getBillingAddress());
            } else {
                createOrderRequestDto.setShippingIsBilling(true);
            }

        }

        List<RDOrderShipmentItem> orderShipmentItems = shipment.getOrderShipmentItems();
        List<RDCreateOrderItemRequestDto> createOrderItemRequestDtoList = new ArrayList<>();
        int shipmentHeight = 0;
        float shipmentWeight = 0;
        int shipmentLength = 0;
        int shipmentBreadth = 0;
        List<RDOrderShipmentItem> listOfRejectedItemsForShipment = new ArrayList<>();
        for (RDOrderShipmentItem orderShipmentItem : orderShipmentItems) {
            if (orderShipmentItem.getShipmentItemStatus() == RDProductStatus.PRODUCT_CONFIRMED) {
                RDCreateOrderItemRequestDto createOrderItemRequestDto = new RDCreateOrderItemRequestDto();
                RDPartnerProductVariantSeller partnerProductVariantSeller = partnerProductVariantSellerService.findByProductIdAndVariantIdAndPartnerAndSellerId(orderShipmentItem.getProductId(), orderShipmentItem.getVariantId(), orderShipmentItem.getPartner(), shipment.getSeller().getId());
                Optional<RDProductVariant> productVariantEntity = productVariantRepository.findById(partnerProductVariantSeller.getVariantId());
                if (productVariantEntity.isPresent()) {
                    RDProductVariant productVariant = productVariantEntity.get();
                    String title = productVariant.getTitle();
                    createOrderItemRequestDto.setName(title);
                    RDProductSeller productSeller = productVariant.getSellers().getFirst();
                    createOrderItemRequestDto.setSku(productSeller.getSku());
                    shipmentBreadth += productVariant.getPackageBreadth();
                    shipmentLength += productVariant.getPackageLength();
                    shipmentHeight += productVariant.getPackageHeight();
                    shipmentWeight += productVariant.getShippingWeight() * orderShipmentItem.getQuantity();
                }
                createOrderItemRequestDto.setUnits(orderShipmentItem.getQuantity());
                createOrderItemRequestDto.setSellingPrice(orderShipmentItem.getPrice().intValue());
                createOrderItemRequestDto.setTax(orderShipmentItem.getGstPercentage().intValue());
                createOrderItemRequestDtoList.add(createOrderItemRequestDto);
            } else if (orderShipmentItem.getShipmentItemStatus() == RDProductStatus.PRODUCT_REJECTED) {
                listOfRejectedItemsForShipment.add(orderShipmentItem);
            }

        }
        createOrderRequestDto.setOrderItems(createOrderItemRequestDtoList);
        if (shipment.getOrder().isOnlinePayment()) {
            createOrderRequestDto.setPaymentMethod("Prepaid");
        } else {
            createOrderRequestDto.setPaymentMethod("COD");
        }
        createOrderRequestDto.setShippingCharges(shipment.getTotalShippingCost().intValue());
        createOrderRequestDto.setSubTotal(shipment.getTotalAmount().intValue());
        if (shipmentLength == 0) {
            createOrderRequestDto.setLength(0.5f);
        } else {
            createOrderRequestDto.setLength((float) shipmentLength);
        }

        if (shipmentBreadth == 0) {
            createOrderRequestDto.setBreadth(0.5f);
        } else {
            createOrderRequestDto.setBreadth((float) shipmentBreadth);
        }

        if (shipmentHeight == 0) {
            createOrderRequestDto.setHeight(0.5f);
        } else {
            createOrderRequestDto.setHeight((float) shipmentHeight);
        }

        if (shipmentWeight == 0) {
            shipmentWeight = 0.7f;
        }
        createOrderRequestDto.setWeight(shipmentWeight);
        //complete
        String token = shiprocketAuthService.getAccessToken(RDDeliveryServiceName.SHIPROCKET, RDAPIServiceType.AUTHENTICATION);
        String bearerToken = "Bearer " + token;
        String url = BASE_URL + "external/orders/create/adhoc";

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String jsonString = objectMapper.writeValueAsString(createOrderRequestDto);
            System.out.println(jsonString);

        } catch (Exception e) {
            e.printStackTrace();
        }


        String response = webClient.post().
                uri(url).
                header(HttpHeaders.AUTHORIZATION, bearerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createOrderRequestDto)
                .retrieve().bodyToMono(String.class).block();
        JSONObject jsonObject = getJsonObject(response);
        if (jsonObject != null) {
            shipment.setDeliveryServiceStatus(jsonObject.getString("status"));
            Long orderId = jsonObject.getLong("order_id");
            shipment.setDeliveryServiceOrderId(orderId.toString());
            Long shipmentId = jsonObject.getLong("shipment_id");
            shipment.setDeliveryServiceShipmentId(shipmentId.toString());
            orderShipmentRepository.save(shipment);
            boolean cod = order.isOnlinePayment();
            if (cod) {
                razorpayService.refundProcess(shipment, listOfRejectedItemsForShipment, RDProductStatus.PRODUCT_REJECTED);
            }

            //assign courier start ship start
            double shipmentWeightDouble = shipmentWeight;

            Long courierId = getCourierId(Integer.parseInt(order.getShipmentPincode()), shipmentWeightDouble, shipmentLength, shipmentBreadth, shipmentHeight, Integer.parseInt(seller.getPostalCode()), cod);
            if (courierId != null) {
                if (courierId != 0) {
                    Instant lastCancellationTime = pickupDateTime.minus(Duration.ofHours(4));
                    order.setLastCancellationTime(lastCancellationTime);
                    orderRepository.save(order);
                    JSONObject responseData = assignCourier(shipmentId, courierId, false);
                    if (responseData != null) {
                        List<RDOrderShipmentItem> confirmItems = shipment.getOrderShipmentItems()
                                .stream()
                                .filter(item -> !listOfRejectedItemsForShipment.contains(item))
                                .toList();
                        confirmItems.forEach(rdOrderShipmentItem -> {
                            productSellerService.updateQuantityOfProduct(rdOrderShipmentItem,"subtract");
                        });

                        try {
                            String awb = responseData.getJSONObject("response").getJSONObject("data").getString("awb_code");
                            String trackingURL = "https://shiprocket.co/tracking/" + awb;
                            webhookService.updateAWB(awb, shipment, trackingURL);
                            //send order confirm message
                            messageService.sendConfirmOrderMessage(shipment.getOrder());
                            emailSendingService.sendConfirmOrderMail(confirmItems,order,new String[] {order.getShipmentEmail()});
                            jsonObject.put("status", "success");
                        } catch (JSONException | MessagingException | UnsupportedEncodingException e) {
                            messageService.sendConfirmOrderMessage(shipment.getOrder());
                            try {
                                emailSendingService.sendConfirmOrderMail(confirmItems,order,new String[] {order.getShipmentEmail()});
                            } catch (MessagingException | UnsupportedEncodingException ex) {
                                throw new RuntimeException(ex);
                            }
                            jsonObject = new JSONObject();
                            jsonObject.put("status", "partial_success");
                            jsonObject.put("message", "Courier not assigned");
                            jsonObject.put("service", "shiprocket");
                            jsonObject.put("detailedMessage", "Please manually assign a courier by accessing the delivery service dashboard, and update the tracking URL along with the estimated delivery date.");
                        }
                    }
                }
            }
            return jsonObject;
        }
        return null;

    }


    @Override
    public JSONObject cancelOrder(Integer shipmentId, String wbn) {
        Map<String, List<Integer>> cancelOrderMap = new HashMap<>();
        cancelOrderMap.put("ids", Collections.singletonList(shipmentId));
        String token = shiprocketAuthService.getAccessToken(RDDeliveryServiceName.SHIPROCKET, RDAPIServiceType.AUTHENTICATION);
        String bearerToken = "Bearer " + token;
        String url = BASE_URL + "external/orders/cancel";
        String response = webClient.post().uri(url)
                .header(HttpHeaders.AUTHORIZATION, bearerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(cancelOrderMap)
                .retrieve().bodyToMono(String.class)
                .block();
        return getJsonObject(response);
    }


    public JSONObject assignCourier(Long shipmentId, Long courierId, boolean isReturn) {
        // Retrieve the access token
        String token = shiprocketAuthService.getAccessToken(RDDeliveryServiceName.SHIPROCKET, RDAPIServiceType.AUTHENTICATION);
        String bearerToken = "Bearer " + token;
        String url = BASE_URL + "external/courier/assign/awb";

        try {
            // Create the request body as a Map
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("shipment_id", shipmentId);
            jsonMap.put("courier_id", courierId);
            if (isReturn) {
                jsonMap.put("is_return", 1);
            }

            // Send the POST request
            String response = webClient.post()
                    .uri(url)
                    .header(HttpHeaders.AUTHORIZATION, bearerToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(jsonMap)
                    .retrieve()
                    .bodyToMono(String.class) // Retrieve response as a String
                    .block();

            return new JSONObject(response);
        } catch (Exception e) {
            logger.error("Error in assignCourier", e);
            return null;
        }
    }


    @Override
    public void downloadLabelPDF(String deliveryShipmentId, String shipmentId, String saveLocation, String wbn) {
        String token = shiprocketAuthService.getAccessToken(RDDeliveryServiceName.SHIPROCKET, RDAPIServiceType.AUTHENTICATION);
        String bearerToken = "Bearer " + token;
        String url = "https://apiv2.shiprocket.in/v1/external/courier/generate/label";
        Integer deliveryShipmentIdInt = CommonUtils.getInteger(deliveryShipmentId);
        try {
            // Prepare request payload
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("shipment_id", Collections.singletonList(deliveryShipmentIdInt));

            // Call API
            String response = webClient.post()
                    .uri(url)
                    .header(HttpHeaders.AUTHORIZATION, bearerToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // Parse the response
            JSONObject jsonResponse = new JSONObject(response);
            if (jsonResponse.getInt("label_created") == 1) {
                String labelUrl = jsonResponse.getString("label_url");
                String fileName = "label-" + shipmentId + ".pdf";
                fileService.downloadSingleFileFromURL(labelUrl, saveLocation, fileName);
            } else {
                throw new RuntimeException("Label not created: " + jsonResponse.getString("response"));
            }
        } catch (Exception e) {
            logger.error("Error while downloading label PDF", e);
        }
    }

    public void downloadManifestPDF(String deliveryShipmentId, String shipmentId, String saveLocation) {
        String token = shiprocketAuthService.getAccessToken(RDDeliveryServiceName.SHIPROCKET, RDAPIServiceType.AUTHENTICATION);
        String bearerToken = "Bearer " + token;
        String url = "https://apiv2.shiprocket.in/v1/external/manifests/generate";
        Integer deliveryShipmentIdInt = CommonUtils.getInteger(deliveryShipmentId);
        try {
            // Prepare request payload
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("shipment_id", Collections.singletonList(deliveryShipmentIdInt));

            // Call API
            String response = webClient.post()
                    .uri(url)
                    .header(HttpHeaders.AUTHORIZATION, bearerToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // Parse the response
            JSONObject jsonResponse = new JSONObject(response);
            if (jsonResponse.getInt("status") == 1) {
                String manifestUrl = jsonResponse.getString("manifest_url");
                String fileName = "shipment-" + shipmentId + "-menifest.pdf";
                fileService.downloadSingleFileFromURL(manifestUrl, saveLocation, fileName);
            } else {
                throw new RuntimeException("Manifest not created successfully");
            }
        } catch (Exception e) {
            logger.error("Error while downloading manifest PDF", e);
        }
    }

    @Override
    public JSONObject returnOrder(RDOrderShipment shipment, Instant pickupDateTime) {
        RDOrder order = shipment.getOrder();
        RDSeller seller = shipment.getSeller();
        //setting details
        RDReturnOrderRequestDto returnOrderRequestDto = new RDReturnOrderRequestDto();
        returnOrderRequestDto.setOrderId(shipment.getShipmentId());
        returnOrderRequestDto.setOrderDate(CommonUtils.getCurrentISTTime(null));
        String[] shippingFullName = order.getShipTo().split(" ");
        returnOrderRequestDto.setPickupCustomerName(shippingFullName[0]);
        returnOrderRequestDto.setPickupLastName(shippingFullName[shippingFullName.length - 1]);
        returnOrderRequestDto.setPickupAddress(order.getShipmentAddress());
        returnOrderRequestDto.setPickupCity(order.getShipmentCity());
        returnOrderRequestDto.setPickupState(order.getShipmentState());
        returnOrderRequestDto.setPickupEmail(order.getShipmentEmail());
        returnOrderRequestDto.setPickupPhone(Long.parseLong(order.getShipmentMobileNumber()));
        returnOrderRequestDto.setPickupCountry("India");
        returnOrderRequestDto.setPickupPincode(CommonUtils.getInteger(order.getShipmentPincode()));
        returnOrderRequestDto.setShippingCustomerName(seller.getFirstName());
        returnOrderRequestDto.setShippingLastName(seller.getLastName());
        returnOrderRequestDto.setShippingAddress(seller.getAddress());
        returnOrderRequestDto.setShippingCity(seller.getCity());
        returnOrderRequestDto.setShippingState(seller.getState());
        returnOrderRequestDto.setShippingEmail(seller.getEmail());
        Long sellerMobileNumber = Long.parseLong(seller.getMobileNumber());
        returnOrderRequestDto.setShippingPhone(sellerMobileNumber);
        returnOrderRequestDto.setShippingCountry("India");
        returnOrderRequestDto.setShippingPincode(CommonUtils.getInteger(seller.getPostalCode()));

        if (shipment.getOrder().isOnlinePayment()) {
            returnOrderRequestDto.setPaymentMethod("Prepaid");
        } else {
            returnOrderRequestDto.setPaymentMethod("COD");
        }


        List<RDOrderShipmentItem> orderShipmentItems = shipment.getOrderShipmentItems();
        Double shippingWeight = 0.0;
        Float shippingHeight = 0.0f;
        Float shippingLength = 0.0f;
        Float shippingBreadth = 0.0f;
        Integer subTotal = 0;
        RDPaymentMode paymentMode = null;
        List<RDReturnOrderItemRequestDto> returnOrderItemRequestDtos = new ArrayList<>();

        for (RDOrderShipmentItem orderShipmentItem : orderShipmentItems) {
            if (!orderShipmentItem.isReturnProcessed()) {
                RDOrderReverseAction orderReverseAction = orderShipmentItem.getOrderReverseAction();
                if (orderReverseAction != null && RDOrderReverseActionStatus.CONFIRMED.equals(orderReverseAction.getReverseActionStatus())) {
                    RDReturnOrderItemRequestDto returnOrderItemRequestDto = new RDReturnOrderItemRequestDto();
                    returnOrderItemRequestDto.setName(orderReverseAction.getProductName());
                    returnOrderItemRequestDto.setReturnReason(orderReverseAction.getReason());
                    returnOrderItemRequestDto.setQcEnable(true);
                    returnOrderItemRequestDto.setSku(orderReverseAction.getSkuCode());
                    returnOrderItemRequestDto.setQcProductName(orderReverseAction.getProductName());
                    returnOrderItemRequestDto.setSellingPrice(orderShipmentItem.getPrice());
                    returnOrderItemRequestDto.setUnits(orderReverseAction.getReverseQuantity());
                    returnOrderItemRequestDto.setQcProductImage(imagePath + orderReverseAction.getMainImage().getUrl());
                    returnOrderItemRequestDtos.add(returnOrderItemRequestDto);
                    shippingWeight += orderReverseAction.getShippingWeight();
                    shippingBreadth += orderReverseAction.getPackageBreadth();
                    shippingLength += orderReverseAction.getPackageLength();
                    shippingHeight += orderReverseAction.getPackageHeight();
                    subTotal += orderReverseAction.getReturnAmount().intValue();
                    paymentMode = orderReverseAction.getPaymentMode();
                    if (RDOrderReverseActionRequestType.EXCHANGE.equals(orderReverseAction.getRequestType())) {
                        orderShipmentItem.setExchangeOption(true);
                    }
                    orderShipmentItem.setReturnProcessed(true);
                    orderShipmentItemRepository.save(orderShipmentItem);
                }

            }

        }
        if (!returnOrderItemRequestDtos.isEmpty()) {
            returnOrderRequestDto.setOrderItems(returnOrderItemRequestDtos);
        }

        if (shippingLength == 0) {
            shippingLength = 0.5f;
        }

        if (shippingBreadth == 0) {
            shippingBreadth = 0.5f;
        }

        if (shippingHeight == 0) {
            shippingHeight = 0.5f;
        }

        if (shippingWeight == 0) {
            shippingWeight = 0.7;
        }
        returnOrderRequestDto.setSubTotal(subTotal);
        returnOrderRequestDto.setLength(shippingLength);
        returnOrderRequestDto.setWeight(shippingWeight.floatValue());
        returnOrderRequestDto.setHeight(shippingHeight);
        returnOrderRequestDto.setBreadth(shippingBreadth);

        //calculation for return shipping cost
        boolean cod = false;
        if (RDPaymentMode.CASH_ON_DELIVERY.equals(paymentMode)) {
            cod = true;
        }


        String token = shiprocketAuthService.getAccessToken(RDDeliveryServiceName.SHIPROCKET, RDAPIServiceType.AUTHENTICATION);
        String bearerToken = "Bearer " + token;
        String url = "https://apiv2.shiprocket.in/v1/external/orders/create/return";
        String response = webClient.post()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, bearerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(returnOrderRequestDto)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        JSONObject jsonObject = getJsonObject(response);
        if (jsonObject != null && "RETURN PENDING".equals(jsonObject.optString("status"))) {

            //save response
            Double rate = getOrderServiceLowestRate(CommonUtils.getInteger(seller.getPostalCode()), shippingWeight, shippingLength.intValue(), shippingBreadth.intValue(), shippingHeight.intValue(), CommonUtils.getInteger(order.getShipmentPincode()), cod);
            Double shippingCost = shipment.getReturnShippingCost();
            rate += shippingCost;
            shipment.setReturnShippingCost(rate);

            shipment.setReturnDeliveryServiceStatus(jsonObject.getString("status"));
            Long orderId = jsonObject.getLong("order_id");
            shipment.setReturnDeliveryServiceOrderId(orderId.toString());
            Long shipmentId = jsonObject.getLong("shipment_id");
            shipment.setReturnDeliveryServiceShipmentId(shipmentId.toString());
            orderShipmentRepository.save(shipment);
            Long courierId = getCourierId(Integer.parseInt(order.getShipmentPincode()), shippingWeight, shippingLength.intValue(), shippingBreadth.intValue(), shippingHeight.intValue(), Integer.parseInt(seller.getPostalCode()), cod);
            if (courierId != 0) {
                JSONObject responseData = assignCourier(shipmentId, courierId, true);
                if (responseData != null) {
                    try {
                        String awb = responseData.getJSONObject("response").getJSONObject("data").getString("awb_code");
                        String trackingURL = "https://shiprocket.co/tracking/" + awb;
                        webhookService.updateAWB(awb, shipment, trackingURL);
                        List<RDOrderShipmentItem> orderShipmentItemList = shipment.getOrderShipmentItems();
                        for (RDOrderShipmentItem orderShipmentItem : orderShipmentItemList) {
                            if (orderShipmentItem.isReturnProcessed()) {
                                orderShipmentItem.setReturnStatus(jsonObject.getString("status"));
                                orderShipmentItemRepository.save(orderShipmentItem);
                            }

                        }
                        //send return confirm message


                        jsonObject.put("status", "success");
                    } catch (JSONException e) {
                        //send return confirm message


                        jsonObject = new JSONObject();
                        jsonObject.put("status", "partial_success");
                        jsonObject.put("message", "Courier not assigned");
                        jsonObject.put("detailedMessage", "Please manually assign a courier by accessing the delivery service dashboard, and update the tracking URL along with the estimated delivery date.");
                    }
                }
            }

            return jsonObject;
        }
        throw new RDBaseException("Return cannot be initiated", HttpStatus.BAD_REQUEST.value());
    }

    @Override
    public RDDeliveryServices getDeliveryServiceType() {
        return RDDeliveryServices.SHIPROCKET;
    }


    public JSONObject getOrderServiceCost(Long variantId, Integer deliveryPostcode, Integer quantity) {
        try {
            Optional<RDProductVariant> productVariantEntity = productVariantService.findById(variantId);
            if (productVariantEntity.isEmpty()) {
                return null;
            }
            RDProductVariant variant = productVariantEntity.get();
            RDSeller seller = sellerService.findById(variant.getSellers().getFirst().getSellerId());
            Integer pickupPostcode = CommonUtils.getInteger(seller.getPostalCode());
            Integer length;
            Integer breadth;
            Integer height;
            try {
                length = variant.getPackageLength();
                breadth = variant.getPackageBreadth();
                height = variant.getPackageHeight();
            } catch (Exception e) {
                length = 0;
                breadth = 0;
                height = 0;
            }

            Double weight = variant.getShippingWeight();
            JSONObject jsonObject = getJsonObject(deliveryPostcode, quantity * weight, length, breadth, height, pickupPostcode, false);
            return jsonObject;
        } catch (Exception e) {
            logger.error("Error in shiperocket service cost api ", e);
        }
        return null;
    }

    private JSONObject getJsonObject(Integer deliveryPostcode, Double weight, Integer length, Integer breadth, Integer height, Integer pickupPostcode, boolean cod) {
        String token = shiprocketAuthService.getAccessToken(RDDeliveryServiceName.SHIPROCKET, RDAPIServiceType.AUTHENTICATION);
        if (weight == null || weight == 0.0) {
            weight = 0.7;
        }
        String finalWeight = weight.toString();
        Integer finalLength = length == null ? 0 : length;
        Integer finalBreadth = breadth == null ? 0 : breadth;
        Integer finalHeight = height == null ? 0 : height;
        Integer codValue = cod == false ? 0 : 1;
        String response = webClient.get().uri(uriBuilder -> uriBuilder
                        .scheme("https") // Set the scheme (https)
                        .host("apiv2.shiprocket.in") // Set the host
                        .path("v1/external/courier/serviceability")
                        .queryParam("pickup_postcode", pickupPostcode)
                        .queryParam("cod", codValue)
                        .queryParam("delivery_postcode", deliveryPostcode)
                        .queryParam("length", finalLength)
                        .queryParam("breadth", finalBreadth)
                        .queryParam("height", finalHeight)
                        .queryParam("weight", finalWeight)
                        .build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve().bodyToMono(String.class).block();

        JSONObject jsonObject = getJsonObject(response);
        return jsonObject;
    }

    private JSONObject getJsonObject(String response) {
        JSONObject jsonObject = new JSONObject(response);
        Integer status = 0;

        if (jsonObject.has("status") && jsonObject.get("status") instanceof Integer) {
            status = jsonObject.getInt("status");
        } else {
            status = jsonObject.getInt("status_code");
        }
        if (status == 400 || status == 422 || status == 401 || status == 404 || status == 500) {
            return null;
        }
        return jsonObject;

    }

    public Double getLowestRateCourier(JSONObject response) {
        // Get the data object containing available courier companies
        try {
            JSONObject dataObject = response.getJSONObject("data");
            JSONArray couriersArray = dataObject.getJSONArray("available_courier_companies");

            // Initialize variables to track the lowest rate and the associated courier

            double lowestRate = Double.MAX_VALUE;
            String excludedCouriers = configService.getConfig("Shopperce", RDConfigName.GET_SHOPPERCE_COURIER_ID, "24");
            List<String> excludedCourierList = Arrays.asList(excludedCouriers.split(","));
            // Iterate over each courier in the array to find the one with the lowest rate
            for (int i = 0; i < couriersArray.length(); i++) {
                JSONObject courier = couriersArray.getJSONObject(i);

                // Check if "rate" key is present and has a valid number value
                if (courier.has("rate") && !courier.isNull("rate") && courier.has("courier_company_id")) {
                    double rate = courier.getDouble("rate");
                    String courierCompanyId = courier.optString("courier_company_id");
                    if (rate < lowestRate && !excludedCourierList.contains(courierCompanyId)) {
                        lowestRate = rate;
                    }
                }
            }
            return lowestRate;
        } catch (JSONException e) {
            logger.error("Exception ", e);
            return null;
        }
        // Return only the lowest rate courier data as a JSON object
    }
}
