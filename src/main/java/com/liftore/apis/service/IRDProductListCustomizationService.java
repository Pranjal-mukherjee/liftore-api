package com.liftore.apis.service;

import com.liftore.apis.dto.pagelayout.RDProductListCustomizationRequestDto;
import com.liftore.apis.entity.RDProductListCustomization;
import com.liftore.apis.enums.RDPage;

import java.util.List;
import java.util.Optional;

public interface IRDProductListCustomizationService {

    RDProductListCustomization save(RDProductListCustomizationRequestDto requestDto);

    List<RDProductListCustomization> findAllByPartner();

    List<RDProductListCustomization> findAll();

    Optional<RDProductListCustomization> findAllByKeyNameAndPageAndPartner(String keyName, RDPage page, String partnerName);

    RDProductListCustomization save(RDProductListCustomization pageLayoutCustomization);

    List<RDProductListCustomization> saveAll(List<RDProductListCustomizationRequestDto> productListCustomizationRequestDtos);
}
