package com.liftore.apis.external.apis.serviceimpl;

import com.liftore.apis.enums.RDDeliveryServices;
import com.liftore.apis.external.apis.service.IRDDeliveryService;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class RDDeliveryServiceFactory {
   private final Map<RDDeliveryServices, IRDDeliveryService> serviceMap = new HashMap<>();

    public RDDeliveryServiceFactory(List<IRDDeliveryService> deliveryServiceList) {
        deliveryServiceList.forEach(deliveryService -> {
            RDDeliveryServices deliveryServiceType = deliveryService.getDeliveryServiceType();
            serviceMap.put(deliveryServiceType, deliveryService);
        });
    }
    public IRDDeliveryService getService(RDDeliveryServices deliveryServiceType) {
        return serviceMap.get(deliveryServiceType);
    }
}
