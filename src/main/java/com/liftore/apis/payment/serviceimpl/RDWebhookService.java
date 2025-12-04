package com.liftore.apis.payment.serviceimpl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.enums.RDDeliveryServices;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.payment.order.*;
import com.liftore.apis.payment.service.IRDRazorpayService;
import com.liftore.apis.payment.service.IRDWebhookService;
import com.liftore.apis.repository.RDProductVariantRepository;
import com.liftore.apis.repository.RDUserCartRepository;
import com.liftore.apis.service.IRDEmailSendingService;
import com.liftore.apis.service.IRDProductSellerService;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.mail.MessagingException;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.time.Instant;

import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class RDWebhookService implements IRDWebhookService {

    @Value("${access.key.razorpay}")
    private String ACCESS_KEY_RAZORPAY;
    @Value("${secret.key.razorpay}")
    private String SECRET_KEY_RAZORPAY;


    @Value("${file.upload.docs.path}")
    private String basePath;
    private static final String SIGNATURE_KEY = "caXrmHkAn1lYK5BixTKlAl6fyibd";
    private Logger logger = LoggerFactory.getLogger(RDWebhookService.class);
    private final RDUserCartRepository userCartRepository;
    private final RDOrderShipmentItemRepository shipmentItemRepository;
    private final RDOrderRepository orderRepository;
    private final RDOrderShipmentRepository shipmentRepository;
    private final RDOrderShipmentItemRepository orderShipmentItemRepository;
    @Lazy
    private final IRDOrderService orderService;
    private final RDProductVariantRepository productVariantRepository;
    private final IRDEmailSendingService emailSendingService;
    private final IRDRazorpayService razorpayService;
    private final IRDProductSellerService productSellerService;
    public RDWebhookService(RDUserCartRepository userCartRepository, RDOrderShipmentItemRepository shipmentItemRepository, RDOrderRepository orderRepository, RDOrderShipmentRepository shipmentRepository, RDOrderShipmentItemRepository orderShipmentItemRepository, @Lazy IRDOrderService orderService, RDProductVariantRepository productVariantRepository, IRDEmailSendingService emailSendingService, IRDRazorpayService razorpayService, IRDProductSellerService productSellerService) {
        this.userCartRepository = userCartRepository;
        this.shipmentItemRepository = shipmentItemRepository;
        this.orderRepository = orderRepository;
        this.shipmentRepository = shipmentRepository;
        this.orderShipmentItemRepository = orderShipmentItemRepository;
        this.orderService = orderService;
        this.productVariantRepository = productVariantRepository;
        this.emailSendingService = emailSendingService;
        this.razorpayService = razorpayService;
        this.productSellerService = productSellerService;
    }

    @Override
    public void updateAWB(String awb, RDOrderShipment orderShipment, String trackingURL) {
        List<RDOrderShipmentItem> orderShipmentItemList = orderShipment.getOrderShipmentItems();
        orderShipment.setTrackingUrl(trackingURL);
        orderShipment.setTrackingId(awb);
        orderShipment.setWbn(awb);
        for (RDOrderShipmentItem orderShipmentItem : orderShipmentItemList) {
            orderShipmentItem.setTrackingUrl(trackingURL);
            orderShipmentItem.setTrackingId(awb);
            orderShipmentItemRepository.save(orderShipmentItem);
        }
    }

    @Override
    public String handleWebhook(String payload, String signature, String serviceName) {
        try {
            if (signature.equals(SIGNATURE_KEY) && (serviceName.equals("Shiprocket") || serviceName.equals("Delhivery"))) {
                processLogisticWebhook(payload);
            } else if (serviceName.equals("Razorpay") && CommonUtils.verifySignature(payload, signature)) {
                processRazorpayWebhook(payload);
            } else {
                throw new RDBaseException("Signature verification failed", HttpStatus.INTERNAL_SERVER_ERROR.value());
            }
        } catch (Exception e) {
            logger.error("Error in webhook", e);
        }
        return null;
    }


    //start razorpay webhook service

    public void processRazorpayWebhook(String payload) {
        // Parse the payload as JSON
        JSONObject jsonPayload = new JSONObject(payload);
        logger.info("Webhook payload: Razorpay{}", jsonPayload);

        // Extract the necessary nested fields from the payload
        JSONObject entity = jsonPayload
                .getJSONObject("payload")
                .getJSONObject("payment")
                .getJSONObject("entity");

        String status = entity.getString("status");
        if (CommonUtils.isValidString(status) && "authorized".equals(status)) {
            String paymentId = entity.getString("id");
            String orderId = entity.getString("order_id");
            if (!CommonUtils.isValidString(paymentId)) {
                throw new RDBaseException("Payment Id not found", HttpStatus.NOT_FOUND.value());
            }
            Payment payment = getPaymentDetailsById(paymentId, orderId);
            if (payment != null) {
                // Payment was successful
                orderId = payment.get("order_id");
                boolean captured = payment.get("captured");
                status = payment.get("status");
                logger.info("Updating status of payment success values orderId,isCapture,status : {},{},{}", orderId, captured, status);
                if (captured && CommonUtils.isValidString(status) && "captured".equals(status)) {
                    Optional<RDOrder> orderEntity = orderRepository.findByOrderId(orderId);
                    if (orderEntity.isPresent()) {
                        RDOrder order = updateOrderPaymentStatus(orderEntity.get(), RDProductStatus.PAYMENT_CONFIRMED, RDPaymentStatus.SUCCESS, paymentId);
                        if (order.getCartIds() != null && !order.getCartIds().isEmpty()) {
                            logger.info("Order Carts removing for {}", order.getCartIds());
                            userCartRepository.deleteAllByIdInBatch(order.getCartIds());
                            order.setCartIds(null);
                        }
                        logger.debug("Payment Success data updated for order id" + orderId);
                        orderRepository.save(order);
                        //send message to customer

                        orderService.sendConfirmOrderPendingMessage(order);
                        try {
                            emailSendingService.sendOrderArrivalEmailToAdmin(order);
                        } catch (MessagingException | UnsupportedEncodingException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
            } else {
                logger.error("Updating status of payment failed for order Id " + orderId);
                Optional<RDOrder> orderEntity = orderRepository.findByOrderId(orderId);
                if (orderEntity.isPresent()) {
                    RDOrder order = updateOrderPaymentStatus(orderEntity.get(), RDProductStatus.PAYMENT_FAILED, RDPaymentStatus.FAILED, paymentId);
                    if (order.getCartIds() != null && !order.getCartIds().isEmpty()) {
                        logger.info("Order Carts removing for {}", order.getCartIds());
                        userCartRepository.deleteAllByIdInBatch(order.getCartIds());
                        order.setCartIds(null);
                    }
                    orderRepository.save(order);
                    logger.debug("Payment Success:");
                }
            }
        }
    }

    private Payment getPaymentDetailsById(String paymentId, String orderId) {
        try {
            logger.info("Razorpay Details paymentId: {} getPaymentDetailsById ", paymentId);
            RazorpayClient razorpayClient = new RazorpayClient(ACCESS_KEY_RAZORPAY, SECRET_KEY_RAZORPAY);
            Payment payment = razorpayClient.payments.fetch(paymentId);

            logger.debug("Razorpay Details paymentId: {} Payment object {} ", paymentId, payment);
            Integer amount = (Integer) payment.get("amount");
            JSONObject captureRequest = new JSONObject();
            captureRequest.put("amount", amount);

            logger.debug("Razorpay Details paymentId: {} Capture call to razorpay", paymentId);
            Payment capturePayment = razorpayClient.payments.capture(paymentId, captureRequest);
            logger.debug("Razorpay Details paymentId: {} Captured callback {}", paymentId, capturePayment);
            return capturePayment;
        } catch (Exception e) {
            logger.error("Error in getPaymentDetailsById", e);
            return null;
        }
    }

    @NotNull
    private RDOrder updateOrderPaymentStatus(RDOrder order, RDProductStatus productStatus, RDPaymentStatus paymentStatus, String paymentId) {
        order.setOrderStatus(productStatus);
        order.setPaymentStatus(paymentStatus);
        order.setPaymentId(paymentId);
        order.getOrderShipments()
                .forEach(shipment -> {
                    shipment.setShipmentStatus(productStatus);
                    shipment.setPaymentStatus(paymentStatus);
                    shipmentRepository.save(shipment);
                    shipment.getOrderShipmentItems().forEach(item -> {
                        item.setShipmentItemStatus(productStatus);
                        item.setPaymentItemStatus(paymentStatus);
                        shipmentItemRepository.save(item);
                    });
                });
        return order;
    }
    //end of razorpay webhook service

    //starting shiprocket api service
    private void processLogisticWebhook(String payload) throws RazorpayException, JsonProcessingException {
        JSONObject jsonPayload = new JSONObject(payload);
        String shipmentId = jsonPayload.getString("order_id");
        RDOrderShipment orderShipment = shipmentRepository.findByShipmentId(shipmentId);
        RDDeliveryServices deliveryService = orderShipment.getDeliveryServices();

        String displayName = deliveryService.getDisplayName();
        String filePath = basePath + displayName + "-response.txt";
        CommonUtils.createOrUpdateFile(filePath, payload);
        // Parse the payload as JSON

        logger.info("Webhook payload: Logistic{}", jsonPayload);

        if (orderShipment != null) {
            String awb = jsonPayload.optString("awb", null);
            if (orderShipment.getTrackingId() == null || !awb.equals(orderShipment.getWbn())) {
                String trackingURL;
                if ("shiprocket".equals(displayName)) {
                    trackingURL = "https://shiprocket.co/tracking/" + awb;
                } else {
                    trackingURL = "https://www.delhivery.com/track-v2/package/" + awb;
                }

                if (awb != null) {
                    updateAWB(awb, orderShipment, trackingURL);
                }
            }

            String currentStatus = jsonPayload.getString("current_status");
            if (CommonUtils.isValidString(currentStatus)) {
                if ("OUT FOR PICKUP".equalsIgnoreCase(currentStatus) || "MANIFESTED".equalsIgnoreCase(currentStatus)) {
                    if (!RDProductStatus.DELIVERED.equals(orderShipment.getShipmentStatus())) {
                        orderShipment.setShipmentStatus(RDProductStatus.OUT_FOR_PICKUP);
                        orderShipment.setDeliveryServiceStatus("OUT FOR PICKUP");
                        String estimatedDate = jsonPayload.optString("etd");
                        Instant estimatedDateUTC;
                        if(estimatedDate == null || estimatedDate.isEmpty()) {
                            estimatedDateUTC = Instant.now().plus(7, ChronoUnit.DAYS);
                        }
                        else{
                            estimatedDateUTC = CommonUtils.getInstantTimeByString(estimatedDate);
                        }

                        orderShipment.setEstimatedDate(estimatedDateUTC);
                        orderShipment.getOrder().setLastCancellationTime(Instant.now().minus(20, ChronoUnit.MINUTES));
                        orderShipment.getOrderShipmentItems().forEach(orderShipmentItem -> {
                            orderShipmentItem.setEstimatedDate(estimatedDateUTC);
                            orderShipmentItem.setShipmentItemStatus(RDProductStatus.OUT_FOR_PICKUP);
                            shipmentItemRepository.save(orderShipmentItem);
                        });

                        shipmentRepository.save(orderShipment);
                    } else {
                        updateReturnStatusRecursively(orderShipment, "OUT FOR PICKUP");
                    }

                } else if ("PICKED UP".equalsIgnoreCase(currentStatus)) {
                    if (!RDProductStatus.DELIVERED.equals(orderShipment.getShipmentStatus())) {
                        orderShipment.setShipmentStatus(RDProductStatus.PICKED_UP);
                        orderShipment.setDeliveryServiceStatus("PICKED UP");
                        orderShipment.getOrderShipmentItems().forEach(orderShipmentItem -> {
                            orderShipmentItem.setShipmentItemStatus(RDProductStatus.PICKED_UP);
                            shipmentItemRepository.save(orderShipmentItem);
                        });
                        shipmentRepository.save(orderShipment);
                    } else {
                        updateReturnStatusRecursively(orderShipment, "PICKED UP");
                    }

                } else if ("IN TRANSIT".equalsIgnoreCase(currentStatus)) {
                    if (!RDProductStatus.DELIVERED.equals(orderShipment.getShipmentStatus())) {
                        orderShipment.setShipmentStatus(RDProductStatus.DISPATCHED);
                        orderShipment.setDeliveryServiceStatus("DISPATCHED");
                        orderShipment.getOrderShipmentItems().forEach(orderShipmentItem -> {
                            orderShipmentItem.setShipmentItemStatus(RDProductStatus.DISPATCHED);
                            shipmentItemRepository.save(orderShipmentItem);
                        });
                        shipmentRepository.save(orderShipment);
                    } else {
                        updateReturnStatusRecursively(orderShipment, "DISPATCHED");
                    }
                } else if ("CANCELLED".equalsIgnoreCase(currentStatus) || "NOT PICKED".equalsIgnoreCase(currentStatus)) {
                    RDOrder order = orderShipment.getOrder();
                    RDProductStatus productStatus = RDProductStatus.CANCELLED;
                    orderShipment.setDeliveryServiceStatus("CANCELLED");
                    boolean onlinePayment = order.isOnlinePayment();
                    List<RDOrderShipmentItem> orderShipmentItems = orderShipment.getOrderShipmentItems();
                    for (RDOrderShipmentItem orderShipmentItem : orderShipmentItems) {
                        orderShipmentItem.setShipmentItemStatus(productStatus);
                        if (onlinePayment) {
                            orderShipmentItem.setPaymentItemStatus(RDPaymentStatus.REFUNDED_INITIATED);
                        } else {
                            orderShipmentItem.setPaymentItemStatus(RDPaymentStatus.CANCELLED);
                        }
                        shipmentItemRepository.save(orderShipmentItem);
                    }

                    orderShipment.setShipmentStatus(productStatus);
                    if (onlinePayment) {
                        orderShipment.setPaymentStatus(RDPaymentStatus.REFUNDED_INITIATED);
                        razorpayService.refundProcess(orderShipment, orderShipmentItems, RDProductStatus.CANCELLED);
                    } else {
                        orderShipment.setPaymentStatus(RDPaymentStatus.CANCELLED);
                    }
                    shipmentRepository.save(orderShipment);
                    updateOrderStatus(order, productStatus, onlinePayment);
                } else if ("DELIVERED".equalsIgnoreCase(currentStatus)) {
                    if (!RDProductStatus.DELIVERED.equals(orderShipment.getShipmentStatus())) {
                        setDeliveredStatus(orderShipment);
                    } else {
                        //for shiprocket
                        updateReturnAndExchange(orderShipment);
                    }
                } else if ("RTO".equalsIgnoreCase(currentStatus)) {
                    setRTOStatus(orderShipment);
                } else if ("DTO".equalsIgnoreCase(currentStatus)) {
                    orderShipment.setReturnDeliveryServiceStatus(null);
                    orderShipment.setShipmentStatus(RDProductStatus.DELIVERED);
                    orderShipment.setDeliveryServiceStatus("DTO");
                    orderShipment.setExchangeAvailable(false);
                    List<RDOrderShipmentItem> orderShipmentItems = orderShipment.getOrderShipmentItems();
                    orderShipmentItems.forEach(item -> {
                        item.setReturnStatus(null);
                        item.setShipmentItemStatus(RDProductStatus.DELIVERED);
                        item.setPaymentItemStatus(RDPaymentStatus.SUCCESS);
                        item.setExchangeOption(false);
                        item.setItemCompleted(true);
                        item.setExchangeAvailable(false);
                        item.setReturnAvailable(false);
                        shipmentItemRepository.save(item);
                    });
                } else if ("OUT FOR DELIVERY".equalsIgnoreCase(currentStatus)) {
                    if (!RDProductStatus.DELIVERED.equals(orderShipment.getShipmentStatus())) {
                        orderShipment.setShipmentStatus(RDProductStatus.OUT_FOR_DELIVERY);
                        orderShipment.setDeliveryServiceStatus("OUT FOR DELIVERY");
                        try {
                            emailSendingService.sendDeliveredOrderMail(orderShipment.getPartner(), orderShipment, new String[]{orderShipment.getOrder().getShipmentEmail()});
                        } catch (MessagingException | UnsupportedEncodingException e) {
                            throw new RuntimeException(e);
                        }
                        orderShipment.getOrderShipmentItems().forEach(orderShipmentItem -> {
                            orderShipmentItem.setShipmentItemStatus(RDProductStatus.OUT_FOR_DELIVERY);
                            shipmentItemRepository.save(orderShipmentItem);
                        });
                        shipmentRepository.save(orderShipment);
                    } else {
                        updateReturnStatusRecursively(orderShipment, "OUT FOR DELIVERY");
                    }
                } else if ("PICKUP EXCEPTION".equalsIgnoreCase(currentStatus)) {
                    if (!RDProductStatus.DELIVERED.equals(orderShipment.getShipmentStatus())) {
                        orderShipment.setDeliveryServiceStatus("PICKUP EXCEPTION");
                        shipmentRepository.save(orderShipment);
                    } else {
                        updateReturnStatusRecursively(orderShipment, "PICKUP EXCEPTION");
                    }
                } else if ("PICKUP SCHEDULED".equalsIgnoreCase(currentStatus)) {
                    if (!RDProductStatus.DELIVERED.equals(orderShipment.getShipmentStatus())) {
                        orderShipment.setShipmentStatus(RDProductStatus.PICKUP_SCHEDULED);
                        orderShipment.setDeliveryServiceStatus("PICKUP SCHEDULED");
                        orderShipment.getOrderShipmentItems().forEach(orderShipmentItem -> {
                            orderShipmentItem.setShipmentItemStatus(RDProductStatus.PICKUP_SCHEDULED);
                            shipmentItemRepository.save(orderShipmentItem);
                        });
                        shipmentRepository.save(orderShipment);
                    } else {
                        updateReturnStatusRecursively(orderShipment, "PICKUP SCHEDULED");
                    }
                }
            }
        }
    }

    private void setRTOStatus(RDOrderShipment orderShipment) {
        orderShipment.setReturnDeliveryServiceStatus("RTO");
        RDOrder order = orderShipment.getOrder();
        try {
            if (order.isOnlinePayment()) {
                orderShipment.setPaymentStatus(RDPaymentStatus.REFUNDED_INITIATED);
                razorpayService.refundProcess(orderShipment, orderShipment.getOrderShipmentItems(), RDProductStatus.RTO);
            }
            List<RDOrderShipmentItem> orderShipmentItems = orderShipment.getOrderShipmentItems();
            orderShipmentItems.forEach(item -> {
                item.setReturnStatus("RTO");
                if (order.isOnlinePayment()) {
                    item.setPaymentItemStatus(RDPaymentStatus.REFUNDED_INITIATED);
                } else {
                    item.setPaymentItemStatus(RDPaymentStatus.CANCELLED);
                }
                productSellerService.updateQuantityOfProduct(item,"add");
                orderShipmentItemRepository.save(item);
            });
            shipmentRepository.save(orderShipment);
        } catch (RazorpayException e) {
            throw new RuntimeException(e);
        }
    }

    private void updateReturnStatusRecursively(RDOrderShipment orderShipment, String status) {
        orderShipment.setReturnDeliveryServiceStatus(status);
        orderShipment.getOrderShipmentItems().stream().filter(RDOrderShipmentItem::isReturnProcessed).forEach(orderShipmentItem -> {
            orderShipmentItem.setReturnStatus(status);
            shipmentItemRepository.save(orderShipmentItem);
        });
        shipmentRepository.save(orderShipment);
    }

    private void setDeliveredStatus(RDOrderShipment orderShipment) {
        orderShipment.setShipmentStatus(RDProductStatus.DELIVERED);
        orderShipment.setDeliveryDate(Instant.now());
        orderShipment.setDeliveryServiceStatus("DELIVERED");
        RDOrder order = orderShipment.getOrder();
        orderShipment.setPaymentStatus(RDPaymentStatus.SUCCESS);

        List<RDOrderShipmentItem> orderShipmentItems = orderShipment.getOrderShipmentItems();
        orderShipmentItems.forEach(item -> {
            item.setShipmentItemStatus(RDProductStatus.DELIVERED);
            item.setPaymentItemStatus(RDPaymentStatus.SUCCESS);

            if (!item.isExchangeOption()) {
                item.setDeliveryDate(Instant.now());
            } else {
                item.setItemCompleted(true);
                item.setExchangeAvailable(false);
                item.setReturnAvailable(false);
            }
            if (!item.isReturnAvailable() && !item.isExchangeAvailable()) {
                item.setItemCompleted(true);
            } else {
                if (!item.isExchangeOption() || !item.isReturnProcessed()) {
                    item.setReturnExpiringDate(Instant.now().plus(7, ChronoUnit.DAYS));
                }
            }

            shipmentItemRepository.save(item);
        });
        shipmentRepository.save(orderShipment);
        updateOrderStatus(order, RDProductStatus.DELIVERED, order.isOnlinePayment());
    }

    private void updateReturnAndExchange(RDOrderShipment orderShipment) throws RazorpayException, JsonProcessingException {
        orderShipment.setReturnDeliveryServiceStatus("DELIVERED");
        orderShipment.getOrderShipmentItems().forEach(orderShipmentItem -> {
            orderShipmentItem.setReturnExpiringDate(null);
            orderShipmentItem.setItemCompleted(false);
            shipmentRepository.save(orderShipment);
        });
        RDOrderShipment newOrderShipment = new RDOrderShipment();
        newOrderShipment.setShipmentId(CommonUtils.getUniqueId());
        newOrderShipment.setPartner(orderShipment.getPartner());
        newOrderShipment.setTotalShippingCost(0.0);
        newOrderShipment.setOrder(orderShipment.getOrder());
        newOrderShipment.setSeller(orderShipment.getSeller());
        newOrderShipment.setShipmentStatus(RDProductStatus.PRODUCT_CONFIRMED);
        newOrderShipment.setPaymentStatus(RDPaymentStatus.SUCCESS);
        newOrderShipment.setExchangeAvailable(false);
        newOrderShipment.setReturnShippingCost(orderShipment.getReturnShippingCost());
        AtomicReference<Integer> totalShipmentQuantity = new AtomicReference<>(0);
        AtomicReference<Double> totalShipmentPrice = new AtomicReference<>(0.0);
        List<RDOrderShipmentItem> items = new ArrayList<>();
        orderShipment.getOrderShipmentItems().stream().filter(RDOrderShipmentItem::isReturnProcessed).forEach(orderShipmentItem -> {
            orderShipmentItem.setReturnStatus("DELIVERED");
            if (orderShipmentItem.isExchangeOption()) {
                RDOrderShipmentItem newOrderShipmentItem = new RDOrderShipmentItem();
                RDOrderReverseAction orderReverseAction = orderShipmentItem.getOrderReverseAction();
                RDProductVariant newProductVariant = orderReverseAction.getNewProductVariant();
                if (newProductVariant == null) {
                    RDProductVariant productVariant = productVariantRepository.findById(orderShipmentItem.getVariantId()).orElse(null);
                    if (productVariant != null) {
                        newProductVariant = productVariant;
                        updateNewShipmentItem(orderShipmentItem, newOrderShipmentItem, orderReverseAction, totalShipmentQuantity, newProductVariant, newOrderShipment, totalShipmentPrice);
                        items.add(newOrderShipmentItem);
                    }

                } else {
                    if (newProductVariant.getPrice() == orderShipmentItem.getPrice()) {
                        updateNewShipmentItem(orderShipmentItem, newOrderShipmentItem, orderReverseAction, totalShipmentQuantity, newProductVariant, newOrderShipment, totalShipmentPrice);
                        items.add(newOrderShipmentItem);
                    }
                }

            }
            shipmentItemRepository.save(orderShipmentItem);
        });
        if (!items.isEmpty()) {
            newOrderShipment.setOrderShipmentItems(items);
            if (totalShipmentQuantity.get() > 0) {
                newOrderShipment.setQuantity(totalShipmentQuantity.get());
            }
            if (totalShipmentPrice.get() > 0.0) {
                newOrderShipment.setTotalAmount(totalShipmentPrice.get());
            }
            shipmentRepository.save(newOrderShipment);
            for (RDOrderShipmentItem newOrderShipmentItem : items) {
                newOrderShipmentItem.setOrderShipment(newOrderShipment);
                shipmentItemRepository.save(newOrderShipmentItem);
            }
            JSONObject newExchangeShipment = orderService.createDeliveryServiceOrder(newOrderShipment.getShipmentId(), null);
            logger.info("Creation of newExchangeShipment : {}", newExchangeShipment);
        } else {
            shipmentRepository.save(orderShipment);
        }

    }

    private void updateNewShipmentItem(RDOrderShipmentItem orderShipmentItem, RDOrderShipmentItem newOrderShipmentItem, RDOrderReverseAction orderReverseAction, AtomicReference<Integer> totalShipmentQuantity, RDProductVariant newProductVariant, RDOrderShipment newOrderShipment, AtomicReference<Double> totalShipmentPrice) {
        newOrderShipmentItem.setPartner(orderShipmentItem.getPartner());
        newOrderShipmentItem.setQuantity(orderReverseAction.getReverseQuantity());
        totalShipmentQuantity.updateAndGet(v -> v + orderReverseAction.getReverseQuantity());
        newOrderShipmentItem.setTotalPrice(newProductVariant.getPrice() * orderReverseAction.getReverseQuantity());
        newOrderShipmentItem.setPrice(newProductVariant.getPrice());
        newOrderShipmentItem.setProductId(orderReverseAction.getProductId());
        newOrderShipmentItem.setVariantId(orderReverseAction.getNewProductVariant().getId());
        newOrderShipmentItem.setSellerPrice(orderShipmentItem.getSellerPrice());
        newOrderShipmentItem.setGstPercentage(orderShipmentItem.getGstPercentage());
        newOrderShipmentItem.setReturnProcessed(true);
        newOrderShipmentItem.setOrderShipment(newOrderShipment);
        newOrderShipmentItem.setShipmentItemStatus(RDProductStatus.PRODUCT_CONFIRMED);
        newOrderShipmentItem.setPaymentItemStatus(RDPaymentStatus.PENDING);
        newOrderShipmentItem.setExchangeAvailable(false);
        newOrderShipmentItem.setReturnAvailable(false);
        shipmentItemRepository.save(newOrderShipmentItem);
        totalShipmentPrice.updateAndGet(v -> v + newOrderShipmentItem.getTotalPrice());
    }

    @Override
    public void updateOrderStatus(RDOrder order, RDProductStatus productStatus, boolean onlinePayment) {
        List<RDOrderShipment> orderShipmentList = order.getOrderShipments();
        Set<RDProductStatus> setOfStatus = new HashSet<>();
        orderShipmentList.forEach(shipment -> {
            if (shipment.getShipmentStatus() != null) {
                setOfStatus.add(shipment.getShipmentStatus());
            }

        });
        if (setOfStatus.size() == 1) {
            order.setOrderStatus(productStatus);
            if (productStatus.equals(RDProductStatus.PRODUCT_CONFIRMED)) {
                if (onlinePayment) {
                    order.setPaymentStatus(RDPaymentStatus.SUCCESS);
                } else {
                    order.setPaymentStatus(RDPaymentStatus.CASH_ON_DELIVERY);
                }

            } else if (productStatus.equals(RDProductStatus.DELIVERED)) {
                order.setPaymentStatus(RDPaymentStatus.SUCCESS);
            } else {
                if (onlinePayment) {
                    order.setPaymentStatus(RDPaymentStatus.REFUNDED_INITIATED);
                } else {
                    order.setPaymentStatus(RDPaymentStatus.CANCELLED);
                }
            }

        }
        orderRepository.save(order);
    }
    //end shiprocket api service
}