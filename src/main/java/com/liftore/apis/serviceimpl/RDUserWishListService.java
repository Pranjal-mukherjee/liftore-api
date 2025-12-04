package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.product.RDProductBasicInfoDto;
import com.liftore.apis.dto.user.wishlist.RDUserWishlistRequestDto;
import com.liftore.apis.dto.user.wishlist.RDUserWishlistResponseDetailDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDPartnerProductRepository;
import com.liftore.apis.repository.RDUserWishListRepository;
import com.liftore.apis.service.IRDPartnerProductService;
import com.liftore.apis.service.IRDProductService;
import com.liftore.apis.service.IRDUserService;
import com.liftore.apis.service.IRDUserWishlistService;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RDUserWishListService implements IRDUserWishlistService {
    private final RDUserWishListRepository wishListRepository;
    private final RDHeaderService headerService;
    private final IRDUserService userService;
    private final IRDProductService productService;
    private final RDPartnerProductRepository partnerProductRepository;
    private final DataConverter dataConverter;
    private final IRDPartnerProductService partnerProductService;

    public RDUserWishListService(RDUserWishListRepository wishListRepository, RDHeaderService headerService, RDUserService userService, IRDProductService productService, RDPartnerProductRepository partnerProductRepository, RDPartnerProductService partnerProductService, DataConverter dataConverter, IRDPartnerProductService partnerProductService1) {
        this.wishListRepository = wishListRepository;
        this.headerService = headerService;
        this.userService = userService;
        this.productService = productService;
        this.partnerProductRepository = partnerProductRepository;
        this.dataConverter = dataConverter;
        this.partnerProductService = partnerProductService1;
    }


    @Override
    public PageImpl<RDUserWishlistResponseDetailDto> findAllWishlistByUser(Integer pageNo, Integer size) {
        RDUser user = userService.findByVerifiedMobileNumber(CommonUtils.getUserName());
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        if (user == null) {
            throw new RDBaseException("User Not found", HttpStatus.NOT_FOUND.value());
        }
        List<RDUserWishlistResponseDetailDto> userWishlistResponseDetailDto = new ArrayList<>();
        List<Object[]> userWishlistProducts = partnerProductRepository.findAllByUserWishlistMap(user, headerService.getPartner(), pageable);
        if (userWishlistProducts != null) {
            for (Object[] userWishlistProduct : userWishlistProducts) {
                try {
                    Long id = (Long) userWishlistProduct[0];
                    RDPartnerProduct partnerProduct = (RDPartnerProduct) userWishlistProduct[1];

                    Optional<RDProduct> productEntity = productService.findById(partnerProduct.getProductId());
                    RDProductBasicInfoDto productBasicInfo = partnerProductService.getProductDetails(partnerProduct, productEntity);
                    RDUserWishlistResponseDetailDto responseDetailDto = new RDUserWishlistResponseDetailDto();
                    responseDetailDto.setId(id);
                    responseDetailDto.setProductBasicInfoDto(productBasicInfo);
                    userWishlistResponseDetailDto.add(responseDetailDto);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            Long totalCount = countUserWishlist();
            int total = totalCount == null ? 0 : totalCount.intValue();
            return new PageImpl<RDUserWishlistResponseDetailDto>(userWishlistResponseDetailDto, CommonUtils.getPageable(pageNo, size), total);
        } else {
            throw new RDBaseException("Exception occurred while fetching wishlist", HttpStatus.BAD_REQUEST.value());
        }
    }

    public long countUserWishlist() {
        RDUser user = userService.findByVerifiedMobileNumber(CommonUtils.getUserName());
        if (user == null) {
            throw new RDBaseException("User Not found", HttpStatus.NOT_FOUND.value());
        }
        return partnerProductRepository.countByUserWishlistMap(user, headerService.getPartner());
    }

    @Override
    public RDUserWishlist save(RDUserWishlistRequestDto userWishlistRequestDto) {

        RDUser user = userService.findByVerifiedMobileNumber(CommonUtils.getUserName());
        if (user == null) {
            throw new RDBaseException("Unauthorized", HttpStatus.UNAUTHORIZED.value());
        }
        RDPartnerProduct partnerProduct = partnerProductRepository.findByProductIdAndPartner(userWishlistRequestDto.getProductId(), headerService.getPartner());
        if (partnerProduct == null) {
            throw new RDBaseException("Partner not available for this product", HttpStatus.BAD_REQUEST.value());
        }

        RDUserWishlist existingWishlistProduct = wishListRepository.findByUserAndProductIdAndPartner(user, userWishlistRequestDto.getProductId(), headerService.getPartner());
        if (existingWishlistProduct != null) {
            throw new RDBaseException("This item is already in your wishlist", HttpStatus.CONFLICT.value());
        }

        Optional<RDProduct> product = productService.findById(userWishlistRequestDto.getProductId());
        if (product.isEmpty()) {
            throw new RDBaseException("Product not found", HttpStatus.NOT_FOUND.value());
        }
        String partner = headerService.getPartner();  // Capture the partner value
        if (partner == null) {
            throw new RDBaseException("Partner not found in the header", HttpStatus.BAD_REQUEST.value());
        }
        RDUserWishlist wishlist = new RDUserWishlist();
        wishlist.setUser(user);
        wishlist.setProductId(product.get().getId());
        wishlist.setPartner(partner);
        return wishListRepository.save(wishlist);
    }

    @Transactional
    @Override
    public void delete(Long productId) {
        RDUser user = userService.findByMobileNumber(CommonUtils.getUserName());
        if (user == null) {
            throw new RDBaseException("Permission Denied", HttpStatus.FORBIDDEN.value());
        }
        wishListRepository.deleteByUserAndProductIdAndPartner(user, productId, headerService.getPartner());
    }

    @Override
    public List<Long> findByProduct() {
        RDUser user = userService.findByVerifiedMobileNumber(CommonUtils.getUserName());
        if (user == null) {
            throw new RDBaseException("Unauthorized", HttpStatus.UNAUTHORIZED.value());
        }
        List<Long> userWishlist = wishListRepository.findByUserAndPartner(user, headerService.getPartner());
        return userWishlist;
    }
}
