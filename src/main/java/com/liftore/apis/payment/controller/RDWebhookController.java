package com.liftore.apis.payment.controller;

import com.liftore.apis.payment.service.IRDWebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payment/webhooks")
public class RDWebhookController {

    private Logger logger = LoggerFactory.getLogger(RDWebhookController.class);
    private final IRDWebhookService webhookService;

    public RDWebhookController(IRDWebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping("/razorpay")
    public ResponseEntity<String> handleRazorpayWebhook(@RequestBody String payload,
                                                        @RequestHeader("X-Razorpay-Signature") String signature) {
        logger.info("Webhook payload: razorpay {}", payload);
        return ResponseEntity.ok(webhookService.handleWebhook(payload, signature, "Razorpay"));
    }

    @PostMapping("/delivery-service")
    public ResponseEntity<String> handleShiprocketWebhook(@RequestBody String payload, @RequestHeader("x-api-key") String signature) {
        logger.error("Shiprocket Webhook call back {}", payload, signature);
        logger.error("Shiprocket Webhook call back signature {}", signature);
        return ResponseEntity.ok(webhookService.handleWebhook(payload, signature, "Shiprocket"));
    }

    @PostMapping("/delhivery-service")
    public ResponseEntity<String> handleDelhiveryWebhook(@RequestBody String payload, @RequestHeader("x-api-key") String signature) {
        logger.error("Delhivery Webhook call back {}", payload, signature);
        logger.error("Delhivery Webhook call back signature {}", signature);
        return ResponseEntity.ok(webhookService.handleWebhook(payload, signature, "Delhivery"));
    }
}