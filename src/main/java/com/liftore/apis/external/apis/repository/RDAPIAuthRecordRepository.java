package com.liftore.apis.external.apis.repository;

import com.liftore.apis.enums.RDAPIServiceType;
import com.liftore.apis.enums.RDDeliveryServiceName;
import com.liftore.apis.external.apis.entity.RDAPIRecordService;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RDAPIAuthRecordRepository extends JpaRepository<RDAPIRecordService,Long> {
    RDAPIRecordService findByServiceNameAndType(RDDeliveryServiceName serviceName, RDAPIServiceType type);
}
