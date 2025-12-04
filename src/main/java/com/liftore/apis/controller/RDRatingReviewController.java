package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.rating.*;
import com.liftore.apis.dto.review.RDImageReviewResponseDto;
import com.liftore.apis.dto.review.RDRatingUpdateRequestDto;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.entity.RDRating;
import com.liftore.apis.service.IRDRatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Rating & Review")
@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
@SecurityRequirement(name = "APIKey")
public class RDRatingReviewController {
    private final IRDRatingService ratingService;
    private final DataConverter dataConverter;

    public RDRatingReviewController(IRDRatingService ratingService, DataConverter dataConverter) {
        this.ratingService = ratingService;
        this.dataConverter = dataConverter;
    }

    @GetMapping("/public/users/ratings-reviews/{productId}")
    public ResponseEntity<Page<RDRatingResponseDto>> findAllByProduct(@PathVariable Long productId, @RequestParam(required = false) Integer pageNo,
                                                                      @RequestParam(required = false) Integer size, @RequestParam(required = false) Boolean image) {
        return ResponseEntity.ok(ratingService.findAllByProduct(productId, pageNo, size,image));
    }

    @GetMapping("/public/users/ratings-reviews/total-count/{productId}")
    public ResponseEntity<RDCountAndAvgRatingResponseDto> findTotalCountAndAverageByProductID(@PathVariable Long productId, @RequestParam(required = false) Boolean productDetails) {
        RDCountAndAvgRatingResponseDto countAndAvgRatingResponseDto = ratingService.findTotalCountAndAvg(productId, productDetails);
        return ResponseEntity.ok(countAndAvgRatingResponseDto);
    }
    @GetMapping("/public/users/ratings-reviews/review-images/{productId}")
    public ResponseEntity<Page<RDImageReviewResponseDto>> findReviewImage(@PathVariable Long productId,  @RequestParam(required = false) Integer pageNo,
                                                                    @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(ratingService.findAllImagesWithReview(productId,pageNo,size));
    }



    @GetMapping("/public/users/ratings-reviews/images/{productId}")
    public ResponseEntity<Page<RDFileDto>> findAllImagesByProductId(@PathVariable Long productId, @RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size) {
        Page<RDFile> file = ratingService.findAllImages(productId, pageNo, size);
        return ResponseEntity.ok(dataConverter.convertToDtoPage(file, RDFileDto.class, pageNo, size));
    }

    @Operation(summary = "Save a new rating with form data", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(mediaType = "multipart/form-data", schema = @Schema(implementation = RDRatingRequestDto.class))))
    @PostMapping(value = "/secure/users/ratings-reviews", consumes = "multipart/form-data")
    public ResponseEntity<RDRatingResponseDto> save(@Valid @ModelAttribute RDRatingRequestDto ratingRequestDto) {
        RDRating rating = ratingService.save(ratingRequestDto, null);
        RDRatingResponseDto responseDto = dataConverter.convertToDto(rating, RDRatingResponseDto.class);
        responseDto.setProductId(ratingRequestDto.getProductId());
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @PostMapping(value = "/admin/users/rating-reviews")
    public ResponseEntity<RDRatingResponseDto> saveByAdmin(@Valid @RequestBody RDRatingUserRequestDto ratingUserRequestDto) {
        RDRatingResponseDto responseDto = dataConverter.convertToDto(ratingService.saveFromAdmin(ratingUserRequestDto), RDRatingResponseDto.class);
        responseDto.setProductId(ratingUserRequestDto.getProductId());
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }
    @PutMapping(value = "/admin/users/rating-reviews/{ratingId}")
    public ResponseEntity<RDRatingResponseDto> updateByAdmin(@PathVariable Long ratingId ,  @RequestBody RDRatingUpdateRequestDto ratingUserRequestDto) {
        RDRatingResponseDto responseDto = dataConverter.convertToDto(ratingService.updateFromAdmin(ratingId,ratingUserRequestDto), RDRatingResponseDto.class);
        responseDto.setProductId(responseDto.getProductId());
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }
    @GetMapping("/admin/users/rating-reviews/{ratingId}")
    public ResponseEntity<RDRatingResponseDto> findById(@PathVariable Long ratingId) {
        RDRatingResponseDto responseDto = dataConverter.convertToDto(ratingService.findById(ratingId),RDRatingResponseDto.class);
        responseDto.setProductId(responseDto.getProductId());
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }
}
