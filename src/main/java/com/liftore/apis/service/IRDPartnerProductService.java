package com.liftore.apis.service;

import com.liftore.apis.dto.category.RDCategoryBasicDataDto;
import com.liftore.apis.dto.partnerproduct.RDPartnerCategoryProductRequestDto;
import com.liftore.apis.dto.partnerproduct.RDPartnerProductBulkImportDto;
import com.liftore.apis.dto.partnerproduct.RDPartnerProductRequestDto;
import com.liftore.apis.dto.product.RDMenuBuilderProductDto;
import com.liftore.apis.dto.product.RDProductBasicInfoDto;
import com.liftore.apis.dto.product.RDProductDetailDto;
import com.liftore.apis.dto.variant.RDProductVariantResponseDto;
import com.liftore.apis.entity.RDCategory;
import com.liftore.apis.entity.RDPartnerProduct;
import com.liftore.apis.entity.RDProduct;
import com.liftore.apis.enums.RDPage;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IRDPartnerProductService {

    Page<RDProductBasicInfoDto> findAllByPopular(Integer pageNo, Integer size);

    Page<RDProductBasicInfoDto> findAllByLatest(Integer pageNo, Integer size);

    RDPartnerProduct save(RDPartnerProductRequestDto partnerProduct);

    RDPartnerProduct save(RDPartnerProduct partnerProduct);

    Page<RDProductBasicInfoDto> findAllByTrending(Integer pageNo, Integer size);

    RDProductBasicInfoDto getProductDetails(RDPartnerProduct partnerProduct, Optional<RDProduct> productEntity);

    RDProductDetailDto findByProductCodeAndPartner(UUID productCode);

    RDPartnerProduct findByProductIdAndPartner(Long productId, String partner);

    Page<RDProductBasicInfoDto> findAllByRecommended(Long categoryId, Integer pageNo, Integer size, Long productId);


    RDMenuBuilderProductDto findAllByCategory(HttpServletRequest request);

    void delete(RDPartnerProduct partnerProduct);

    List<RDProductBasicInfoDto> findAllByKeyNameAndPage(String keyName, RDPage page);

    Page<RDProductBasicInfoDto> findAll(Integer pageNo, Integer size);

    List<RDProductBasicInfoDto> findAllProductsByIds(String productIds);

    Page<RDProductBasicInfoDto> findAllByAd(Integer size, String sortDirection);

    void exportBulkPartnerProducts();

    void saveBulkPartnerProducts(RDPartnerProductBulkImportDto partnerProducts);

    Page<RDProductBasicInfoDto> findAllBySearch(HttpServletRequest request);
}
