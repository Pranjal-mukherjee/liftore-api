package com.liftore.apis.dashboard.sellerUser.service;

import com.liftore.apis.dashboard.sellerUser.dto.RDSellerUserChangePasswordRequestDto;
import com.liftore.apis.dto.product.RDProductUpdateDashboardDto;
import com.liftore.apis.dashboard.sellerUser.dto.RDSellerUserRequestDto;
import com.liftore.apis.dashboard.sellerUser.entity.RDSellerUser;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IRDSellerUserService {

    RDSellerUser findById(Long id);

    RDSellerUser save(RDSellerUser user);

    RDSellerUser save(RDSellerUserRequestDto user);

    void delete(Long id);

    Page<RDSellerUser> findAllBySellerId(Long sellerId, Integer pageNo, Integer size);

    RDSellerUser update(Long id, RDSellerUserRequestDto userRequestDto);

    void updateProductDetails(@Valid List<RDProductUpdateDashboardDto> productUpdateDashboardDtoList);

    Double getSellerPrice(Double price);

    Double getFinalPrice(Double sellerPrice, Long variantId);

    String changePassword(RDSellerUserChangePasswordRequestDto changePasswordRequestDto);
}