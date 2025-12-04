package com.liftore.apis.service;

import com.liftore.apis.dto.user.cart.RDUserCartDetailResponseDto;
import com.liftore.apis.dto.user.cart.RDUserCartRequestDto;
import com.liftore.apis.entity.RDUserCart;

import java.util.List;

public interface IRDUserCartService {

    RDUserCart save(RDUserCartRequestDto cartRequestDto);

    RDUserCart update(Long cartId, RDUserCartRequestDto cartRequestDto);

    void delete(Long id);

    RDUserCartDetailResponseDto findByUser(Long addressId,String paymentType);

    RDUserCartDetailResponseDto saveAll(List<RDUserCartRequestDto> cartRequestDtos);

    RDUserCartDetailResponseDto findAllProductVariantsDetailByCartItems(List<RDUserCartRequestDto> cartRequestDtos);

    Long findByTotalCount();
}