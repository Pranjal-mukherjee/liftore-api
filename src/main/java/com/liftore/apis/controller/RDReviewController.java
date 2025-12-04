package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.review.RDReviewRequestDto;
import com.liftore.apis.dto.review.RDReviewResponseDto;
import com.liftore.apis.entity.RDReview;
import com.liftore.apis.service.IRDReviewService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

public class RDReviewController {

    private final IRDReviewService reviewService;
    private final DataConverter dataConverter;

    public RDReviewController(IRDReviewService reviewService, DataConverter dataConverter) {
        this.reviewService = reviewService;
        this.dataConverter = dataConverter;
    }

    @GetMapping
    public ResponseEntity<Page<RDReviewResponseDto>> findAll(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size) {
        Page<RDReview> reviews = reviewService.findAll(pageNo, size);
        return ResponseEntity.ok(dataConverter.convertToDtoPage(reviews, RDReviewResponseDto.class, pageNo, size));

    }

    @GetMapping("/{id}")
    public ResponseEntity<RDReviewResponseDto> findById(@PathVariable Long id) {
        RDReviewResponseDto review = dataConverter.convertToDto(reviewService.findById(id), RDReviewResponseDto.class);
        return ResponseEntity.ok(review);
    }

    @PostMapping
    public ResponseEntity<RDReviewResponseDto> save(@Valid @RequestBody RDReviewRequestDto review) {
        return ResponseEntity.ok(dataConverter.convertToDto(reviewService.save(review), RDReviewResponseDto.class));
    }

//    @PutMapping("/{id}")
//    public ResponseEntity<RDReviewResponseDto> update(@PathVariable Long id, @Valid @RequestBody  requestDto) {
//        try {
//            RDReview updatedReview = reviewService.update(id, requestDto);
//            return ResponseEntity.ok(dataConverter.convertToDto(updatedReview, RDReviewResponseDto.class));
//        } catch (RuntimeException e) {
//            return ResponseEntity.notFound().build();
//        }
//    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.noContent().build();
    }
}