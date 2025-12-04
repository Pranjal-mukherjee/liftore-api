package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.enums.RDConfigName;
import com.liftore.apis.enums.RDMessageTemplateType;
import com.liftore.apis.enums.RDPaymentMode;
import com.liftore.apis.payment.order.RDOrder;
import com.liftore.apis.service.IRDConfigService;
import com.liftore.apis.service.IRDMessageService;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class RDMessageService implements IRDMessageService {
    private final Logger logger = LoggerFactory.getLogger(RDMessageService.class);

    private final RestTemplate restTemplate;
    private final IRDConfigService configService;
    private final RDHeaderService headerService;

    public RDMessageService(RestTemplate restTemplate, IRDConfigService configService, RDHeaderService headerService) {
        this.restTemplate = restTemplate;
        this.configService = configService;
        this.headerService = headerService;
    }

    @Override
    public void sendConfirmOrderMessage(RDOrder order) {
        String partnerName = order.getPartner();
        RDUser user = order.getUser();
        RDPaymentMode paymentMode = order.isOnlinePayment() ? RDPaymentMode.ONLINE : RDPaymentMode.COD;
        String estimatedDeliveryDate = CommonUtils.getFormatedDate(Instant.now().plus(10, ChronoUnit.DAYS), null, null, null);
        sendOrderConfirmationMessage(user.getMobileNumber(), order.getOrderId(), estimatedDeliveryDate, partnerName);
    }

    @Override
    public boolean sendOTPMessage(String mobileNumber, String otpString, RDMessageTemplateType type) {
        String shopName = configService.getConfig(headerService.getPartner(), RDConfigName.GET_SHOP_NAME, "Shopperce");
        String message = "Welcome to " + shopName + " powered by Shopperce! Your " + type.getDisplayName() + " OTP is " + otpString + ". This OTP will be valid for 10 minutes. Do not share it with anyone.";
        return sendMessage(mobileNumber, message);
    }


    @Override
    public boolean sendOrderConfirmationPendingMessage(String mobileNumber, Double amount, RDPaymentMode paymentMode, String partnerName) {
        String shopName = configService.getConfig(partnerName, RDConfigName.GET_SHOP_NAME, "Shopperce");
        String message = "Thanks for shopping with " + shopName + " powered by Shopperce! Your payment of INR " + amount + " via " + paymentMode.name() + " has been accepted. Your order confirmation is pending. We will inform you soon once it's confirmed.";
        return sendMessage(mobileNumber, message);
    }

    @Override
    public boolean sendOrderConfirmationMessage(String mobileNumber, String orderId, String tentativeDeliveryDate, String partnerName) {
        String shopName = configService.getConfig(partnerName, RDConfigName.GET_SHOP_NAME, "Shopperce");
        String message = "Thanks for shopping with " + shopName + " powered by Shopperce! Your order " + orderId + " is confirmed. The tentative delivery date is " + tentativeDeliveryDate + ". Once dispatched, details will be shared.";
        return sendMessage(mobileNumber, message, partnerName);

    }

    @Nullable
    private boolean sendMessage(String mobileNumber, String message) {
        return sendMessage(mobileNumber, message, null);
    }

    @Nullable
    private boolean sendMessage(String mobileNumber, String message, String partnerName) {

        try {
            if (!CommonUtils.isValidString(partnerName)) {
                partnerName = headerService.getPartner();
            }
            String username = configService.getConfig(partnerName, RDConfigName.GET_SHOPPERCE_SMS_SERVICE_USERNAME, "2000250043");
            String password = configService.getConfig(partnerName, RDConfigName.GET_SHOPPERCE_SMS_SERVICE_PASSWORD, "QzGARVjW");
            String messageServiceURL = configService.getConfig(partnerName, RDConfigName.GET_SHOPPERCE_SMS_SERVICE_URL, "https://enterprise.smsgupshup.com/GatewayAPI/rest");

            String url = messageServiceURL + "?userid=" + username + "&password=" + password + "&method=sendMessage&v=1.1&msg_type=TEXT&send_to=" + mobileNumber + "&msg=" + message + "&auth_scheme=PLAIN";

            // Make the GET request and handle the response
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            // Check if the response status is 2xx (success)
            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Message {} API: success {}", message, response.getBody());
                logger.info("\nURL {}", url);
                return true;
            } else {
                logger.info("Message API: failed. Status code: " + response.getStatusCode());
            }
        } catch (Exception e) {
            logger.error("Exception- Message API: " + e.getMessage());
        }
        return false;
    }
}