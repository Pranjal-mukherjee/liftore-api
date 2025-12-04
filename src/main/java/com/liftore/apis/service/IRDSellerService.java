package com.liftore.apis.service;

import com.liftore.apis.dto.seller.RDSellerBasicDataDto;
import com.liftore.apis.dto.seller.RDSellerRequestDto;
import com.liftore.apis.entity.RDSeller;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IRDSellerService {
    RDSeller save(RDSellerRequestDto sellerRequestDto);

    RDSeller update(Long id, RDSellerRequestDto sellerRequestDto);

    void delete(Long id);

    RDSeller findById(Long id);

    Page<RDSeller> findAll(Integer pageNo , Integer size , String searchString);

    List<RDSellerBasicDataDto> findAllBasicInfo();

    RDSeller findByEmail(String sellerEmail);

    List<RDSeller> findAllByIdIn(List<Long> sellerIds);
}
