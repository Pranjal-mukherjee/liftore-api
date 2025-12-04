package com.liftore.apis.service;

import com.liftore.apis.dto.filter.RDFilterAttributePropertyDto;
import com.liftore.apis.dto.product.RDProductBasicInfoDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IRDSearchService {
    List<RDFilterAttributePropertyDto> searchFilters(String searchKey);

    Page<RDProductBasicInfoDto> searchProducts(HttpServletRequest request);
}
