package com.liftore.apis.external.apis.serviceimpl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDPartnerProductVariantSeller;
import com.liftore.apis.entity.RDProductSeller;
import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.entity.RDSeller;
import com.liftore.apis.enums.*;
import com.liftore.apis.exception.RDBaseException;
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
import org.json.XML;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.UnsupportedEncodingException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Service(value = "delhiveryService")
public class RDDelhiveryDeliveryService implements IRDDeliveryService {
    private final Logger logger = LoggerFactory.getLogger(RDDelhiveryDeliveryService.class);

    @Value("${delhivery.service.token}")
    private String token;
    private final WebClient webClient;
    private final String BASE_URL = "https://track.delhivery.com/";
    private final IRDSellerService sellerService;
    private final IRDProductVariantService productVariantService;
    private final RestTemplate restTemplate;
    private final IRDRazorpayService razorpayService;
    private final RDProductVariantRepository productVariantRepository;
    private final IRDPartnerProductVariantSellerService partnerProductVariantSellerService;
    private final RDOrderShipmentRepository orderShipmentRepository;
    private final IRDFileService fileService;
    private final IRDMessageService messageService;
    private final RDOrderShipmentItemRepository orderShipmentItemRepository;
    private final IRDWebhookService webhookService;
    private final RDOrderRepository orderRepository;
    private final IRDEmailSendingService emailSendingService;
    private final IRDProductSellerService productSellerService;
    public RDDelhiveryDeliveryService(WebClient webClient, IRDSellerService sellerService, IRDProductVariantService productVariantService, RestTemplate restTemplate, IRDRazorpayService razorpayService, RDProductVariantRepository productVariantRepository, IRDPartnerProductVariantSellerService partnerProductVariantSellerService, RDOrderShipmentRepository orderShipmentRepository, IRDFileService fileService, IRDMessageService messageService, RDOrderShipmentItemRepository orderShipmentItemRepository, IRDWebhookService webhookService, RDOrderRepository orderRepository, IRDEmailSendingService emailSendingService, IRDProductSellerService productSellerService) {

        this.webClient = webClient;
        this.sellerService = sellerService;
        this.productVariantService = productVariantService;
        this.restTemplate = restTemplate;
        this.razorpayService = razorpayService;
        this.productVariantRepository = productVariantRepository;
        this.partnerProductVariantSellerService = partnerProductVariantSellerService;
        this.orderShipmentRepository = orderShipmentRepository;
        this.fileService = fileService;
        this.messageService = messageService;
        this.orderShipmentItemRepository = orderShipmentItemRepository;
        this.webhookService = webhookService;
        this.orderRepository = orderRepository;
        this.emailSendingService = emailSendingService;
        this.productSellerService = productSellerService;
    }

