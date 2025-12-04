package com.liftore.apis.service;

import com.liftore.apis.dto.rating.*;
import com.liftore.apis.dto.review.RDImageReviewResponseDto;
import com.liftore.apis.dto.review.RDRatingUpdateRequestDto;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.entity.RDProduct;
import com.liftore.apis.entity.RDRating;
import com.liftore.apis.entity.RDUser;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IRDRatingService {
    Page<RDRatingResponseDto> findAllByProduct(Long productId, Integer pageNo, Integer size, Boolean image);

    RDRating save(RDRatingRequestDto ratingDto, RDUser user);

    RDRating getRating(RDRatingRequestDto ratingDto, RDProduct product, String partner, RDUser user,String image);

    RDCountAndAvgRatingResponseDto findTotalCountAndAvg(Long id,Boolean productDetails);

    Page<RDFile> findAllImages(Long id, Integer pageNo, Integer size);

    RDRating saveFromAdmin( RDRatingUserRequestDto ratingUserRequestDto);

    RDRating updateFromAdmin(Long ratingId,  RDRatingUpdateRequestDto ratingUserRequestDto);

    RDRating findById(Long ratingId);

    Page<RDImageReviewResponseDto> findAllImagesWithReview(Long productId, Integer pageNo, Integer size);
}
