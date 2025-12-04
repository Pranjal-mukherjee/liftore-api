package com.liftore.apis.payment.order;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.component.RDPriceCalculator;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.common.RDProductPriceShareDto;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.product.RDProductBasicInfoDto;
import com.liftore.apis.dto.seller.RDSellerResponseDto;
import com.liftore.apis.dto.variant.RDProductVariantAttributeResponseDto;
import com.liftore.apis.dto.variant.RDProductVariantResponseDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.enums.*;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.external.apis.service.IRDDeliveredAvailabilityService;
import com.liftore.apis.external.apis.service.IRDDeliveryService;
import com.liftore.apis.external.apis.serviceimpl.RDDeliveryServiceFactory;
import com.liftore.apis.payment.service.IRDRazorpayService;
import com.liftore.apis.payment.service.IRDWebhookService;
import com.liftore.apis.repository.*;
import com.liftore.apis.service.*;
import com.liftore.apis.serviceimpl.RDConfigService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RDOrderService implements IRDOrderService {
    //live
    @Value("${access.key.razorpay}")
    private String ACCESS_KEY_RAZORPAY;
    @Value("${secret.key.razorpay}")
    private String SECRET_KEY_RAZORPAY;
    private Logger logger = LoggerFactory.getLogger(RDOrderService.class);
    private final RDHeaderService headerService;
    private final RDUserRepository userRepository;
    private final RDOrderRepository orderRepository;
    private final RDSellerRepository sellerRepository;
    private final RDProductRepository productRepository;
    private final DataConverter dataConverter;
    private final RDProductVariantRepository productVariantRepository;
    private final RDConfigService configService;
    private final RDOrderShipmentItemRepository orderShipmentItemRepository;
    private final RDOrderShipmentRepository orderShipmentRepository;
    private final RDUserCartRepository userCartRepository;
    private final RDOrderReverseActionRepository orderReverseActionRepository;
    private final IRDRazorpayService razorpayService;
    private final IRDPartnerProductVariantSellerService partnerProductVariantSellerService;
    private final RDFileRepository fileRepository;

    private final IRDMessageService messageService;
    @Lazy
    private final IRDWebhookService webhookService;

    private final RDPartnerRepository partnerRepository;

    private final IRDSellerService sellerService;

    private final IRDDeliveredAvailabilityService deliveredAvailabilityService;
    private final RDDeliveryServiceFactory deliveryServiceFactory;
    private final IRDEmailSendingService emailSendingService;
    private final IRDProductSellerService productSellerService;
    public RDOrderService(RDHeaderService headerService, RDUserRepository userRepository,
                          RDOrderRepository orderRepository, RDSellerRepository sellerRepository, RDProductRepository productRepository, DataConverter dataConverter, RDProductVariantRepository productVariantRepository, RDConfigService configService, RDOrderShipmentItemRepository orderShipmentItemRepository, RDOrderShipmentRepository orderShipmentRepository, RDUserCartRepository userCartRepository, RDOrderReverseActionRepository orderReverseActionRepository,
                          IRDRazorpayService razorpayService, IRDPartnerProductVariantSellerService partnerProductVariantSellerService, RDFileRepository fileRepository, IRDMessageService messageService, @Lazy IRDWebhookService webhookService, RDPartnerRepository partnerRepository, IRDDeliveredAvailabilityService deliveredAvailabilityService, RDDeliveryServiceFactory deliveryServiceFactory, IRDSellerService sellerService, IRDEmailSendingService emailSendingService, IRDProductSellerService productSellerService) {

        this.headerService = headerService;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.sellerRepository = sellerRepository;
        this.productRepository = productRepository;
        this.dataConverter = dataConverter;
        this.productVariantRepository = productVariantRepository;
        this.configService = configService;
        this.orderShipmentItemRepository = orderShipmentItemRepository;
        this.orderShipmentRepository = orderShipmentRepository;
        this.userCartRepository = userCartRepository;
        this.orderReverseActionRepository = orderReverseActionRepository;
        this.razorpayService = razorpayService;
        this.partnerProductVariantSellerService = partnerProductVariantSellerService;
        this.fileRepository = fileRepository;
        this.messageService = messageService;
        this.webhookService = webhookService;
        this.partnerRepository = partnerRepository;
        this.sellerService = sellerService;
        this.deliveredAvailabilityService = deliveredAvailabilityService;
        this.deliveryServiceFactory = deliveryServiceFactory;
        this.productSellerService = productSellerService;
        this.emailSendingService = emailSendingService;
    }

    @Override
    public RDOrder save(RDOrder order) {
        return orderRepository.save(order);
    }

    protected RDOrder createOrder(RDUser user, Long addressId, String paymentType) {
        List<RDUserAddress> userAddresses = user.getAddresses();
        if (userAddresses != null) {
            Optional<RDUserAddress> userAddressEntity = userAddresses.stream()
                    .filter(address -> address.getId().equals(addressId))
                    .findFirst();
            if (userAddressEntity.isPresent()) {
                RDUserAddress address = userAddressEntity.get();
                RDOrder order = new RDOrder();
                if (!address.getShippingIsBilling()) {
                    order.setShippingIsBilling(false);
                    order.setBillingMobileNumber(address.getBillingUserAddress().getMobileNumber());
                    order.setCompleteBillingAddress(CommonUtils.formatAddress(address.getBillingUserAddress().getAddress(), address.getBillingUserAddress().getDistrict(), address.getBillingUserAddress().getState(), address.getBillingUserAddress().getPinCode()));
                    order.setBillTo(address.getBillingUserAddress().getFullName());
                    order.setBillingAddressId(address.getBillingUserAddress().getId());
                    order.setBillingCity(address.getBillingUserAddress().getDistrict());
                    order.setBillingPincode(address.getBillingUserAddress().getPinCode());
                    order.setBillingState(address.getBillingUserAddress().getState());
                    order.setBillingAddress(address.getBillingUserAddress().getAddress());
                    order.setBillingEmail(address.getBillingUserAddress().getEmail());
                } else {
                    order.setShippingIsBilling(true);
                    order.setBillingMobileNumber(address.getMobileNumber());
                    order.setCompleteBillingAddress(CommonUtils.formatAddress(address.getAddress(), address.getDistrict(), address.getState(), address.getPinCode()));
                    order.setBillTo(address.getFullName());
                    order.setBillingAddressId(address.getId());
                    order.setBillingCity(address.getDistrict());
                    order.setBillingPincode(address.getPinCode());
                    order.setBillingState(address.getState());
                    order.setBillingAddress(address.getAddress());
                    order.setBillingEmail(address.getEmail());
                }
                order.setPartner(headerService.getPartner());
                order.setShipmentMobileNumber(address.getMobileNumber());
                order.setShipmentEmail(address.getEmail());
                order.setCompleteShipmentAddress(CommonUtils.formatAddress(address.getAddress(), address.getDistrict(), address.getState(), address.getPinCode()));
                order.setShipmentCity(address.getDistrict());
                order.setShipmentPincode(address.getPinCode());
                order.setShipmentState(address.getState());
                order.setShipmentAddress(address.getAddress());
                order.setShipTo(user.formatFullName());
                order.setShipmentAddressId(addressId);
                order.setUser(user);
                if ("CASH".equalsIgnoreCase(paymentType)) {
                    order.setOrderStatus(RDProductStatus.PAYMENT_PENDING);
                    order.setPaymentStatus(RDPaymentStatus.CASH_ON_DELIVERY);
                    order.setOnlinePayment(false);
                } else {
                    order.setOnlinePayment(true);
                    order.setOrderStatus(RDProductStatus.PAYMENT_PENDING);
                    order.setPaymentStatus(RDPaymentStatus.PENDING);
                }
                return order;
            }
        }
        throw new RDBaseException("User Addresses not found", HttpStatus.INTERNAL_SERVER_ERROR.value());
    }


    @Override
    public List<RDOrderResponseDto> userOrders() {
        String partnerName = headerService.getPartner();
        Optional<RDUser> user = userRepository.findByVerifiedMobileNumberAndPartner(CommonUtils.getUserName(), partnerName);
        if (user.isEmpty()) {
            throw new RDBaseException("Unauthorized", HttpStatus.UNAUTHORIZED.value());
        }
        List<RDOrder> orders = orderRepository.findAllByUserAndPaymentStatusNotAndOrderStatusNotOrderByIdDesc(user.get(), RDPaymentStatus.PENDING);
        if (orders != null && !orders.isEmpty()) {
            List<RDOrderResponseDto> orderResponseDtos = new ArrayList<>();
            orders.forEach(order -> {
                RDOrderResponseDto orderResponseDto = new RDOrderResponseDto();
                List<RDProductBasicInfoDto> productBasicInfoDtos = new ArrayList<>();
                orderResponseDto.setId(order.getId());
                orderResponseDto.setOrderId(order.getOrderId());
                orderResponseDto.setOrderPlaced(order.getCreatedAt());
                orderResponseDto.setTotalAmount(CommonUtils.roundDecimals(order.getTotalAmount()));
                orderResponseDto.setOrderStatus(order.getOrderStatus());
                orderResponseDto.setShipTo(order.getShipTo());
                orderResponseDto.setPaymentStatus(order.getPaymentStatus());
                orderResponseDto.setCancelAvailable(canCancel(order.getOrderStatus(), order.getLastCancellationTime()));
                orderResponseDto.setPaymentOnline(order.isOnlinePayment());

                List<RDOrderShipment> orderShipments = order.getOrderShipments();
                if (orderShipments != null && !orderShipments.isEmpty()) {
                    orderShipments.forEach(shipment -> {
                        List<RDOrderShipmentItem> shipmentItems = shipment.getOrderShipmentItems();
                        if (shipmentItems != null) {
                            shipmentItems.forEach(item -> {
                                Long variantId = item.getVariantId();
                                String trackingId = item.getTrackingId();
                                String trackingUrl = item.getTrackingUrl();

                                Optional<RDProduct> productEntity = productRepository.findById(item.getProductId());
                                Optional<RDProductVariant> productVariant = productVariantRepository.findById(variantId);
                                if (productVariant.isPresent() && productEntity.isPresent()) {
                                    RDProduct product = productEntity.get();
                                    RDProductVariant productVariantEntity = productVariant.get();
                                    RDFileDto fileDto = null;
                                    List<RDFile> mainImage = productVariantEntity.getMainImage();
                                    if (mainImage != null && !mainImage.isEmpty()) {
                                        fileDto = dataConverter.convertToDto(mainImage.getFirst(), RDFileDto.class);
                                    }

                                    String categoryName = product.getMainCategory().getDisplayName();
                                    String brandName = product.getBrand() != null && !product.getBrand().isEmpty() ? product.getBrand().getFirst().getName() : "No Brand";

                                    RDOrderReverseActionResponseDto orderReverseActionResponseDto = item.getOrderReverseAction() != null ? dataConverter.convertToDto(item.getOrderReverseAction(), RDOrderReverseActionResponseDto.class) : null;
                                    RDProductBasicInfoDto productBasicInfo = new RDProductBasicInfoDto(
                                            variantId,
                                            product.getId(),
                                            product.getProductCode(),
                                            productVariantEntity.getTitle(),
                                            fileDto,
                                            null, null,
                                            trackingId, trackingUrl, orderReverseActionResponseDto, item.getShipmentItemStatus(), categoryName, brandName
                                    );

                                    productBasicInfo.setReturnAvailable(product.isReturnAvailable());
                                    productBasicInfo.setExchangeAvailable(product.isExchangeAvailable());
                                    productBasicInfo.setQuantity(item.getQuantity());
                                    productBasicInfo.setShipmentId(shipment.getShipmentId());
                                    productBasicInfoDtos.add(productBasicInfo);
                                }
                            });
                        }
                    });
                }
                orderResponseDto.setBasicInformation(productBasicInfoDtos);
                orderResponseDtos.add(orderResponseDto);
            });
            return orderResponseDtos;
        }

        return List.of();
    }

    @Override
    public boolean reverseOrder(RDOrderReverseActionRequestDto orderReverseActionRequestDto) {
        String partnerName = headerService.getPartner();
        Optional<RDUser> userEntity = userRepository.findByVerifiedMobileNumberAndPartner(CommonUtils.getUserName(), partnerName);
        if (userEntity.isEmpty()) {
            throw new RDBaseException("Unauthorized", HttpStatus.UNAUTHORIZED.value());
        }
        Long orderId = orderReverseActionRequestDto.getOrderPrimaryId();
        Long productId = orderReverseActionRequestDto.getProductId();
        Long variantId = orderReverseActionRequestDto.getVariantId();

        RDOrderReverseActionRequestType requestType = orderReverseActionRequestDto.getRequestType();
        Optional<RDOrderShipmentItem> shipmentItemEntity = orderShipmentItemRepository.findByOrderIdAndProductIdAndVariantIdAndPartnerAndUser(orderId, productId, variantId, partnerName, userEntity.get());
        if (shipmentItemEntity.isPresent()) {
            RDOrderShipmentItem shipmentItem = shipmentItemEntity.get();
            if (shipmentItem.getOrderReverseAction() != null) {
                throw new RDBaseException("Request for product id: " + productId + " and variant id: " + variantId + " has already created", HttpStatus.CONFLICT.value());
            }
            //create a request
            RDOrderReverseAction request = new RDOrderReverseAction();
            request.setOrderPrimaryId(orderId);
            request.setOrderShipmentItem(shipmentItem);
            request.setProductId(productId);
            request.setVariantId(variantId);
            request.setPartner(partnerName);
            request.setRequestType(requestType);
            request.setReverseActionStatus(RDOrderReverseActionStatus.REQUESTED);
            orderReverseActionRepository.save(request);
            return true;
        }
        return false;
    }

    @Override
    public Page<RDAllOrderResponseDto> findAllOrder(Integer pageNo, Integer size, RDProductStatus status) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size, 25, "id", "desc");
        Page<RDOrder> orders;
        if(status != null) {
            orders = orderRepository.findAllByOrderStatus(status, pageable);
        }
        else{
            orders = orderRepository.findAll(pageable);
        }


        if (orders.hasContent()) {
            List<RDAllOrderResponseDto> orderResponseDtos = orders.stream()
                    .map(order -> {
                        RDAllOrderResponseDto orderResponseDto = new RDAllOrderResponseDto();
                        orderResponseDto.setId(order.getId());
                        orderResponseDto.setOrderId(order.getOrderId());
                        orderResponseDto.setOrderPlaced(order.getCreatedAt());
                        orderResponseDto.setTotalAmount(order.getTotalAmount());
                        orderResponseDto.setOrderStatus(order.getOrderStatus());
                        orderResponseDto.setPaymentStatus(order.paymentStatus);
                        orderResponseDto.setShipTo(order.getShipTo());
                        orderResponseDto.setPartner(order.getPartner());
                        return orderResponseDto;
                    })
                    .toList();

            return new PageImpl<>(orderResponseDtos, pageable, orders.getTotalElements());
        }
        return new PageImpl<>(Collections.emptyList(), pageable, 0);
    }

    @Override
    public RDFinalOrderDto findByOrderDetailsById(String id) {
        Optional<RDOrder> orderEntity = orderRepository.findByOrderId(id);
        if (orderEntity.isPresent()) {
            RDFinalOrderDto finalOrderDto = getRdFinalOrderDto(orderEntity);
            if (finalOrderDto != null) return finalOrderDto;
        }
        return null;
    }

    @Override
    public RDFinalOrderDto findByOrderDetailsByIdAndPaymentId(String orderId, String paymentId) {
        Optional<RDUser> user = userRepository.findByMobileNumberAndPartner(CommonUtils.getUserName(), headerService.getPartner());
        if (user.isPresent()) {
            Optional<RDOrder> orderEntity = orderRepository.findByOrderIdAndPaymentIdAndUser(orderId, paymentId, user.get());
            if (orderEntity.isPresent()) {
                RDFinalOrderDto finalOrderDto = getRdFinalOrderDto(orderEntity);
                if (finalOrderDto != null) return finalOrderDto;
            }
        }
        throw new RDBaseException("Bad Request", HttpStatus.BAD_REQUEST.value());
    }

    @Nullable
    private RDFinalOrderDto getRdFinalOrderDto(Optional<RDOrder> orderEntity) {
        if (orderEntity.isPresent()) {
            RDOrder order = orderEntity.get();
            RDFinalOrderDto finalOrderDto = new RDFinalOrderDto();
            finalOrderDto.setOrderStatus(order.getOrderStatus());
            finalOrderDto.setCollectedAmount(order.getCollectedAmount());
            finalOrderDto.setOrderPlaced(order.getCreatedAt());
            finalOrderDto.setId(order.getId());
            finalOrderDto.setOrderId(order.getOrderId());
            finalOrderDto.setPaymentStatus(order.getPaymentStatus());
            finalOrderDto.setShipTo(order.getShipTo());
            finalOrderDto.setShipmentMobileNumber(order.getShipmentMobileNumber());
            finalOrderDto.setShipmentAddress(order.getCompleteShipmentAddress());
            finalOrderDto.setPartner(order.getPartner());
            finalOrderDto.setTotalOrderAmount(order.getTotalAmount());
            finalOrderDto.setTotalProductsAmount(order.getTotalProductsAmount());
            finalOrderDto.setTotalShippingCost(order.getTotalShippingCost());
            List<RDOrderShipment> orderShipments = order.getOrderShipments();
            List<RDOrderShipmentResponseDto> orderShipmentResponseDtoList = new ArrayList<>();
            if (orderShipments != null && !orderShipments.isEmpty()) {
                for (RDOrderShipment orderShipment : orderShipments) {
                    RDOrderShipmentResponseDto orderShipmentResponseDto = new RDOrderShipmentResponseDto();
                    orderShipmentResponseDto.setShipmentId(orderShipment.getShipmentId());
                    orderShipmentResponseDto.setOrderID(orderShipment.getOrder().getOrderId());
                    orderShipmentResponseDto.setOrderPlaced(orderShipment.getCreatedAt());
                    orderShipmentResponseDto.setTotalShipmentAmount(orderShipment.getTotalAmount());
                    orderShipmentResponseDto.setShipmentStatus(orderShipment.getShipmentStatus());
                    orderShipmentResponseDto.setSeller(dataConverter.convertToDto(orderShipment.getSeller(), RDSellerResponseDto.class));
                    orderShipmentResponseDto.setEstimatedDate(orderShipment.getEstimatedDate());
                    orderShipmentResponseDto.setDeliveryDate(orderShipment.getDeliveryDate());
                    orderShipmentResponseDto.setQuantity(orderShipment.getQuantity());
                    orderShipmentResponseDto.setTrackingId(orderShipment.getTrackingId());
                    orderShipmentResponseDto.setTrackingUrl(orderShipment.getTrackingUrl());
                    orderShipmentResponseDto.setPaymentStatus(orderShipment.getPaymentStatus());
                    orderShipmentResponseDto.setCancellationAvailable(orderShipment.isCancellationAvailable());
                    orderShipmentResponseDto.setExchangeAvailable(orderShipment.isExchangeAvailable());
                    orderShipmentResponseDto.setDeliveryServiceShipmentId(orderShipment.getDeliveryServiceShipmentId());
                    orderShipmentResponseDto.setDeliveryServiceOrderId(orderShipment.getDeliveryServiceOrderId());
                    orderShipmentResponseDto.setDeliveryServiceStatus(orderShipment.getDeliveryServiceStatus());
                    orderShipmentResponseDto.setReturnDeliveryServiceStatus(orderShipment.getReturnDeliveryServiceStatus());
                    List<RDOrderShipmentItem> orderShipmentItems = orderShipment.getOrderShipmentItems();
                    List<RDOrderShipmentItemDto> orderShipmentItemDtos = new ArrayList<>();
                    orderShipmentItems.forEach(shippingItem -> {
                        RDOrderShipmentItemDto orderShipmentItemDto = dataConverter.convertToDto(shippingItem, RDOrderShipmentItemDto.class);
                        Optional<RDProduct> product = productRepository.findById(shippingItem.getProductId());
                        Optional<RDProductVariant> productVariant = productVariantRepository.findById(shippingItem.getVariantId());
                        if (product.isPresent() && productVariant.isPresent()) {
                            RDProduct productObj = product.get();
                            RDProductVariant productVariant1 = productVariant.get();
                            RDFile file = productVariant1.getMainImage().getFirst();
                            orderShipmentItemDto.setImage(dataConverter.convertToDto(file, RDFileDto.class));
                            orderShipmentItemDto.setProductCode(productObj.getProductCode());
                            orderShipmentItemDto.setTitle(productVariant1.getTitle());
                            List<RDProductVariantAttributeResponseDto> productVariantAttributeResponseDtoList = dataConverter.convertToDtoList(productVariant1.getProductVariantAttributes(), RDProductVariantAttributeResponseDto.class);
                            orderShipmentItemDto.setProductVariantAttributes(productVariantAttributeResponseDtoList);
                            orderShipmentItemDto.setDeliveryDate(shippingItem.getDeliveryDate());
                            orderShipmentItemDto.setShipmentItemStatus(shippingItem.getShipmentItemStatus());
                            orderShipmentItemDto.setPaymentItemStatus(shippingItem.getPaymentItemStatus());
                            orderShipmentItemDto.setEstimatedDate(shippingItem.getEstimatedDate());
                            orderShipmentItemDto.setTrackingId(shippingItem.getTrackingId());
                            RDOrderReverseAction orderReverseAction = shippingItem.getOrderReverseAction();
                            if (orderReverseAction != null) {
                                orderShipmentItemDto.setReturnMainImage(dataConverter.convertToDto(orderReverseAction.getMainImage(), RDFileDto.class));
                                orderShipmentItemDto.setReturnOtherImages(dataConverter.convertToDtoList(orderReverseAction.getImages(), RDFileDto.class));
                                orderShipmentItemDto.setRequestType(orderReverseAction.getRequestType());
                                orderShipmentItemDto.setReturnReason(orderReverseAction.getReason());
                                orderShipmentItemDto.setReverseQuantity(orderReverseAction.getReverseQuantity());
                                orderShipmentItemDto.setReverseActionStatus(orderReverseAction.getReverseActionStatus());
                                orderShipmentItemDto.setNewVariantId(shippingItem.getVariantId());
                            }
                        }
                        orderShipmentItemDtos.add(orderShipmentItemDto);
                    });

                    orderShipmentResponseDto.setOrderShipmentItems(orderShipmentItemDtos);


                    orderShipmentResponseDtoList.add(orderShipmentResponseDto);
                }
                finalOrderDto.setOrderShipmentResponseDtoList(orderShipmentResponseDtoList);
                return finalOrderDto;
            }
        }
        return null;
    }

    @Override
    public String updateShippingItemStatus(Long itemId, RDShipmentStatusRequestDto shipmentStatusRequestDto) {
        Optional<RDOrderShipmentItem> itemEntity = orderShipmentItemRepository.findById(itemId);
        if (itemEntity.isEmpty()) {
            throw new RDBaseException("Shipment item not found for shipment item id: " + itemId, HttpStatus.NOT_FOUND.value());
        }

        RDOrderShipmentItem item = itemEntity.get();
        RDOrder order = item.getOrderShipment().getOrder();

        item.setDeliveryDate(shipmentStatusRequestDto.getDeliveryDate());
        item.setEstimatedDate(shipmentStatusRequestDto.getEstimatedDate());
        item.setTrackingUrl(shipmentStatusRequestDto.getTrackingUrl());
        item.setPaymentItemStatus(shipmentStatusRequestDto.getPaymentStatus());
        item.setShipmentItemStatus(shipmentStatusRequestDto.getShipmentStatus());
        RDOrderReverseAction reverseAction = item.getOrderReverseAction();
        int updateFlag = 0;
        if(reverseAction != null) {
            if(RDOrderReverseActionRequestType.NONE.equals(shipmentStatusRequestDto.getRequestType())){
                orderReverseActionRepository.delete(reverseAction);
                item.setReturnProcessed(false);
                item.setExchangeOption(false);

            }
            else{
                updateFlag = 1;
                reverseAction.setReverseActionStatus(shipmentStatusRequestDto.getReverseActionStatus());
                reverseAction.setReason(shipmentStatusRequestDto.getReturnReason());
                reverseAction.setRequestType(shipmentStatusRequestDto.getRequestType());
                if(shipmentStatusRequestDto.getReverseQuantity() != null) {
                    reverseAction.setReturnAmount((item.getTotalPrice() / item.getQuantity()) * shipmentStatusRequestDto.getReverseQuantity());
                }
                if (shipmentStatusRequestDto.getMainImage() != null) {
                    RDFile file = fileRepository.findByName(shipmentStatusRequestDto.getMainImage());
                    if (file != null) {
                        reverseAction.setMainImage(file);
                    }


                }
                if (shipmentStatusRequestDto.getOtherImages() != null) {
                    List<RDFile> otherImages = new ArrayList<>();
                    shipmentStatusRequestDto.getOtherImages().forEach(image -> {
                        RDFile file = fileRepository.findByName(image);
                        if (file != null) {
                            otherImages.add(file);
                        }
                    });
                    reverseAction.setImages(otherImages);
                }
                Long newVariantId = shipmentStatusRequestDto.getNewVariantId();
                if (newVariantId != null) {
                    Optional<RDProductVariant> productVariantEntity = productVariantRepository.findById(shipmentStatusRequestDto.getNewVariantId());
                    if (productVariantEntity.isPresent()) {
                        reverseAction.setNewProductVariant(productVariantEntity.get());
                    }
                }
                orderReverseActionRepository.save(reverseAction);
            }
        }
        orderShipmentItemRepository.save(item);
        RDOrderShipment orderShipment = item.getOrderShipment();
        List<RDOrderShipmentItem> orderShipmentItems = orderShipment.getOrderShipmentItems();
        int flag = 0;
        int deliverFlag = 0;
        int shipCancelFlag = 0;
        int confirmFlag = 0;
        int rejectFlag = 0;
        //updating shipment based on shipment item
        List<RDOrderShipmentItem> rejectedItems = new ArrayList<>();
        for (RDOrderShipmentItem shipmentItem : orderShipmentItems) {

            if (shipmentItem.getShipmentItemStatus().equals(RDProductStatus.DELIVERED)) {
                flag += 1;
                deliverFlag = 1;
            }
            else if(shipmentItem.getShipmentItemStatus().equals(RDProductStatus.PRODUCT_CONFIRMED)){
                confirmFlag += 1;
            }
            else if (shipmentItem.getShipmentItemStatus().equals(RDProductStatus.CANCELLED)) {
                flag += 1;
            }
            else if(shipmentItem.getShipmentItemStatus().equals(RDProductStatus.PRODUCT_REJECTED)){
                rejectedItems.add(shipmentItem);
                rejectFlag +=1 ;
            }
        }
        try {
            if(!rejectedItems.isEmpty()) {
                emailSendingService.sendRejectOrderMail(rejectedItems,order,new String[] {order.getShipmentEmail()});
            }
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        if(confirmFlag == orderShipmentItems.size()){
            orderShipment.setShipmentStatus(RDProductStatus.PRODUCT_CONFIRMED);
            confirmFlag = -1;
        }
        if(rejectFlag == orderShipmentItems.size()){
            orderShipment.setShipmentStatus(RDProductStatus.PRODUCT_REJECTED);
            rejectFlag = -1;
        }
        if (orderShipmentItems.size() == flag) {
            if (deliverFlag == 0) {
                shipCancelFlag = 1;
                orderShipment.setShipmentStatus(RDProductStatus.CANCELLED);
            }
            else {
                shipCancelFlag = 2;
                orderShipment.setShipmentStatus(RDProductStatus.DELIVERED);
            }
        }
        orderShipmentRepository.save(orderShipment);
        if(confirmFlag == -1){
            webhookService.updateOrderStatus(order,RDProductStatus.PRODUCT_CONFIRMED,order.isOnlinePayment());
        }
        if(rejectFlag == -1){
            webhookService.updateOrderStatus(order,RDProductStatus.PRODUCT_REJECTED,order.isOnlinePayment());
        }
        //updating order based on shipments
        if (shipCancelFlag > 0) {
            if (shipCancelFlag == 1) {
                webhookService.updateOrderStatus(order, RDProductStatus.CANCELLED, order.isOnlinePayment());
            } else {
                webhookService.updateOrderStatus(order, RDProductStatus.DELIVERED, order.isOnlinePayment());
            }
        }

        if (item.getShipmentItemStatus() == RDProductStatus.DELIVERED && !item.isReturnProcessed() && (shipmentStatusRequestDto.getRequestType() != null && shipmentStatusRequestDto.getRequestType() != RDOrderReverseActionRequestType.NONE) && updateFlag == 0) {
            RDOrderReverseAction request = getOrderReverseAction(shipmentStatusRequestDto, order, item);
            request.setPaymentMode(order.getPaymentMode());
            orderReverseActionRepository.save(request);
        }
        return "success";
    }


    private RDOrderReverseAction getOrderReverseAction(RDShipmentStatusRequestDto shipmentStatusRequestDto, RDOrder order, RDOrderShipmentItem item) {
        String partnerName = order.getPartner();

        Long orderId = order.getId();
        Long productId = item.getProductId();
        Long variantId = item.getVariantId();
        RDOrderShipment shipment = item.getOrderShipment();

        RDOrderReverseActionRequestType requestType = shipmentStatusRequestDto.getRequestType();

        //create a request
        RDOrderReverseAction request = new RDOrderReverseAction();
        request.setOrderPrimaryId(orderId);
        request.setOrderShipmentItem(item);
        request.setProductId(productId);
        request.setVariantId(variantId);
        request.setPartner(partnerName);
        request.setRequestType(requestType);
        request.setReason(shipmentStatusRequestDto.getReturnReason());
        request.setReverseActionStatus(shipmentStatusRequestDto.getReverseActionStatus());
        request.setReturnAmount((item.getTotalPrice() / item.getQuantity()) * shipmentStatusRequestDto.getReverseQuantity());
        request.setReverseQuantity(shipmentStatusRequestDto.getReverseQuantity());
        Long newVariantId = shipmentStatusRequestDto.getNewVariantId();
        if (newVariantId != null) {
            RDPartnerProductVariantSeller partnerProductVariantSeller = partnerProductVariantSellerService.findByProductIdAndVariantIdAndPartnerAndSellerId(productId, newVariantId, item.getPartner(), shipment.getSeller().getId());
            Optional<RDProductVariant> productVariantEntity = productVariantRepository.findById(partnerProductVariantSeller.getVariantId());
            if (productVariantEntity.isPresent()) {
                request.setNewProductVariant(productVariantEntity.get());
            }
        }
        if (shipmentStatusRequestDto.getMainImage() != null) {
            RDFile file = fileRepository.findByName(shipmentStatusRequestDto.getMainImage());
            if (file != null) {
                request.setMainImage(file);
            }


        }
        if (shipmentStatusRequestDto.getOtherImages() != null) {
            List<RDFile> otherImages = new ArrayList<>();
            shipmentStatusRequestDto.getOtherImages().forEach(image -> {
                RDFile file = fileRepository.findByName(image);
                if (file != null) {
                    otherImages.add(file);
                }
            });
            request.setImages(otherImages);
        }


        //setting shipping charges we spent for each amount
        RDPartnerProductVariantSeller partnerProductVariantSeller = partnerProductVariantSellerService.findByProductIdAndVariantIdAndPartnerAndSellerId(productId, variantId, item.getPartner(), shipment.getSeller().getId());
        Optional<RDProductVariant> productVariantEntity = productVariantRepository.findById(partnerProductVariantSeller.getVariantId());
        if (productVariantEntity.isPresent()) {
            RDProductVariant productVariant = productVariantEntity.get();
            Integer packageBreadth = productVariant.getPackageBreadth();
            request.setPackageBreadth(packageBreadth);
            Integer packageHeight = productVariant.getPackageHeight();
            request.setPackageHeight(packageHeight);
            Integer packageLength = productVariant.getPackageLength();
            request.setPackageLength(packageLength);
            Double shippingWeight = productVariant.getShippingWeight();
            Integer quantity = shipmentStatusRequestDto.getReverseQuantity();
            request.setShippingWeight(shippingWeight * quantity);
            request.setProductName(productVariant.getTitle());
            RDProductSeller productSeller = productVariant.getSellers().getFirst();
            request.setSkuCode(productSeller.getSku());
        }

        return request;
    }

    @Override
    public String updateOrderStatus(String orderId, RDOrderStatusRequestDto orderStatusRequestDto) {
        Optional<RDOrder> order = orderRepository.findByOrderId(orderId);
        if (order.isPresent()) {
            RDOrder orderObj = order.get();
            RDProductStatus orderStatus = orderStatusRequestDto.getOrderStatus();
            RDPaymentStatus paymentStatus = orderStatusRequestDto.getPaymentStatus();
            if ((paymentStatus.equals(RDPaymentStatus.SUCCESS)) && (orderStatus.equals(RDProductStatus.DELIVERED))) {
                List<RDOrderShipment> shipments = orderObj.getOrderShipments();
                for (RDOrderShipment shipment : shipments) {
                    shipment.setShipmentStatus(orderStatus);
                    shipment.setPaymentStatus(paymentStatus);
                    orderShipmentRepository.save(shipment);
                }
            }
            orderObj.setOrderStatus(orderStatus);
            orderObj.setPaymentStatus(paymentStatus);
            orderRepository.save(orderObj);
            return "Order Updated";
        }
        throw new RDBaseException("Order Not Found!", HttpStatus.NOT_FOUND.value());
    }

    public Optional<RDOrder> findByOrderId(String orderId) {
        return orderRepository.findByOrderId(orderId);
    }

    @Override
    public Optional<RDOrder> findByOrderIdAndPaymentStatusAndOrderStatus(String orderId, RDPaymentStatus paymentStatus, RDProductStatus productStatus) {
        return orderRepository.findByOrderIdAndPaymentStatusAndOrderStatus(orderId, paymentStatus, productStatus);
    }

    @Override
    public RDFinalOrderDto findByOrderDetailsByPaymentId(String paymentId) {
        Optional<RDOrder> orderEntity = orderRepository.findByPaymentId(paymentId);
        if (orderEntity.isPresent()) {
            RDFinalOrderDto finalOrderDto = getRdFinalOrderDto(orderEntity);
            if (finalOrderDto != null) return finalOrderDto;
        }
        return null;
    }

    public String createRazorPayOrderAndPaymentOptions(RDOrder order) {
        try {
            RDUser user = order.getUser();
            String partner = headerService.getPartner();
            Double amount = order.getTotalAmount() * 100;
            amount = CommonUtils.roundDecimals(amount);
            String currency = configService.getConfig(partner, RDConfigName.GET_SHOP_PAYMENT_CURRENCY, "INR");
            String orderId = null;

            Order razorPayOrder = null;
            JSONObject razorPayJson = null;
            if (order.isOnlinePayment()) {
                RazorpayClient razorpay = new RazorpayClient(ACCESS_KEY_RAZORPAY, SECRET_KEY_RAZORPAY);

                JSONObject orderRequest = new JSONObject();
                orderRequest.put("amount", amount);
                orderRequest.put("currency", currency);
                orderRequest.put("receipt", "ShopperceOrderId #" + order.getId());
                JSONObject notes = new JSONObject();
                notes.put("username", user.formatFullName());
                orderRequest.put("notes", notes);

                logger.info("Calling razor pay create for object {}", orderRequest.toString());
                razorPayOrder = razorpay.orders.create(orderRequest);
                razorPayJson = razorPayOrder.toJson();
                orderId = razorPayJson.getString("id");
            } else {
                orderId = "order_" + CommonUtils.getUniqueId();
            }

            return orderId;
        } catch (Exception e) {
            logger.error("Exception in order json object", e);
            return null;
        }
    }

    @Override
    public boolean cancelOrder(Long id) {
        Optional<RDOrder> orderEntity = orderRepository.findById(id);
        if (orderEntity.isEmpty()) {
            throw new RDBaseException("Order not found", HttpStatus.NOT_FOUND.value());
        }
        try {
            RDOrder order = orderEntity.get();
            order.getOrderShipments().forEach(shipment -> {
                if (shipment.getDeliveryServiceStatus() != null) {
                    IRDDeliveryService deliveryService = getDeliveryService(shipment);
                    JSONObject jsonObject = deliveryService.cancelOrder(CommonUtils.getInteger(shipment.getDeliveryServiceOrderId()), shipment.getWbn());
                    if (jsonObject == null) {
                        throw new RDBaseException("Something went wrong while Cancel order through shiprocket", HttpStatus.INTERNAL_SERVER_ERROR.value());
                    }
                }
            });

            if (order.isOnlinePayment()) {
                order.setOrderStatus(RDProductStatus.CANCELLED);
                order.setPaymentStatus(RDPaymentStatus.REFUNDED_INITIATED);
                order.getOrderShipments()
                        .forEach(shipment -> {
                            shipment.setShipmentStatus(RDProductStatus.CANCELLED);
                            shipment.setPaymentStatus(RDPaymentStatus.REFUNDED_INITIATED);
                            orderShipmentRepository.save(shipment);
                            shipment.getOrderShipmentItems().forEach(item -> {
                                productSellerService.updateQuantityOfProduct(item,"add");
                                item.setShipmentItemStatus(RDProductStatus.CANCELLED);
                                item.setPaymentItemStatus(RDPaymentStatus.REFUNDED_INITIATED);
                                orderShipmentItemRepository.save(item);
                            });
                        });
                orderRepository.save(order);
                try {
                    return razorpayService.refundPayment(order, "The order was canceled by the buyer");
                } catch (Exception e) {
                    logger.error("Exception in refund razor pay with shipment id" + order.getOrderId(), e);

                }
                return true;
            } else {
                order.setOrderStatus(RDProductStatus.CANCELLED);
                order.setPaymentStatus(RDPaymentStatus.CANCELLED);
                order.getOrderShipments()
                        .forEach(shipment -> {
                            shipment.setShipmentStatus(RDProductStatus.CANCELLED);
                            shipment.setPaymentStatus(RDPaymentStatus.CANCELLED);
                            orderShipmentRepository.save(shipment);
                            shipment.getOrderShipmentItems().forEach(item -> {
                                productSellerService.updateQuantityOfProduct(item,"add");
                                item.setShipmentItemStatus(RDProductStatus.CANCELLED);
                                item.setPaymentItemStatus(RDPaymentStatus.CANCELLED);
                                orderShipmentItemRepository.save(item);
                            });
                        });
                orderRepository.save(order);
                return true;
            }
        } catch (Exception e) {
            logger.error("Error in cancelOrder", e);
        }
        return false;
    }


    private boolean canCancel(RDProductStatus orderStatus, Instant lastCancellationDate) {
        if (orderStatus == RDProductStatus.DISPATCHED || orderStatus == RDProductStatus.DELIVERED
                || orderStatus == RDProductStatus.RETURNED || orderStatus == RDProductStatus.REFUNDED || orderStatus == RDProductStatus.CANCELLED
                || orderStatus == RDProductStatus.PAYMENT_FAILED) {
            return false;
        }
        Instant currentDate = Instant.now();
        if (lastCancellationDate == null) {
            return true;
        }
        if (currentDate.isAfter(lastCancellationDate)) {
            return false;
        }
        return true;
    }


    @Override
    public RDOrderShipment findOrderShipmentByDeliveryServiceOrderId(String orderId) {
        Optional<RDOrderShipment> orderShipment = orderShipmentRepository.findByDeliveryServiceOrderId(orderId);
        return orderShipment.orElse(null);
    }

    @Override
    public JSONObject createDeliveryServiceOrder(String shippingId, Instant pickupDateTime) throws RazorpayException, JsonProcessingException {
        RDOrderShipment shipment = orderShipmentRepository.findByShipmentId(shippingId);
        IRDDeliveryService deliveryService = getDeliveryService(shipment);
        return deliveryService.createOrder(shipment, pickupDateTime);
    }

    @Override
    public IRDDeliveryService getDeliveryService(RDOrderShipment shipment) {
        RDDeliveryServices deliveryServices = shipment.getDeliveryServices();
        return deliveryServiceFactory.getService(deliveryServices);
    }

    //user place order
    @Transactional
    @Override
    public String placeOrder(HttpServletRequest request, String paymentType, Long addressId) {
        try {
            String partnerName = headerService.getPartner();
            Optional<RDUser> userEntity = userRepository.findByVerifiedMobileNumberAndPartner(CommonUtils.getUserName(), partnerName);
            if (userEntity.isEmpty()) {
                throw new RDBaseException("Unauthorized", HttpStatus.UNAUTHORIZED.value());
            }

            RDUser user = userEntity.get();
            List<Long> cartIds = new ArrayList<>();
            RDOrder order = createOrder(user, addressId, paymentType);
            order.setRequestDomain(CommonUtils.getDomain(request));
            order = orderRepository.save(order);

            List<RDOrderShipment> orderShipments = new ArrayList<>();

            List<Object[]> partnerProductVariantSellersData = partnerProductVariantSellerService.findAllUserCartProductByUserAndPartner(user, partnerName);
            if (partnerProductVariantSellersData != null && !partnerProductVariantSellersData.isEmpty()) {
                List<RDProductVariantResponseDto> productVariantResponseDtos = new ArrayList<>();
                RDDeliveryServices deliveryServiceName = null;
                Double overallProductsAmount = 0.0;
                Double overallShippingCost = 0.0;
                Double overallPaidAmount = 0.0;

                RDUserAddress userAddress = null;
                Integer deliveryPinCode = null;
                boolean isServiceAvailable = false;
                IRDDeliveryService deliveryService = null;

                // check for address validity
                if (CommonUtils.isValidLong(addressId) && user.getAddresses() != null) {
                    for (RDUserAddress address : user.getAddresses()) {
                        if (address.getId().equals(addressId)) {
                            userAddress = address;
                            deliveryPinCode = CommonUtils.getInteger(userAddress.getPinCode());
                            break;
                        }
                    }
                }

                if (userAddress == null) {
                    throw new RDBaseException("User address does not match", HttpStatus.BAD_REQUEST.value());
                }

                Map<Long, JSONObject> productShippingDetails = new HashMap<>();
                Map<Long, List<RDOrderShipmentItem>> shipmentItems = new HashMap<>();

                //user cart data
                for (Object[] dataObj : partnerProductVariantSellersData) {
                    Long cartId = ((Number) dataObj[0]).longValue();
                    Integer quantityBuy = (Integer) dataObj[1];
                    Long productId = ((Number) dataObj[2]).longValue();
                    Long variantId = ((Number) dataObj[3]).longValue();
                    Double productPrice = ((Number) dataObj[4]).doubleValue();

                    Integer quantity = quantityBuy;
                    UUID productCode = null;
                    if (dataObj[5] instanceof byte[]) {
                        byte[] uuidBytes = (byte[]) dataObj[5];
                        ByteBuffer byteBuffer = ByteBuffer.wrap(uuidBytes);
                        long mostSigBits = byteBuffer.getLong();
                        long leastSigBits = byteBuffer.getLong();
                        productCode = new UUID(mostSigBits, leastSigBits);
                    } else {
                        throw new ClassCastException("Expected a byte array for UUID conversion.");
                    }

                    boolean isReturnAvailable = (Boolean) dataObj[6];
                    boolean isExchangeAvailable = (Boolean) dataObj[7];
                    double sellerPrice = ((Number) dataObj[8]).doubleValue();

                    long sellerId = ((Number) dataObj[9]).longValue();
                    RDSeller seller = sellerService.findById(sellerId);
                    //check if service available
                    if (!isServiceAvailable && CommonUtils.isValidInteger(deliveryPinCode)) {
                        deliveryService = deliveredAvailabilityService.getInstance(variantId, deliveryPinCode, quantity);
                        if (deliveryService != null) {
                            isServiceAvailable = true;
                            deliveryServiceName = deliveryService.getDeliveryServiceType();
                        }

                    }
                    RDProductPriceShareDto productPriceShareDto = RDPriceCalculator.calculatePrice(productPrice * quantityBuy, sellerPrice * quantityBuy, paymentType, seller,deliveryServiceName);
                    //end
                    double deliveryBearableAmount = productPriceShareDto.getShippingCostAmount();
                    Double shopProfit = productPriceShareDto.getShopProfit();
                    Double shopperceProfit = productPriceShareDto.getShopperceProfit();
                    double deliveryBearableAmountPerItem = deliveryBearableAmount;
                    //total products of a shipment price
                    Double totalProductsPrice = 0.0;



                    Optional<RDProductVariant> productVariant = productVariantRepository.findById(variantId);
                    if (productVariant.isPresent()) {
                        RDProductVariant variant = productVariant.get();
                        RDProductVariantResponseDto productVariantResponseDto = dataConverter.convertToDto(variant, RDProductVariantResponseDto.class);
                        productVariantResponseDto.setPrice(productPrice);

                        //get basic details of product
                        if (userAddress != null && isServiceAvailable) {
                            Double weight = variant.getShippingWeight() * quantityBuy;
                            if (weight == null) {
                                weight = 0.5;
                            }
                            Integer breadth = variant.getPackageBreadth();
                            if (breadth == null) {
                                breadth = 0;
                            }
                            Integer height = variant.getPackageHeight();
                            if (height == null) {
                                height = 0;
                            }
                            Integer length = variant.getPackageLength();
                            if (length == null) {
                                length = 0;
                            }

                            //make products group based on the seller
                            JSONObject obj = null;
                            if (productShippingDetails.containsKey(sellerId)) {
                                obj = productShippingDetails.get(sellerId);
                                weight += obj.getDouble("weight");
                                breadth += obj.getInt("breadth");
                                height += obj.getInt("height");
                                quantity += obj.getInt("quantity");
                                length += obj.getInt("length");
                                deliveryBearableAmount += obj.getInt("deliveryBearableAmount");
                                totalProductsPrice = obj.getDouble("totalProductsPrice");
                                RDOrderShipmentItem shipmentItem = new RDOrderShipmentItem(partnerName,
                                        (productPrice * quantityBuy), productId, variantId, productPrice,
                                        sellerPrice * quantityBuy, variant.getProduct().getGst(), quantityBuy, null,
                                        isReturnAvailable, isExchangeAvailable, order.getOrderStatus(), order.paymentStatus, deliveryBearableAmountPerItem, productPriceShareDto.getPaymentGatewayChargeAmount(), shopProfit, shopperceProfit);

                                List<RDOrderShipmentItem> items = shipmentItems.get(sellerId);
                                items.add(shipmentItem);
                                shipmentItems.put(sellerId, items);
                            } else {
                                obj = new JSONObject();
                                RDOrderShipmentItem shipmentItem = new RDOrderShipmentItem(partnerName,
                                        (productPrice * quantityBuy), productId, variantId, productPrice,
                                        sellerPrice * quantityBuy, variant.getProduct().getGst(), quantityBuy, null,
                                        isReturnAvailable, isExchangeAvailable, order.getOrderStatus(), order.paymentStatus, deliveryBearableAmountPerItem, productPriceShareDto.getPaymentGatewayChargeAmount(), shopProfit, shopperceProfit);

                                List<RDOrderShipmentItem> items = new ArrayList<>();
                                items.add(shipmentItem);
                                shipmentItems.put(sellerId, items);
                            }
                            obj.put("weight", weight);
                            obj.put("breadth", breadth);
                            obj.put("height", height);
                            obj.put("quantity", quantity);
                            obj.put("length", length);
                            obj.put("deliveryBearableAmount", deliveryBearableAmount);
                            productPrice *= quantityBuy;

                            totalProductsPrice += productPrice;
                            obj.put("totalProductsPrice", totalProductsPrice);
                            productShippingDetails.put(sellerId, obj);


                        } else {
                            overallProductsAmount += (productPrice * quantity);
                            overallPaidAmount += overallProductsAmount;
                        }

                        productVariantResponseDto.setProductId(productId);
                        productVariantResponseDto.setSelectedQuantity(quantity);
                        productVariantResponseDto.setCartId(cartId);
                        productVariantResponseDto.setSellers(null);
                        productVariantResponseDto.setProductCode(productCode);
                        productVariantResponseDtos.add(productVariantResponseDto);
                    }
                    cartIds.add(cartId);
                }

                if (!productShippingDetails.isEmpty()) {
                    for (Map.Entry<Long, JSONObject> productDetail : productShippingDetails.entrySet()) {
                        Long sellerId = productDetail.getKey();

                        JSONObject obj = productShippingDetails.get(sellerId);
                        Double weight = obj.getDouble("weight");
                        Integer breadth = obj.getInt("breadth");
                        Integer height = obj.getInt("height");
                        Integer quantity = obj.getInt("quantity");
                        Integer length = obj.getInt("length");
                        double deliveryBearableAmount = obj.getInt("deliveryBearableAmount");
                        Double totalProductsPrice = obj.getDouble("totalProductsPrice");

                        Optional<RDSeller> sellerEntity = sellerRepository.findById(sellerId);
                        if (sellerEntity.isEmpty()) {
                            throw new RDBaseException("Seller does not match", HttpStatus.BAD_REQUEST.value());
                        }
                        RDSeller seller = sellerEntity.get();
                        Double actualDeliveryServiceCostValue = deliveryService.getOrderServiceLowestRate(deliveryPinCode, weight, length, breadth, height, Integer.parseInt(seller.getPostalCode()), !order.isOnlinePayment());
                        Double shippingCost = 0.0;
                        Double actualDeliveryPerItem = 0.0;
                        if (actualDeliveryServiceCostValue != null && actualDeliveryServiceCostValue != Double.MAX_VALUE) {
                            try {
                                shippingCost = actualDeliveryServiceCostValue;
                                shippingCost -= deliveryBearableAmount;
                                if (shippingCost < 0) {
                                    shippingCost = 0.0;
                                }
                                overallShippingCost += shippingCost;
                                actualDeliveryPerItem = actualDeliveryServiceCostValue / quantity;

                            } catch (Exception e) {
                                logger.error("Error in delivery service rate ", e);
                            }
                        }
                        overallProductsAmount += totalProductsPrice;

                        //create shipment
                        Instant estimatedTime = Instant.now().plus(10, ChronoUnit.DAYS);

                        RDOrderShipment shipment = new RDOrderShipment(
                                partnerName, CommonUtils.getUniqueId(), totalProductsPrice,
                                shippingCost, order, seller,
                                estimatedTime, null, false, false,
                                quantity, null, null, null,
                                order.getOrderStatus(), order.paymentStatus);
                        shipment.setDeliveryServices(deliveryServiceName);


                        orderShipmentRepository.save(shipment);

                        List<RDOrderShipmentItem> items = shipmentItems.get(sellerId);
                        Double finalActualDeliveryPerItem = actualDeliveryPerItem;
                        items = items.stream()
                                .map(item -> {
                                    item.setOrderShipment(shipment);
                                    Integer totalGST = item.getGstPercentage().intValue() + 100;
                                    Double productUnitPrice = (item.getPrice() / totalGST) * 100;
                                    Double roundUnitPrice = CommonUtils.roundDecimalsToTwoPlaces(productUnitPrice);
                                    item.setUnitPrice(roundUnitPrice);
                                    Double netAmount = productUnitPrice * item.getQuantity();
                                    Double roundNetAmount = CommonUtils.roundDecimalsToTwoPlaces(netAmount);
                                    item.setNetAmount(roundNetAmount);
                                    double actualDeliveryCost = finalActualDeliveryPerItem * item.getQuantity();
                                    Double gstAmount = item.getTotalPrice() - netAmount;
                                    item.setGstAmount(CommonUtils.roundDecimalsToTwoPlaces(gstAmount));

                                    if (item.getBearableAmount() != null) {
                                        double shippingCostPerItem = actualDeliveryCost - item.getBearableAmount();
                                        if (shippingCostPerItem < 0) {
                                            item.setBearableAmount(actualDeliveryCost);
                                            shippingCostPerItem = 0.0;
                                        }
                                        if (item.getOrderShipment().getOrder().isOnlinePayment()) {
                                            double razorPayChargeForDelivery = shippingCostPerItem * (RDPriceCalculator.ONLINE_PAYMENT_CHARGE / 100);
                                            double razorPayAmount = item.getRazorpayCost();
                                            razorPayAmount += razorPayChargeForDelivery;
                                            item.setRazorpayCost(razorPayAmount);
                                        }
                                        item.setShippingCost(shippingCostPerItem);
                                        Double finalPriceOfItemIncludingDelivery = item.getTotalPrice() + shippingCostPerItem;
                                        item.setFinalPrice(finalPriceOfItemIncludingDelivery);
                                        Double shopperceDocumentedAmount = finalPriceOfItemIncludingDelivery - item.getSellerPrice();
                                        item.setShopperceDocumented(shopperceDocumentedAmount);
                                        Double shopperceActualAmount = shopperceDocumentedAmount - item.getRazorpayCost();
                                        item.setShopperceActualAmount(CommonUtils.roundDecimalsToTwoPlaces(shopperceActualAmount));
                                        item.setShopperceLogistics(CommonUtils.roundDecimalsToTwoPlaces(actualDeliveryCost));
                                        shopperceActualAmount -= actualDeliveryCost;
                                        RDPartner partner = partnerRepository.findByPartner(item.getPartner());
                                        if (item.getShopperceProfit() == null) {
                                            Double shopProfitAmount = shopperceActualAmount * (partner.getProfitSharePercentage()) / 100;
                                            item.setShopperceProfit(shopperceActualAmount - shopProfitAmount);
                                            item.setShopProfit(shopProfitAmount);
                                        }

                                    }

                                    return item;
                                }).collect(Collectors.toList());
                        orderShipmentItemRepository.saveAll(items);
                        shipment.setOrderShipmentItems(items);
                        orderShipmentRepository.save(shipment);
                        orderShipments.add(shipment);
                    }
                }

                overallPaidAmount = overallProductsAmount;
                if (overallShippingCost > 0) {
                    overallPaidAmount = overallPaidAmount + overallShippingCost;
                }
                order.setTotalShippingCost(overallShippingCost);
                order.setTotalProductsAmount(overallProductsAmount);
                order.setTotalAmount(overallPaidAmount);
            }

            order.setOrderShipments(orderShipments);
            String orderId = null;
            if (order.isOnlinePayment()) {
                orderId = createRazorPayOrderAndPaymentOptions(order);
            } else {
                orderId = "order_" + CommonUtils.getUniqueId();
                IRDDeliveryService deliveryService = getDeliveryService(orderShipments.getFirst());
                RDDeliveryServices deliveryServiceName = deliveryService.getDeliveryServiceType();
                if(RDDeliveryServices.DELHIVERY.equals(deliveryServiceName) && order.getTotalProductsAmount() <= 2000){
                    order.setOverallCodCharge(RDPriceCalculator.CODE_CHARGE);
                    order.setTotalAmount(order.getTotalAmount() + RDPriceCalculator.CODE_CHARGE);
                    int shipmentSize = order.getOrderShipments().size();
                    double additionalShippingCostPerShipment = RDPriceCalculator.CODE_CHARGE/shipmentSize;
                    for(RDOrderShipment shipment : order.getOrderShipments()) {
                        shipment.setCodChargePerShipment(additionalShippingCostPerShipment);
                        orderShipmentRepository.save(shipment);
                        int totalItems = shipment.getOrderShipmentItems().size();
                        double additionalShippingCostPerItem = additionalShippingCostPerShipment/ totalItems;
                        shipment.getOrderShipmentItems().forEach(shipmentItem -> {
                            shipmentItem.setCodChargePerItem(additionalShippingCostPerItem);
                            shipmentItem.setFinalPrice(shipmentItem.getFinalPrice() + additionalShippingCostPerItem);
                            orderShipmentItemRepository.save(shipmentItem);
                        });
                    }


                }
            }
            order.setOrderId(orderId);

            if (order.isOnlinePayment()) {
                order.setCartIds(cartIds);
            } else {
                userCartRepository.deleteAllByIdInBatch(cartIds);
            }
            orderRepository.save(order);

            if (!order.isOnlinePayment()) {
                sendConfirmOrderPendingMessage(order);
            }
            return orderId;
        } catch (Exception e) {
            logger.error("Error in place order", e);
        }
        return null;
    }

    @Override
    public void sendConfirmOrderPendingMessage(RDOrder order) {
        String partnerName = headerService.getPartner();
        RDUser user = order.getUser();
        RDPaymentMode paymentMode = order.isOnlinePayment() ? RDPaymentMode.ONLINE : RDPaymentMode.COD;
        messageService.sendOrderConfirmationPendingMessage(user.getMobileNumber(), order.getTotalAmount(), paymentMode, partnerName);
        try {
            emailSendingService.sendOrderArrivalEmailToAdmin(order);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public JSONObject returnOrExchangeOrder(String shippingId, Instant pickupDateTime) {
        RDOrderShipment shipment = orderShipmentRepository.findByShipmentId(shippingId);
        IRDDeliveryService deliveryService = getDeliveryService(shipment);
        return deliveryService.returnOrder(shipment, pickupDateTime);
    }
}