    @Override
    public Double getOrderServiceLowestRate(Integer deliveryPostcode, Double weight, Integer length, Integer breadth, Integer height, Integer pickupPostcode, boolean cod) {
        try {
            String base = BASE_URL + "api/kinko/v1/invoice/charges/.json";
            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.AUTHORIZATION, token);
            String url = base + "?md=S" + "&cgm=" + weight.intValue() + "&o_pin=" + pickupPostcode + "&d_pin=" + deliveryPostcode + "&ss=Delivered";
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            JSONArray jsonArray = new JSONArray(response.getBody());
            if (jsonArray != null && jsonArray.length() > 0) {
                JSONObject jsonObject = jsonArray.getJSONObject(0);
                if (jsonObject.has("total_amount")) {
                    return jsonObject.getDouble("total_amount");
                }
            }


        } catch (Exception e) {
            logger.error("Error getOrderServiceLowestRate", e);
        }
        return null;
    }

    @Override
    public Boolean orderServiceAbility(Long variantId, Integer deliveryPostcode, Integer quantity) {
        try {
            Optional<RDProductVariant> productVariantEntity = productVariantService.findById(variantId);
            if (productVariantEntity.isEmpty()) {
                return null;
            }
            RDProductVariant variant = productVariantEntity.get();
            RDSeller seller = sellerService.findById(variant.getSellers().getFirst().getSellerId());
            Integer pickupPostcode = CommonUtils.getInteger(seller.getPostalCode());

            JSONObject pickup = getApiResponse(pickupPostcode);
            JSONObject delivery = getApiResponse(deliveryPostcode);
            return pickup != null && delivery != null;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private JSONObject getApiResponse(Integer postcode) {
        try {
            String base = BASE_URL + "c/api/pin-codes/json";
            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.AUTHORIZATION, token);
            String url = base + "?filter_codes=" + postcode;

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            JSONObject jsonObject = new JSONObject(response.getBody());
            if (jsonObject.has("delivery_codes")) {
                JSONArray jsonArray = jsonObject.getJSONArray("delivery_codes");
                if (jsonArray.isEmpty()) {
                    return null;
                }
                return jsonObject;

            }
        } catch (Exception e) {
            logger.error("Error getApiResponse", e);
            return null;
        }
        return null;


    }

    @Override
    public JSONObject createOrder(RDOrderShipment shipment, Instant pickupDateTime) throws RazorpayException, JsonProcessingException {
        String url = BASE_URL + "api/cmu/create.json";
        Map<String, Object> jsonMap = new HashMap<>();
        RDOrder order = shipment.getOrder();
        JSONObject createOrderJson = new JSONObject();
        createOrderJson.put("name", order.getShipTo());
        createOrderJson.put("add", order.getShipmentAddress());
        createOrderJson.put("pin", order.getShipmentPincode());
        createOrderJson.put("city", order.getShipmentCity());
        createOrderJson.put("state", order.getShipmentState());
        createOrderJson.put("country", "India");
        createOrderJson.put("order", shipment.getShipmentId());
        String paymentMode = order.isOnlinePayment() ? "prepaid" : "COD";
        createOrderJson.put("payment_mode", paymentMode);

        createOrderJson.put("return_phone", "");
        createOrderJson.put("return_add", "");
        createOrderJson.put("return_city", "");
        createOrderJson.put("return_state", "");
        createOrderJson.put("return_country", "");
        createOrderJson.put("return_pin", "");
        createOrderJson.put("order_date", CommonUtils.getCurrentISTTime(null));
        createOrderJson.put("phone", order.getShipmentMobileNumber());

        RDSeller seller = shipment.getSeller();
        createOrderJson.put("seller_name", seller.getFullName());
        createOrderJson.put("seller_address", seller.getAddress());
        createOrderJson.put("seller_gst_tin", seller.getGstIN());
        createOrderJson.put("shipping_mode", "Surface");

        String pickupSellerAddressLocation = seller.getPickupLocation();
        if (!CommonUtils.isValidString(pickupSellerAddressLocation)) {
            pickupSellerAddressLocation = seller.getPickupLocationAddress();
            if (!CommonUtils.isValidString(pickupSellerAddressLocation)) {
                throw new RDBaseException("Pickup address is missing", HttpStatus.INTERNAL_SERVER_ERROR.value());
            }
        }
        JSONObject pickupObject = new JSONObject();
        pickupObject.put("name", pickupSellerAddressLocation);

        List<RDOrderShipmentItem> orderShipmentItems = shipment.getOrderShipmentItems();
        List<RDOrderShipmentItem> listOfRejectedItemsForShipment = new ArrayList<>();
        StringBuilder productDescription = new StringBuilder();
        StringBuilder quantity = new StringBuilder();
        Integer shipmentHeight = 0;
        Double shipmentWeight = 0.0;
        Integer shipmentLength = 0;
        Integer shipmentBreadth = 0;
        int c = 0;
        Double finalPrice = 0.0;
        for (RDOrderShipmentItem orderShipmentItem : orderShipmentItems) {
            if (orderShipmentItem.getShipmentItemStatus() == RDProductStatus.PRODUCT_CONFIRMED) {
                c++;
                RDPartnerProductVariantSeller partnerProductVariantSeller = partnerProductVariantSellerService.findByProductIdAndVariantIdAndPartnerAndSellerId(orderShipmentItem.getProductId(), orderShipmentItem.getVariantId(), orderShipmentItem.getPartner(), shipment.getSeller().getId());
                Optional<RDProductVariant> productVariantEntity = productVariantRepository.findById(partnerProductVariantSeller.getVariantId());
                if (productVariantEntity.isPresent()) {
                    RDProductVariant productVariant = productVariantEntity.get();
                    String title = productVariant.getTitle();
                    productDescription.append(title);
                    productDescription.append(",");
                    quantity.append(orderShipmentItem.getQuantity().toString());
                    quantity.append(",");
                    shipmentBreadth += productVariant.getPackageBreadth();
                    shipmentLength += productVariant.getPackageLength();
                    shipmentHeight += productVariant.getPackageHeight();
                    shipmentWeight += productVariant.getShippingWeight() * orderShipmentItem.getQuantity() * 1000;
                    finalPrice += orderShipmentItem.getFinalPrice();
                }

            } else if (orderShipmentItem.getShipmentItemStatus() == RDProductStatus.PRODUCT_REJECTED) {
                listOfRejectedItemsForShipment.add(orderShipmentItem);
            }
        }
        createOrderJson.put("total_amount", finalPrice);
        if("COD".equals(paymentMode)) {
            createOrderJson.put("cod_amount", finalPrice);
        }
        productDescription.deleteCharAt(productDescription.length() - 1);
        quantity.deleteCharAt(quantity.length() - 1);
        createOrderJson.put("products_desc", productDescription.toString().replace("&", "%26").replace(";", "%3B").replace("\\", "\\\\"));
        createOrderJson.put("quantity", quantity.toString());
        createOrderJson.put("shipment_height", shipmentHeight.toString());
        createOrderJson.put("shipment_length", shipmentLength.toString());
        createOrderJson.put("shipment_width", shipmentBreadth.toString());
        createOrderJson.put("weight", shipmentWeight.toString());
        JSONArray jsonArray1 = new JSONArray();
        jsonArray1.put(createOrderJson);
        JSONObject orderObject = new JSONObject();
        orderObject.put("shipments", jsonArray1);
        orderObject.put("pickup_location", pickupObject);
        String postmanBody = "format=json&data=" + orderObject;

        logger.info("Order Creation Request: {} ", postmanBody);
        //make the api call
        String response = null;
        try {
            response = webClient.post().
                    uri(url).
                    header(HttpHeaders.AUTHORIZATION, token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(postmanBody)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            logger.error("Error in order call ", e);
        }
        if (!CommonUtils.isValidString(response)) {
            throw new RDBaseException("Order Creation Response is null", HttpStatus.INTERNAL_SERVER_ERROR.value());
        }

        logger.info("Order Creation Response: {} ", response);

        JSONObject jsonObject = new JSONObject(response);
        if (jsonObject.has("success")) {
            shipment.getOrderShipmentItems().stream().filter(item -> !listOfRejectedItemsForShipment.contains(item)).forEach(orderShipmentItem -> {
                productSellerService.updateQuantityOfProduct(orderShipmentItem,"subtract");
            });
            boolean success = jsonObject.optBoolean("success");
            if (!success) {
                throw new RDBaseException("Order not success", HttpStatus.INTERNAL_SERVER_ERROR.value());
            }
            if (order.isOnlinePayment()) {
                razorpayService.refundProcess(shipment, listOfRejectedItemsForShipment, RDProductStatus.PRODUCT_REJECTED);
            }
            shipment.setDeliveryServiceStatus("new");
            if (jsonObject.has("packages")) {
                JSONArray jsonArray = jsonObject.getJSONArray("packages");
                String waybill = jsonArray.getJSONObject(0).optString("waybill");
                shipment.setWbn(waybill);
                orderShipmentRepository.save(shipment);
            }
            //create pickup request
            JSONObject pickupObj = new JSONObject();

            try {
                if (pickupDateTime == null) {
                    pickupDateTime = Instant.now().plus(Duration.ofMinutes(30));
                }
                LocalDateTime localDateTime = LocalDateTime.ofInstant(pickupDateTime, ZoneId.systemDefault());
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                String pickupURL = BASE_URL + "fm/request/new/";
                String pickupDate = localDateTime.toLocalDate().toString();
                String pickupTime = localDateTime.toLocalTime().format(formatter);
                jsonMap.put("pickup_date", pickupDate);
                jsonMap.put("pickup_time", pickupTime);
                jsonMap.put("pickup_location", pickupSellerAddressLocation);
                jsonMap.put("expected_package_count", c);

                logger.info("Pickup Request: {} ", jsonMap);

                String res = null;
                try {
                    res = webClient.post().
                            uri(pickupURL).
                            header(HttpHeaders.AUTHORIZATION, token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(jsonMap)
                            .retrieve().bodyToMono(String.class).block();
                } catch (Exception e) {
                    logger.error("Error in pickup call ", e);
                }

                logger.info("Pickup Response: {} ", res);
                //placing last cancellation time once order is created
                Instant lastCancellationTime = pickupDateTime.minus(Duration.ofHours(4));
                order.setLastCancellationTime(lastCancellationTime);
                orderRepository.save(order);
                List<RDOrderShipmentItem> confirmItems = shipment.getOrderShipmentItems()
                        .stream()
                        .filter(item -> !listOfRejectedItemsForShipment.contains(item))
                        .toList();

                if (CommonUtils.isValidString(res)) {


                    String awb = shipment.getWbn();
                    String trackingURL = "https://www.delhivery.com/track-v2/package/" + awb;
                    webhookService.updateAWB(awb, shipment, trackingURL);
                    //send order confirm message
                    messageService.sendConfirmOrderMessage(shipment.getOrder());
                    emailSendingService.sendConfirmOrderMail(confirmItems,order,new String[] {order.getShipmentEmail()});
                    pickupObj.put("status", "success");
                } else {
                    messageService.sendConfirmOrderMessage(shipment.getOrder());
                    emailSendingService.sendConfirmOrderMail(confirmItems,order,new String[] {order.getShipmentEmail()});
                    pickupObj.put("status", "partial_success");
                    pickupObj.put("message", "Pickup not assigned");
                    pickupObj.put("service", "Delhivery");
                }

            } catch (JSONException e) {
                pickupObj = new JSONObject();
                pickupObj.put("status", "partial_success");
                pickupObj.put("message", "Pickup not assigned");
                pickupObj.put("service", "Delhivery");
            } catch (MessagingException | UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }
            return pickupObj;
        }
        return null;
    }




    @Override
    public JSONObject cancelOrder(Integer shipmentId, String wbn) {

        try {
            String url = BASE_URL + "api/p/edit";
            Map<String, String> map = new HashMap<>();
            map.put("waybill", wbn);
            map.put("cancellation", "true");
            String response = webClient.post().
                    uri(url).header(HttpHeaders.AUTHORIZATION, token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(map)
                    .retrieve().bodyToMono(String.class).block();
            return XML.toJSONObject(response);
        } catch (RuntimeException e) {
            throw new RDBaseException(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }

    }

    @Override
    public void downloadLabelPDF(String deliveryShipmentId, String shipmentId, String saveLocation, String wbn) {

        String base = BASE_URL + "api/p/packing_slip";
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.AUTHORIZATION, token);
            String url = base + "?wbns=" + wbn + "&pdf=true";
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            // Parse the response
            JSONObject jsonResponse = new JSONObject(response.getBody());
            if (jsonResponse.has("packages")) {
                JSONArray jsonArray = jsonResponse.getJSONArray("packages");
                if (!jsonArray.isEmpty()) {
                    String labelUrl = jsonArray.getJSONObject(0).getString("pdf_download_link");
                    String fileName = "label-" + shipmentId + ".pdf";
                    fileService.downloadSingleFileFromURL(labelUrl, saveLocation, fileName);
                } else {
                    throw new RuntimeException("Label not created: " + jsonResponse.getString("response"));
                }


            } else {
                throw new RuntimeException("Label not created: " + jsonResponse.getString("response"));
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to download label: " + e.getMessage());
        }
    }

    @Override
    public JSONObject returnOrder(RDOrderShipment orderShipment, Instant pickupDateTime) {
        String url = BASE_URL + "api/cmu/create.json";
        Map<String, Object> jsonMap = new HashMap<>();
        //RDDelhiveryCreateOrderRequestDto createOrderRequestDto = new RDDelhiveryCreateOrderRequestDto();
        RDOrder order = orderShipment.getOrder();
        JSONObject createOrderJson = new JSONObject();
        createOrderJson.put("name", order.getShipTo());
        createOrderJson.put("add", order.getShipmentAddress());
        createOrderJson.put("phone", order.getShipmentMobileNumber());
        createOrderJson.put("pin", order.getShipmentPincode());
        createOrderJson.put("city", order.getShipmentCity());
        createOrderJson.put("state", order.getShipmentState());
        createOrderJson.put("country", "India");
        createOrderJson.put("order", orderShipment.getShipmentId());
        RDSeller seller = orderShipment.getSeller();
        createOrderJson.put("return_phone", seller.getMobileNumber());
        createOrderJson.put("return_add", seller.getAddress());
        createOrderJson.put("return_city", seller.getCity());
        createOrderJson.put("return_state", seller.getState());
        createOrderJson.put("return_country", seller.getCountry());
        createOrderJson.put("return_pin", seller.getPostalCode());
        createOrderJson.put("seller_name", seller.getFullName());
        createOrderJson.put("seller_address", seller.getAddress());
        createOrderJson.put("seller_gst_tin", seller.getGstIN());
        createOrderJson.put("shipping_mode", "Surface");
        List<RDOrderShipmentItem> orderShipmentItems = orderShipment.getOrderShipmentItems();
        Integer shipmentHeight = 0;
        Double shipmentWeight = 0.0;
        Integer shipmentLength = 0;
        Integer shipmentBreadth = 0;
        Integer subTotal = 0;
        int flag = 0;
        int c = 0;
        StringBuilder productDescription = new StringBuilder();
        StringBuilder quantity = new StringBuilder();
        for (RDOrderShipmentItem orderShipmentItem : orderShipmentItems) {
            if (!orderShipmentItem.isReturnProcessed()) {
                RDOrderReverseAction orderReverseAction = orderShipmentItem.getOrderReverseAction();
                if (orderReverseAction != null && RDOrderReverseActionStatus.CONFIRMED.equals(orderReverseAction.getReverseActionStatus())) {
                    c++;
                    productDescription.append(orderReverseAction.getProductName());
                    productDescription.append(",");
                    quantity.append(orderReverseAction.getReverseQuantity());
                    quantity.append(",");
                    shipmentWeight += orderReverseAction.getShippingWeight();
                    shipmentBreadth += orderReverseAction.getPackageBreadth();
                    shipmentLength += orderReverseAction.getPackageLength();
                    shipmentHeight += orderReverseAction.getPackageHeight();
                    subTotal += orderReverseAction.getReturnAmount().intValue();
                    if (RDOrderReverseActionRequestType.EXCHANGE.equals(orderReverseAction.getRequestType())) {
                        orderShipmentItem.setExchangeOption(true);
                        flag = 1;
                    }
                    orderShipmentItem.setReturnProcessed(true);
                    orderShipmentItemRepository.save(orderShipmentItem);
                }
            }
        }
        if (flag == 1) {
            createOrderJson.put("payment_mode", "REPL");
        } else {
            createOrderJson.put("payment_mode", "Pickup");
        }
        productDescription.deleteCharAt(productDescription.length() - 1);
        quantity.deleteCharAt(quantity.length() - 1);
        createOrderJson.put("products_desc", productDescription.toString().replace("&", "%26").replace(";", "%3B").replace("\\", "\\\\"));
        createOrderJson.put("quantity", quantity.toString());
        createOrderJson.put("shipment_height", shipmentHeight.toString());
        createOrderJson.put("shipment_length", shipmentLength.toString());
        createOrderJson.put("shipment_width", shipmentBreadth.toString());
        createOrderJson.put("weight", shipmentWeight.toString());
        createOrderJson.put("total_amount", subTotal);
        String pickupSellerAddressLocation = seller.getPickupLocation();
        if (!CommonUtils.isValidString(pickupSellerAddressLocation)) {
            pickupSellerAddressLocation = seller.getPickupLocationAddress();
            if (!CommonUtils.isValidString(pickupSellerAddressLocation)) {
                throw new RDBaseException("Pickup address is missing", HttpStatus.INTERNAL_SERVER_ERROR.value());
            }
        }
        JSONObject pickupObject = new JSONObject();
        pickupObject.put("name", pickupSellerAddressLocation);
        JSONArray jsonArray1 = new JSONArray();
        jsonArray1.put(createOrderJson);
        JSONObject orderObject = new JSONObject();
        orderObject.put("shipments", jsonArray1);
        orderObject.put("pickup_location", pickupObject);
        String postmanBody = "format=json&data=" + orderObject;
        //make the api call
        String response = webClient.post().
                uri(url).
                header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(postmanBody)
                .retrieve().bodyToMono(String.class).block();
        if (response == null) {
            throw new RDBaseException("Order Return Response is null", HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
        if (!response.isEmpty()) {
            JSONObject jsonObject = new JSONObject(response);
            if (jsonObject.has("success")) {
                boolean success = jsonObject.optBoolean("success");
                if (!success) {
                    throw new RDBaseException("Order not success", HttpStatus.INTERNAL_SERVER_ERROR.value());
                }
                if (jsonObject.has("packages")) {
                    JSONArray jsonArray = jsonObject.getJSONArray("packages");
                    String waybill = jsonArray.getJSONObject(0).optString("waybill");
                    orderShipment.setWbn(waybill);
                }
                Double rate = getOrderServiceLowestRate(CommonUtils.getInteger(seller.getPostalCode()), shipmentWeight, shipmentLength, shipmentBreadth, shipmentHeight, CommonUtils.getInteger(order.getShipmentPincode()), true);
                Double shippingCost = orderShipment.getReturnShippingCost();
                rate += shippingCost;
                orderShipment.setReturnShippingCost(rate);
                orderShipment.setReturnDeliveryServiceStatus("new");
                orderShipmentRepository.save(orderShipment);
                //create pickup request
                JSONObject pickupObj = new JSONObject();

                try {
                    LocalDateTime localDateTime = LocalDateTime.ofInstant(pickupDateTime, ZoneId.systemDefault());
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                    String pickupURL = BASE_URL + "fm/request/new/";
                    String pickupDate = localDateTime.toLocalDate().toString();
                    String pickupTime = localDateTime.toLocalTime().format(formatter);
                    jsonMap.put("pickup_date", pickupDate);
                    jsonMap.put("pickup_time", pickupTime);
                    jsonMap.put("pickup_location", pickupSellerAddressLocation);
                    jsonMap.put("expected_package_count", c);

                    String res = webClient.post().
                            uri(pickupURL).
                            header(HttpHeaders.AUTHORIZATION, token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(jsonMap)
                            .retrieve().bodyToMono(String.class).block();
                    if (res != null) {
                        String awb = orderShipment.getWbn();
                        String trackingURL = "https://www.delhivery.com/track-v2/package/" + awb;
                        webhookService.updateAWB(awb, orderShipment, trackingURL);

                        pickupObj.put("status", "success");
                    } else {
                        // messageService.sendConfirmOrderMessage(shipment.getOrder());
                        pickupObj.put("status", "partial_success");
                        pickupObj.put("message", "Pickup not assigned");
                        pickupObj.put("service", "Delhivery");
                    }

                } catch (JSONException e) {
                    pickupObj = new JSONObject();
                    pickupObj.put("status", "partial_success");
                    pickupObj.put("message", "Pickup not assigned");
                    pickupObj.put("service", "Delhivery");
                }
                return pickupObj;
            }

        }
        return null;
    }

    @Override
    public RDDeliveryServices getDeliveryServiceType() {
        return RDDeliveryServices.DELHIVERY;
    }
}
