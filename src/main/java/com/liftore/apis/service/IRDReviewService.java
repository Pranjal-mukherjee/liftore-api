package com.liftore.apis.service;

import com.liftore.apis.dto.rating.RDRatingUserRequestDto;
import com.liftore.apis.dto.review.RDRatingUpdateRequestDto;
import com.liftore.apis.dto.review.RDReviewRequestDto;
import com.liftore.apis.entity.RDRating;
import com.liftore.apis.entity.RDReview;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface IRDReviewService {

    Page<RDReview> findAll(Integer pageNo, Integer size);

    Optional<RDReview> findById(Long id);

    RDReview save(RDReviewRequestDto review);

    RDReview save(RDRatingUserRequestDto ratingUserRequestDto,RDRating rating);

    RDReview save(RDReviewRequestDto reviewDto, RDRating rating);

    RDReview update(Long id, RDRatingUpdateRequestDto requestDto);

    void delete(Long id);
}