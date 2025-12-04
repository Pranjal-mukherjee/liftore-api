package com.liftore.apis.external.apis.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.external.apis.service.IRDDeliveredAvailabilityService;
import com.liftore.apis.external.apis.service.IRDDeliveryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class RDDeliveryAvailabilityService implements IRDDeliveredAvailabilityService {

    private final RDDelhiveryDeliveryService delhiveryDeliveryService;

    private final RDShiprocketDeliveryService shiprocketDeliveryService;

    public RDDeliveryAvailabilityService(RDDelhiveryDeliveryService delhiveryDeliveryService,  RDShiprocketDeliveryService shiprocketDeliveryService) {
        this.delhiveryDeliveryService = delhiveryDeliveryService;
        this.shiprocketDeliveryService = shiprocketDeliveryService;
    }

    @Override
    public Boolean orderServiceAbility(HttpServletRequest request) {
        Long variantId = CommonUtils.getLong(request.getParameter("variantId"));
        Integer deliveryPostcode = CommonUtils.getInteger(request.getParameter("pincode"));
        Integer quantity = CommonUtils.getInteger(request.getParameter("quantity"));
        IRDDeliveryService deliveryService = getInstance(variantId, deliveryPostcode, quantity);
        return deliveryService != null;
    }

    @Override
    public IRDDeliveryService getInstance(Long variantId, Integer deliveryPostcode, Integer quantity) {
        Boolean delhiveryService = delhiveryDeliveryService.orderServiceAbility(variantId,deliveryPostcode,quantity);
        if (delhiveryService) {
            return delhiveryDeliveryService;
        }
        Boolean shipRocketService = shiprocketDeliveryService.orderServiceAbility(variantId,deliveryPostcode,quantity);
        if (shipRocketService) {
            return shiprocketDeliveryService;
        }
        return null;
    }
}
