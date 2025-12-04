package com.liftore.apis.service;

import com.liftore.apis.dto.partner.RDPartnerCreationProductRequestDto;
import com.liftore.apis.dto.product.RDPartnerCreationProductResponseDto;
import com.liftore.apis.dto.product.RDProductCategoryDto;
import com.liftore.apis.dto.product.RDProductRequestDto;
import com.liftore.apis.dto.product.RDProductResponseDto;
import com.liftore.apis.entity.RDProduct;
import com.liftore.apis.entity.RDProductVariant;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IRDProductService {
    RDProduct save(RDProductRequestDto product);
    RDProduct save(RDProduct product);

    Optional<RDProduct> findById(long id);

    List<Long> productsByCategory(long categoryId);

    List<RDProductCategoryDto> findAllProductCategories();

    RDProduct findByProductCode(UUID productCode);

    Page<RDProduct> findAll(Integer pageNo, Integer size, String searchString, List<Long> sellerIds);

    List<Long> findAllProductsByCategoriesAndSellers(List<Long> sellerIds, List<Long> categoryIds);

    Page<RDPartnerCreationProductResponseDto> findAllProductsByCategoriesAndSellers(RDPartnerCreationProductRequestDto productRequestDto, Integer pageNo, Integer size);

    RDProductResponseDto update(Long id, RDProductRequestDto productDto);

    List<RDProductVariant> getProductVariantsForReturnAndExchangeProcess(Long productId);

    RDProductResponseDto findProductDtoById(Long id);

    void updateCategoryProductMapping();

    void addBulkPartnerProducts();
}
