package com.liftore.apis.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dto.rating.RDRatingUserRequestDto;
import com.liftore.apis.dto.review.RDRatingUpdateRequestDto;
import com.liftore.apis.dto.review.RDReviewRequestDto;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.entity.RDRating;
import com.liftore.apis.entity.RDReview;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDReviewRepository;
import com.liftore.apis.service.IRDFileService;
import com.liftore.apis.service.IRDReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RDReviewService implements IRDReviewService {

    private final RDReviewRepository reviewRepository;
    private final IRDFileService fileService;

    public RDReviewService(RDReviewRepository reviewRepository, IRDFileService fileService) {
        this.reviewRepository = reviewRepository;
        this.fileService = fileService;
    }

    public Page<RDReview> findAll(Integer pageNo, Integer size) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        return reviewRepository.findAll(pageable);
    }

    public Optional<RDReview> findById(Long id) {
        return reviewRepository.findById(id);
    }

    @Override
    public RDReview save(RDReviewRequestDto reviewDto) {
        return save(reviewDto, null);
    }
    @Override
    public RDReview save(RDRatingUserRequestDto ratingUserRequestDto,RDRating rating){
        RDReview review = new RDReview();
        review.setReview(ratingUserRequestDto.getReview());
        review.setRating(rating);
        List<RDFile> files = fileService.saveAll(ratingUserRequestDto.getImage());
        review.setImages(files);
        return reviewRepository.save(review);

    }

    @Override
    public RDReview save(RDReviewRequestDto reviewDto, RDRating rating) {
        RDReview review = new RDReview();
        List<MultipartFile> multipartFileList = reviewDto.getImages();
        if (multipartFileList != null && !multipartFileList.isEmpty()) {
            List<RDFile> fileList = fileService.saveAll(multipartFileList);
            review.setImages(fileList);
        }
        if (rating != null) {
            review.setRating(rating);
        }
        if (reviewDto.getReview() != null && !reviewDto.getReview().isEmpty()) {
            review.setReview(reviewDto.getReview());
        }
        return reviewRepository.save(review);
    }

    @Transactional
    @Override
    public RDReview update(Long id, RDRatingUpdateRequestDto requestDto) {
        Optional<RDReview> optionalReview = reviewRepository.findById(id);

        if (optionalReview.isPresent()) {
            RDReview review = optionalReview.get();
            List<RDFile> files = fileService.saveAll(requestDto.getImage());
            review.setImages(files);
            review.setReview(requestDto.getReview());
            return reviewRepository.save(review);
        } else {
            throw new RDBaseException("Review not found", HttpStatus.NOT_FOUND.value());
        }
    }

    @Override
    public void delete(Long id) {
        reviewRepository.deleteById(id);
    }
}