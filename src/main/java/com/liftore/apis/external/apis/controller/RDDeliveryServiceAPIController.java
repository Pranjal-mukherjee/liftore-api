package com.liftore.apis.external.apis.controller;

import com.liftore.apis.external.apis.service.IRDDeliveredAvailabilityService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name = "Partner")
@SecurityRequirement(name = "Token")
@Tag(name = "Delivery Service API")
public class RDDeliveryServiceAPIController {
    private final IRDDeliveredAvailabilityService deliveryService;

    public RDDeliveryServiceAPIController(IRDDeliveredAvailabilityService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping("/public/delivery-service-availability")
    public ResponseEntity<Boolean> getServiceAbility(HttpServletRequest request) {
        return ResponseEntity.ok(deliveryService.orderServiceAbility(request));
    }
}
