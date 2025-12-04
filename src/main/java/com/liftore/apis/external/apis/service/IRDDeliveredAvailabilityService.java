package com.liftore.apis.external.apis.service;

import jakarta.servlet.http.HttpServletRequest;

public interface IRDDeliveredAvailabilityService {
    Boolean orderServiceAbility(HttpServletRequest request);
    IRDDeliveryService getInstance(Long variantId, Integer deliveryPostcode, Integer quantity);
}
