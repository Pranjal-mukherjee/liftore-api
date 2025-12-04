package com.liftore.apis.service;

import com.liftore.apis.dto.user.address.RDUserAddressRequestDto;
import com.liftore.apis.entity.RDUserAddress;

import java.util.List;
import java.util.Optional;

public interface IRDUserAddressService {
    Optional<RDUserAddress> findById(long id);
    List<RDUserAddress> findAll();
    RDUserAddress save(RDUserAddress address);
    RDUserAddress save(RDUserAddressRequestDto address);
    RDUserAddress update(Long id, RDUserAddressRequestDto address);
    void deleteById(long id);
}
