package com.liftore.apis.service;

import com.liftore.apis.dto.partnerproduct.RDProductSellerRequestDto;
import com.liftore.apis.dto.seller.RDSellerDetailsResponseDto;
import com.liftore.apis.entity.RDProductSeller;
import com.liftore.apis.payment.order.RDOrderShipmentItem;
import org.springframework.data.domain.Page;

public interface IRDProductSellerService {
    RDProductSeller save(RDProductSellerRequestDto productSeller);
    RDProductSeller save(RDProductSeller productSeller);
    RDProductSeller findByProductAndSellerId(Long sellerID,Long productId);

    Page<RDSellerDetailsResponseDto> findSellerDetails(Integer pageNo , Integer size,  String searchString);

    void updateQuantityOfProduct(RDOrderShipmentItem orderShipmentItem, String operation);
}
