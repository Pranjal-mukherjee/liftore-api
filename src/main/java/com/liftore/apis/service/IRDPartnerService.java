package com.liftore.apis.service;

import com.liftore.apis.base.IRDBaseService;
import com.liftore.apis.dto.category.RDCategoryResponseDto;
import com.liftore.apis.dto.partner.RDPartnerBasicDetailDto;
import com.liftore.apis.dto.partner.RDPartnerCreationProductRequestDto;
import com.liftore.apis.dto.partner.RDPartnerRequestDto;
import com.liftore.apis.dto.partner.RDPartnerResponseDto;
import com.liftore.apis.dto.product.RDPartnerCreationProductResponseDto;
import com.liftore.apis.entity.RDPartner;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface IRDPartnerService extends IRDBaseService<RDPartner, Long> {
    Page<RDPartner> findAll(Integer pageNo, Integer size, String searchString);

    RDPartnerResponseDto findDtoById(Long id);

    RDPartner save(RDPartnerRequestDto partner);

    RDPartnerResponseDto update(Long id, RDPartnerRequestDto partnerDto);

    void hideProductsFromPartner(List<Long> productIds, String partnerName);

    void createPartnerProducts(RDPartnerRequestDto partnerDto, String partnerName, List<Long> newProductIds);

    RDPartner findByMobileNumber(String mobileNumber);

    RDPartner findByEmail(String email);

    RDPartner findByPartner(String partnerName);

    Page<RDCategoryResponseDto> findAllCategoriesBySellers(List<Long> sellerIds, Integer pageNo, Integer size);

    Page<RDPartnerCreationProductResponseDto> findAllProductsByCategoriesAndSellers(RDPartnerCreationProductRequestDto productRequestDto, Integer pageNo, Integer size);

    RDPartnerBasicDetailDto findByDomain(String domain);
}
