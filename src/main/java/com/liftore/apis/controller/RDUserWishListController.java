package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.user.wishlist.RDUserWishlistRequestDto;
import com.liftore.apis.dto.user.wishlist.RDUserWishlistResponseDetailDto;
import com.liftore.apis.dto.user.wishlist.RDUserWishlistResponseDto;
import com.liftore.apis.service.IRDUserWishlistService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Wishlist")
@RestController
@RequestMapping("/api/v1/secure/users/wishlist")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
@SecurityRequirement(name = "APIKey")
public class RDUserWishListController {
    private IRDUserWishlistService wishlistService;
    private DataConverter dataConverter;

    public RDUserWishListController(IRDUserWishlistService wishlistService, DataConverter dataConverter) {
        this.wishlistService = wishlistService;
        this.dataConverter = dataConverter;
    }

    @GetMapping
    public ResponseEntity<PageImpl<RDUserWishlistResponseDetailDto>> findAllWishlistByUser(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(wishlistService.findAllWishlistByUser(pageNo, size));
    }

    @GetMapping("/products")
    public ResponseEntity<List<Long>> findAllProductsWithUser() {
        return ResponseEntity.ok(wishlistService.findByProduct());
    }

    @PostMapping
    public ResponseEntity<RDUserWishlistResponseDto> save(@Valid @RequestBody RDUserWishlistRequestDto userWishlistRequestDto) {
        return ResponseEntity.ok(dataConverter.convertToDto(wishlistService.save(userWishlistRequestDto), RDUserWishlistResponseDto.class));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> delete(@PathVariable Long productId) {
        wishlistService.delete(productId);
        return ResponseEntity.noContent().build();
    }
}
