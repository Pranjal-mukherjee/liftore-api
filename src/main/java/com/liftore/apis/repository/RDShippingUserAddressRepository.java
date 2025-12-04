package com.liftore.apis.repository;

import com.liftore.apis.entity.RDBillingUserAddress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RDShippingUserAddressRepository extends JpaRepository<RDBillingUserAddress,Long> {
}
