package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dataimport.RDDataImportService;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.rating.*;
import com.liftore.apis.dto.review.RDImageReviewResponseDto;
import com.liftore.apis.dto.review.RDRatingUpdateRequestDto;
import com.liftore.apis.dto.review.RDReviewRequestDto;
import com.liftore.apis.dto.user.RDUserResponseDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDPartnerProductRepository;
import com.liftore.apis.repository.RDRatingRepository;
import com.liftore.apis.service.IRDProductService;
import com.liftore.apis.service.IRDRatingService;
import com.liftore.apis.service.IRDReviewService;
import com.liftore.apis.service.IRDUserService;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class RDRatingService implements IRDRatingService {
    private final RDRatingRepository ratingRepository;
    private final IRDProductService productService;
    private final RDHeaderService headerService;
    private final IRDReviewService reviewService;
    private final IRDUserService userService;
    private final RDPartnerProductRepository partnerProductRepository;
    private final RDDataImportService dataImportService;
    private final DataConverter dataConverter;

    public RDRatingService(RDRatingRepository ratingRepository, IRDProductService productService, RDHeaderService headerService, IRDReviewService reviewService, IRDUserService userService, RDPartnerProductRepository partnerProductRepository, @Lazy RDDataImportService dataImportService, DataConverter dataConverter) {
        this.ratingRepository = ratingRepository;
        this.productService = productService;
        this.headerService = headerService;
        this.reviewService = reviewService;
        this.userService = userService;
        this.partnerProductRepository = partnerProductRepository;
        this.dataImportService = dataImportService;
        this.dataConverter = dataConverter;
    }

    @Override
    public Page<RDRatingResponseDto> findAllByProduct(Long productId, Integer pageNo, Integer size, Boolean image) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size, "desc");
        Page<RDRating> rating;
        if (image != null && image) {
            rating = ratingRepository.findAllByProductIdAndReviewImageIsNotNull(productId, pageable);
        } else {
            rating = ratingRepository.findAllByProductIdAndReviewIsNotNull(productId, pageable);
        }

        return dataConverter.convertToDtoPage(rating, RDRatingResponseDto.class, pageNo, size);
    }

    @Override
    public RDRating save(RDRatingRequestDto ratingDto, RDUser defaultUser) {
        RDUser user = null;
        if (defaultUser == null) {
            user = userService.findByVerifiedMobileNumber(CommonUtils.getUserName());
            if (user == null) {
                throw new RDBaseException("Unauthorized", HttpStatus.UNAUTHORIZED.value());
            }
        } else {
            user = defaultUser;
        }


        RDRating existingRating = ratingRepository.findByUserAndProductId(user.getId(), ratingDto.getProductId());
        if (existingRating != null) {
            throw new RDBaseException("You have already reviewed this product", HttpStatus.CONFLICT.value());
        }
        String partner = defaultUser == null ? headerService.getPartner() : defaultUser.getPartner();
        List<RDPartnerProduct> partnerProduct = partnerProductRepository.findByProductId(ratingDto.getProductId());
        if (partnerProduct == null) {
            throw new RDBaseException("This partner is not registered with us !", HttpStatus.FORBIDDEN.value());
        }

        if (partner == null) {
            throw new RDBaseException("Partner not found in the header", HttpStatus.BAD_REQUEST.value());
        }

        Optional<RDProduct> product = productService.findById(ratingDto.getProductId());
        if (product.isEmpty()) {
            throw new RDBaseException("Product not found", HttpStatus.NOT_FOUND.value());
        }
        return getRating(ratingDto, product.get(), partner, user);
    }

    public RDRating getRating(RDRatingRequestDto ratingDto, RDProduct product, String partner, RDUser user) {
        return getRating(ratingDto, product, partner, user, null);
    }

    @Override
    public RDRating getRating(RDRatingRequestDto ratingDto, RDProduct product, String partner, RDUser user, String image) {

        RDRating rating = new RDRating();
        rating.setProduct(product);
        rating.setRating(ratingDto.getRating());
        rating.setPartner(partner);
        rating.setUser(user);
        rating.setCreatedAt(ratingDto.getCreatedAt());
        rating = ratingRepository.save(rating);

        RDReviewRequestDto reviewObject = ratingDto.getReview();
        if (reviewObject != null && (CommonUtils.isValidString(reviewObject.getReview()) || (reviewObject.getImages() != null && !reviewObject.getImages().isEmpty()))) {
            RDReview review;
            if (image == null) {
                review = reviewService.save(reviewObject, rating);


            } else {
                RDRatingUserRequestDto ratingUserRequestDto = new RDRatingUserRequestDto();
                ratingUserRequestDto.setReview(reviewObject.getReview());
                ratingUserRequestDto.setImage(image);
                review = reviewService.save(ratingUserRequestDto, rating);
            }
            rating.setReview(review);
            review.setCreatedAt(reviewObject.getCreatedAt());
            rating = ratingRepository.save(rating);


        }


        startThreadToCalculateOverAllRatingForProduct(product);
        return rating;
    }

    private void startThreadToCalculateOverAllRatingForProduct(RDProduct product) {
        new Thread(() -> {
            synchronized (this) {
                try {
                    Long productId = product.getId();
                    RDCountAndAvgRatingResponseDto countAndAvgRatingResponseDto = ratingRepository.findCountByProductId(productId);
                    Double avgRating = countAndAvgRatingResponseDto.getAvgRating();

                    if (avgRating != null) {
                        product.setOverallRating(avgRating);
                        productService.save(product);
                    }
                } catch (Exception e) {
                    System.err.println("Error updating overall rating: " + e.getMessage());
                }
            }
        }).start();
    }


    @Override
    public RDCountAndAvgRatingResponseDto findTotalCountAndAvg(Long productId, Boolean productDetails) {
        RDCountAndAvgRatingResponseDto countAndAvgRatingResponseDto = ratingRepository.findCountByProductId(productId);
        List<RDCountSpecificRatingResponseDto> countSpecificRatingResponseDtos = ratingRepository.findAllRatingsCount(productId);
        countAndAvgRatingResponseDto.setCountOfStar(countSpecificRatingResponseDtos);
        if (productDetails != null && productDetails) {
            Optional<RDProduct> productOptional = productService.findById(productId);
            if (productOptional.isPresent()) {
                RDProduct product = productOptional.get();
                RDRatingProductDetailsDto productDetailsDto = new RDRatingProductDetailsDto();
                productDetailsDto.setBrand(product.getBrand().getFirst().getName());
                productDetailsDto.setTitle(product.getTitle());
                productDetailsDto.setMainImage(dataConverter.convertToDto(product.getMainImage(), RDFileDto.class));
                countAndAvgRatingResponseDto.setProductDetails(productDetailsDto);
            }

        }
        return countAndAvgRatingResponseDto;
    }

    @Override
    public Page<RDFile> findAllImages(Long id, Integer pageNo, Integer size) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        Page<RDFile> fileList = ratingRepository.findAllImagesByProductId(id, pageable);
        return fileList;
    }

    @Override
    public RDRating saveFromAdmin(RDRatingUserRequestDto ratingUserRequestDto) {
        RDUserResponseDto userResponseDto = ratingUserRequestDto.getUser();
        RDProduct product = productService.findById(ratingUserRequestDto.getProductId()).orElse(null);
        if (userResponseDto.getId() == null && product != null) {
            return dataImportService.generateReviewRating(userResponseDto.getFirstName(), userResponseDto.getLastName()
                    , Long.valueOf(userResponseDto.getMobileNumber())
                    , userResponseDto.getEmail()
                    , "shopperce"
                    , product, ratingUserRequestDto.getRating()
                    , ratingUserRequestDto.getReview(), ratingUserRequestDto.getCreatedAt(), ratingUserRequestDto.getImage());
        } else {
            RDUser user = userService.findById(userResponseDto.getId()).orElse(null);
            if (user == null) {
                throw new RDBaseException("User Not Exists With Given Id", HttpStatus.NOT_FOUND.value());
            }
            if (product == null) {
                throw new RDBaseException("Product Not Exists With Given Id", HttpStatus.NOT_FOUND.value());
            }
            RDRating rating = ratingRepository.findByUserAndProductId(user.getId(), ratingUserRequestDto.getProductId());
            if (rating != null) {
                throw new RDBaseException("You have already reviewed this product", HttpStatus.CONFLICT.value());
            }
            rating = new RDRating();
            rating.setProduct(product);
            rating.setRating(ratingUserRequestDto.getRating());
            rating.setCreatedAt(ratingUserRequestDto.getCreatedAt());
            rating = ratingRepository.save(rating);
            RDReview review = reviewService.save(ratingUserRequestDto, rating);
            rating.setReview(review);
            rating.setUser(user);
            ratingRepository.save(rating);
            startThreadToCalculateOverAllRatingForProduct(product);
            return rating;
        }
    }

    @Override
    public RDRating updateFromAdmin(Long ratingId, RDRatingUpdateRequestDto ratingUserRequestDto) {
        RDRating rating = ratingRepository.findById(ratingId).orElse(null);
        if (rating == null) {
            throw new RDBaseException("Rating Not Exists With Given Id", HttpStatus.NOT_FOUND.value());
        }
        rating.setRating(ratingUserRequestDto.getRating());
        if (ratingUserRequestDto.getCreatedAt() != null) {
            rating.setCreatedAt(ratingUserRequestDto.getCreatedAt());
        }
        RDReview review = reviewService.update(rating.getReview().getId(), ratingUserRequestDto);
        rating.setReview(review);
        ratingRepository.save(rating);
        startThreadToCalculateOverAllRatingForProduct(rating.getProduct());
        return rating;
    }

    @Override
    public RDRating findById(Long ratingId) {
        Optional<RDRating> rating = ratingRepository.findById(ratingId);
        if (rating.isPresent()) {
            return rating.get();
        } else {
            throw new RDBaseException("Rating Not Exists With Given Id", HttpStatus.NOT_FOUND.value());
        }
    }

    @Override
    public Page<RDImageReviewResponseDto> findAllImagesWithReview(Long productId, Integer pageNo, Integer size) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        return ratingRepository.findRatingsWithReviewImagesUsingDTO(productId,pageable);
    }
}