package com.liftore.apis.serviceimpl;


import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.email.RDOrderResponseDto;
import com.liftore.apis.dto.email.RDEmailSendingRequestDto;
import com.liftore.apis.dto.partner.RDPartnerBriefDetailsDto;
import com.liftore.apis.dto.partner.RDPartnerOrderDetailsDto;
import com.liftore.apis.entity.RDPartner;
import com.liftore.apis.entity.RDPartnerDetail;
import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.enums.RDConfigName;
import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.payment.order.*;
import com.liftore.apis.repository.RDPartnerRepository;
import com.liftore.apis.repository.RDProductVariantRepository;
import com.liftore.apis.service.IRDConfigService;
import com.liftore.apis.service.IRDEmailSendingService;
import jakarta.mail.MessagingException;

import jakarta.transaction.Transactional;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class RDEmailSendingService implements IRDEmailSendingService {
    private final DataConverter dataConverter;
    @Value("${spring.mail.username}")
    private String fromEmail;
    @Value("${spring.mail.apikey}")
    private String apiKey;
    private TemplateEngine templateEngine;
    private RDProductVariantRepository productVariantRepository;
    private IRDConfigService configService;
    private RestTemplate restTemplate;
    private final RDPartnerRepository partnerRepository;
    public RDEmailSendingService(TemplateEngine templateEngine,
                                 DataConverter dataConverter, RDProductVariantRepository productVariantRepository, IRDConfigService configService, RestTemplate restTemplate, RDPartnerRepository partnerRepository) {

        this.templateEngine = templateEngine;
        this.dataConverter = dataConverter;
        this.productVariantRepository = productVariantRepository;
        this.configService = configService;

        this.restTemplate = restTemplate;
        this.partnerRepository = partnerRepository;
    }
    public String makeApiCall(String url, String token, Object postmanBody) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Object> requestEntity = new HttpEntity<>(postmanBody.toString(), headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            if (response.getBody() == null) {
                throw new RDBaseException("Order Creation Response is null", HttpStatus.INTERNAL_SERVER_ERROR.value());
            }
            return response.getBody();

        } catch (Exception e) {
            throw new RDBaseException("API call failed: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
    public void sendEmail(RDEmailSendingRequestDto requestDto) throws MessagingException, UnsupportedEncodingException {
        try {
            String url = "https://api.zeptomail.com/v1.1/email";
            String apiKeyToken = configService.getConfig("Shopperce", RDConfigName.GET_SHOPPERCE_ZOHO_MAIL_API_KEY,apiKey);
            JSONObject finalDataJSON = new JSONObject();

            JSONObject address = new JSONObject();
            address.put("address",fromEmail);
            finalDataJSON.put("from",address);
            JSONArray toArray = new JSONArray();
            String[] toList = requestDto.getTo();
            for (String email : toList) {
                JSONObject toAddress = new JSONObject();
                toAddress.put("address", email);

                JSONObject toEmailAddress = new JSONObject();
                toEmailAddress.put("email_address", toAddress);

                toArray.put(toEmailAddress);
            }
            finalDataJSON.put("to",toArray);
            finalDataJSON.put("subject",requestDto.getSubject());
            finalDataJSON.put("htmlbody",requestDto.getBody());
            String res = makeApiCall(url, apiKeyToken, finalDataJSON);
            System.out.println(res);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
    @Transactional
    @Override
    public void sendRejectOrderMail(List<RDOrderShipmentItem> items, RDOrder order, String[] to) throws MessagingException, UnsupportedEncodingException {
        String subject = "Your Order is Unavailable";
        RDOrderResponseDto confirmOrderResponseDto = getOrderResponseDto(items, order);
        setContextAndSendEmail(to,confirmOrderResponseDto,subject,"order","email/order-rejection");
    }

    @Transactional
    @Override
    public void sendConfirmOrderMail(List<RDOrderShipmentItem> items, RDOrder order, String[] to) throws MessagingException, UnsupportedEncodingException {
        String subject = "Your Order is Confirmed";
        RDOrderResponseDto confirmOrderResponseDto = getOrderResponseDto(items, order);
        setContextAndSendEmail(to,confirmOrderResponseDto,subject,"order","email/order-confirmation");
    }

    @NotNull
    private RDOrderResponseDto getOrderResponseDto(List<RDOrderShipmentItem> items, RDOrder order) {
        RDOrderResponseDto confirmOrderResponseDto = new RDOrderResponseDto();
        confirmOrderResponseDto.setOrderId(order.getOrderId());
        confirmOrderResponseDto.setCreatedAt(order.getCreatedAt().toString());
        confirmOrderResponseDto.setShipTo(order.getShipTo());
        AtomicReference<Double> totalAmount = new AtomicReference<>(0.0);
        List<RDOrderShipmentItemDto> itemDto = dataConverter.convertToDtoList(items, RDOrderShipmentItemDto.class);
        itemDto.forEach(item -> {
            Optional<RDProductVariant> productVariantOptional = productVariantRepository.findById(item.getVariantId());
            if (productVariantOptional.isPresent()) {
                RDProductVariant productVariant = productVariantOptional.get();
                item.setTitle(productVariant.getTitle());
            }
            totalAmount.getAndUpdate(current -> current + item.getTotalPrice());
        });
        confirmOrderResponseDto.setTotalAmount(totalAmount.get());
        String time = confirmOrderResponseDto.getCreatedAt();
        List<String> timeList = Arrays.asList(time.split("T"));
        confirmOrderResponseDto.setCreatedAt(timeList.getFirst());
        confirmOrderResponseDto.setItems(itemDto);
        return confirmOrderResponseDto;
    }

    @Transactional
    @Override
    public void sendWelcomeMail(String[] to, String partnerName) throws MessagingException, UnsupportedEncodingException {
        RDPartner partner  = partnerRepository.findByPartner(partnerName);
        String subject = "Welcome To " + partner.getName();
        RDPartnerDetail partnerDetail = partner.getPartnerDetail();
        String url = "https://" + partner.getDomain();
        String imageUrl = "https://shopperce.ai" + (partnerDetail.getLogo()!=null ? partnerDetail.getLogo().getUrl() : "https://shopperce.ai/assets/logo.webp");
        RDPartnerBriefDetailsDto partnerBriefDetailsDto = new RDPartnerBriefDetailsDto();
        partnerBriefDetailsDto.setName(partner.getName());
        partnerBriefDetailsDto.setUrl(url);
        partnerBriefDetailsDto.setImageUrl(imageUrl);
        setContextAndSendEmail(to,partnerBriefDetailsDto,subject,"partner","email/welcome");
    }

    @Transactional
    @Override
    public void sendDeliveredOrderMail(String  partnerName, RDOrderShipment shipment,String[] to) throws MessagingException, UnsupportedEncodingException {
        RDPartner partner  = partnerRepository.findByPartner(partnerName);
        String subject = "Your Order is Delivered";
        RDPartnerDetail partnerDetail = partner.getPartnerDetail();
        String imageUrl = "https://shopperce.ai" +partnerDetail.getLogo().getUrl();
        String url = "https://" + partner.getDomain() + "/account/orders";

        RDPartnerOrderDetailsDto partnerOrderDetailsDto = new RDPartnerOrderDetailsDto();
        partnerOrderDetailsDto.setName(partner.getName());
        partnerOrderDetailsDto.setUrl(url);
        partnerOrderDetailsDto.setImageUrl(imageUrl);
        partnerOrderDetailsDto.setUserName(shipment.getOrder().getShipTo());
        List<RDOrderShipmentItem> orderShipmentItems = shipment.getOrderShipmentItems();
        List<RDOrderShipmentItemDto> items = dataConverter.convertToDtoList(orderShipmentItems, RDOrderShipmentItemDto.class);
        items = items.stream().filter(item -> RDProductStatus.DELIVERED.equals(item.getShipmentItemStatus())).map(item->{
            Optional<RDProductVariant> variant = productVariantRepository.findById(item.getVariantId());
            if (variant.isPresent()) {
                RDProductVariant productVariant = variant.get();
                item.setTitle(productVariant.getTitle());
            }
            return item;
        }).toList();

        partnerOrderDetailsDto.setItems(items);
        setContextAndSendEmail(to, partnerOrderDetailsDto, subject,"order","email/successfull-arrived");
    }

    private void setContextAndSendEmail(String[] to, Object body, String subject, String variableName, String templateName) throws MessagingException, UnsupportedEncodingException {
        Context context = new Context();
        context.setVariable(variableName, body);
        String emailContent = templateEngine.process(templateName, context);
        RDEmailSendingRequestDto emailSendingRequestDto = new RDEmailSendingRequestDto(to, subject, emailContent);
        sendEmail(emailSendingRequestDto);
    }

    @Transactional
    @Override
    public void sendOrderArrivalEmailToAdmin(RDOrder order) throws MessagingException, UnsupportedEncodingException {
        String url = "https://admin.shopperce.ai/orders/list";
        String subject = "Order Arrived:" + order.getOrderId();
        RDAdminOrderMailDto adminOrderMailDto = new RDAdminOrderMailDto();
        adminOrderMailDto.setPartnerName(order.getPartner());
        String time = order.getCreatedAt().toString();
        List<String> timeList = Arrays.asList(time.split("T"));
        adminOrderMailDto.setOrderDate(timeList.getFirst());
        adminOrderMailDto.setCustomerName(order.getShipTo());
        adminOrderMailDto.setUrl(url);
        setContextAndSendEmail(new String[] {"support@shopperce.ai"},adminOrderMailDto,subject,"admin","email/admin-order");
    }
}
