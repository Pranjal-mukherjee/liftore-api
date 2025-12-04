package com.liftore.apis.dashboard.sellerUser.controller;

import com.liftore.apis.dashboard.sellerUser.dto.RDSellerUserChangePasswordRequestDto;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.product.RDProductUpdateDashboardDto;
import com.liftore.apis.dto.seller.RDSellerDetailsResponseDto;
import com.liftore.apis.dashboard.sellerUser.dto.RDSellerUserRequestDto;
import com.liftore.apis.dashboard.sellerUser.dto.RDSellerUserResponseDto;
import com.liftore.apis.dashboard.sellerUser.entity.RDSellerUser;
import com.liftore.apis.dashboard.sellerUser.service.IRDSellerUserService;
import com.liftore.apis.service.IRDProductSellerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard/sellers/users")
public class RDSellerUserController {

    private final IRDSellerUserService sellerUserService;
    private final DataConverter dataConverter;
    private final IRDProductSellerService productSellerService;

    public RDSellerUserController(IRDSellerUserService sellerUserService, DataConverter dataConverter, IRDProductSellerService productSellerService) {
        this.sellerUserService = sellerUserService;
        this.dataConverter = dataConverter;
        this.productSellerService = productSellerService;
    }

    @GetMapping
    public ResponseEntity<Page<RDSellerUserResponseDto>> findAllBySellerId(@RequestParam Long sellerId, @RequestParam(required = false, defaultValue = "0") Integer pageNo, @RequestParam(required = false, defaultValue = "25") Integer size) {
        Page<RDSellerUser> sellerUsers = sellerUserService.findAllBySellerId(sellerId, pageNo, size);
        sellerUsers.getContent();
        if (!sellerUsers.getContent().isEmpty()) {
            return ResponseEntity.ok(dataConverter.convertToDtoPage(sellerUsers, RDSellerUserResponseDto.class, pageNo, size));
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RDSellerUserResponseDto> findById(@PathVariable Long id) {
        RDSellerUser sellerUser = sellerUserService.findById(id);
        return ResponseEntity.ok(dataConverter.convertToDto(sellerUser, RDSellerUserResponseDto.class));
    }

    @PostMapping
    public ResponseEntity<RDSellerUserResponseDto> save(@RequestBody RDSellerUserRequestDto user) {
        RDSellerUser sellerUser = sellerUserService.save(user);
        return ResponseEntity.ok(dataConverter.convertToDto(sellerUser, RDSellerUserResponseDto.class));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RDSellerUserResponseDto> update(@PathVariable Long id, @RequestBody RDSellerUserRequestDto user) {
        RDSellerUser sellerUser = sellerUserService.update(id, user);
        return ResponseEntity.ok(dataConverter.convertToDto(sellerUser, RDSellerUserResponseDto.class));
    }

    @PutMapping("/products/update")
    public ResponseEntity<Void> updateProductDetailsForSeller(@Valid @RequestBody List<RDProductUpdateDashboardDto> productUpdateDashboardDtoList) {
        sellerUserService.updateProductDetails(productUpdateDashboardDtoList);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/seller/price")
    public ResponseEntity<Double> findSellerPrice(@RequestParam Double price) {
        return ResponseEntity.ok(sellerUserService.getSellerPrice(price));
    }

    @GetMapping("/seller/final-price")
    public ResponseEntity<Double> findFinalPrice(@RequestParam Double sellerPrice, @RequestParam Long variantId) {
        return ResponseEntity.ok(sellerUserService.getFinalPrice(sellerPrice, variantId));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        sellerUserService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/product/details")
    public ResponseEntity<Page<RDSellerDetailsResponseDto>> findAllProductDetailsOfSeller(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size, @RequestParam(required = false) String searchString) {
        return ResponseEntity.ok(productSellerService.findSellerDetails(pageNo, size,searchString));
    }
    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody RDSellerUserChangePasswordRequestDto changePasswordRequestDto) {
        return ResponseEntity.ok(sellerUserService.changePassword(changePasswordRequestDto));
    }
}