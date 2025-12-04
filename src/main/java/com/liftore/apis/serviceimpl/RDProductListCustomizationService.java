package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.pagelayout.RDProductListCustomizationRequestDto;
import com.liftore.apis.entity.RDProductListCustomization;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDProductListCustomizationRepository;
import com.liftore.apis.service.IRDProductListCustomizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;
@Service
public class RDProductListCustomizationService implements IRDProductListCustomizationService {

    private final RDProductListCustomizationRepository productListCustomizationRepository;
    private final DataConverter dataConverter;
    private final RDHeaderService headerService;
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    public RDProductListCustomizationService(RDProductListCustomizationRepository productListCustomizationRepository, DataConverter dataConverter, RDHeaderService headerService, RedisTemplate<String, String> redisTemplate) {
        this.productListCustomizationRepository = productListCustomizationRepository;
        this.dataConverter = dataConverter;
        this.headerService = headerService;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public RDProductListCustomization save(RDProductListCustomizationRequestDto requestDto) {
        RDProductListCustomization pageLayoutCustomization = dataConverter.convertToEntity(requestDto, RDProductListCustomization.class);
        String partnerName = headerService.getPartner();
        String keyName = pageLayoutCustomization.getKeyName();
        Optional<RDProductListCustomization> existingLayoutCustomization = productListCustomizationRepository.findByKeyNameAndPartnerAndPage(keyName, requestDto.getPage(), partnerName);
        if (existingLayoutCustomization.isPresent()) {
            throw new RDBaseException("Key name '" + keyName + "' is already created it should be unique", HttpStatus.CONFLICT.value());
        }
        pageLayoutCustomization.setPartner(partnerName);
        return productListCustomizationRepository.save(pageLayoutCustomization);
    }

    @Override
    public List<RDProductListCustomization> findAllByPartner() {
        String partnerName = headerService.getPartner();
        return productListCustomizationRepository.findAllByPartner(partnerName);
    }

    @Override
    public List<RDProductListCustomization> findAll() {
        return productListCustomizationRepository.findAll();
    }

    @Override
    public Optional<RDProductListCustomization> findAllByKeyNameAndPageAndPartner(String keyName, RDPage page, String partnerName) {
        return productListCustomizationRepository.findByKeyNameAndPartnerAndPage(keyName, page, partnerName);
    }

    @Override
    public RDProductListCustomization save(RDProductListCustomization pageLayoutCustomization) {
        return productListCustomizationRepository.save(pageLayoutCustomization);
    }

    @Override
    public List<RDProductListCustomization> saveAll(List<RDProductListCustomizationRequestDto> productListCustomizationRequestDtos) {
        List<RDProductListCustomization> pageLayoutCustomizations = new ArrayList<>();
        productListCustomizationRequestDtos.forEach(pcr -> {

            RDProductListCustomization pageLayoutCustomization = null;
            String partnerName = headerService.getPartner();
            String keyName = pcr.getKeyName();
            RDPage page = pcr.getPage();
            String redisKey = keyName + "::" + partnerName;
            redisTemplate.opsForValue().set(redisKey, pcr.getProductIds());
            Optional<RDProductListCustomization> existingLayoutCustomization = productListCustomizationRepository.findByKeyNameAndPartnerAndPage(keyName, page, partnerName);
            pageLayoutCustomization = existingLayoutCustomization.orElseGet(RDProductListCustomization::new);
            pageLayoutCustomization.setKeyName(keyName);
            pageLayoutCustomization.setProductIds(pcr.getProductIds());
            pageLayoutCustomization.setPartner(partnerName);
            pageLayoutCustomization.setPage(page);
            pageLayoutCustomizations.add(pageLayoutCustomization);
            productListCustomizationRepository.save(pageLayoutCustomization);
        });
        return pageLayoutCustomizations;
    }
}