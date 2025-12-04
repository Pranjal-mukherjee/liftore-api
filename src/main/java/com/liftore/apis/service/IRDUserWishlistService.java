package com.liftore.apis.service;

import com.liftore.apis.dto.user.wishlist.RDUserWishlistRequestDto;
import com.liftore.apis.dto.user.wishlist.RDUserWishlistResponseDetailDto;
import com.liftore.apis.entity.RDUserWishlist;
import org.springframework.data.domain.PageImpl;

import java.util.List;

public interface IRDUserWishlistService {
    PageImpl<RDUserWishlistResponseDetailDto> findAllWishlistByUser(Integer pageNo, Integer size);

    RDUserWishlist save(RDUserWishlistRequestDto userWishlistRequestDto);

    void delete(Long productId);

    List<Long> findByProduct();
}
