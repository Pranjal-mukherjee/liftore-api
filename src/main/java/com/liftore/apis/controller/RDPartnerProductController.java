package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.partnerproduct.RDPartnerProductBulkImportDto;
import com.liftore.apis.dto.partnerproduct.RDPartnerProductRequestDto;
import com.liftore.apis.dto.partnerproduct.RDPartnerProductResponseDto;
import com.liftore.apis.dto.product.RDProductBasicInfoDto;
import com.liftore.apis.dto.product.RDProductDetailDto;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.service.IRDPartnerProductService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Partner")
@Tag(name = "Partners Products")
@RestController
@RequestMapping("/api/v1")
public class RDPartnerProductController {

    private final IRDPartnerProductService partnerProductService;
    private final DataConverter dataConverter;

    public RDPartnerProductController(IRDPartnerProductService partnerProductService, DataConverter dataConverter) {
        this.partnerProductService = partnerProductService;
        this.dataConverter = dataConverter;
    }

    @PostMapping("/admin/partners/products")
    public ResponseEntity<RDPartnerProductResponseDto> save(@Valid RDPartnerProductRequestDto partnerProduct) {
        return ResponseEntity.ok(dataConverter.convertToDto(partnerProductService.save(partnerProduct), RDPartnerProductResponseDto.class));
    }

    @GetMapping("/public/products/details")
    public ResponseEntity<RDProductDetailDto> findProductDetailsByProductCode(@RequestParam UUID productCode) {
        RDProductDetailDto productDetailDto = partnerProductService.findByProductCodeAndPartner(productCode);
        if (productDetailDto != null) {
            return ResponseEntity.ok(productDetailDto);
        }
        return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
    }

    @GetMapping("/public/products/popular")
    public ResponseEntity<Page<RDProductBasicInfoDto>> findAllPopularProducts(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(partnerProductService.findAllByPopular(pageNo, size));
    }

    @GetMapping("/public/products/latest")
    public ResponseEntity<Page<RDProductBasicInfoDto>> findAllLatestProducts(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(partnerProductService.findAllByLatest(pageNo, size));
    }

    @GetMapping("/public/products/trending")
    public ResponseEntity<Page<RDProductBasicInfoDto>> findAllTrendingProducts(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(partnerProductService.findAllByTrending(pageNo, size));
    }

    @GetMapping("/public/products/recommended")
    public ResponseEntity<Page<RDProductBasicInfoDto>> findAllTrendingRecommended(@RequestParam(required = false) Long categoryId, @RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size, @RequestParam(required = false) Long productId) {
        return ResponseEntity.ok(partnerProductService.findAllByRecommended(categoryId, pageNo, size, productId));
    }

    @GetMapping("/public/products/key/{keyname}")
    public ResponseEntity<List<RDProductBasicInfoDto>> findAllByKey(@PathVariable(name = "keyname") String keyName, @RequestParam RDPage page) {
        return ResponseEntity.ok(partnerProductService.findAllByKeyNameAndPage(keyName, page));
    }

    @GetMapping("/admin/partners/products")
    public ResponseEntity<Page<RDProductBasicInfoDto>> findAllProducts(@RequestParam(required = false, defaultValue = "0") Integer pageNo, @RequestParam(required = false, defaultValue = "25") Integer size) {
        return ResponseEntity.ok(partnerProductService.findAll(pageNo, size));
    }

    @GetMapping("/admin/partners/products/custom")
    public ResponseEntity<List<RDProductBasicInfoDto>> findAllProductsByIds(@RequestParam String productIds) {
        return ResponseEntity.ok(partnerProductService.findAllProductsByIds(productIds));
    }
    @GetMapping("/public/products/ad")
    public ResponseEntity<Page<RDProductBasicInfoDto>> findAllProductsByAd(@RequestParam(required = false) Integer size, @RequestParam(required = false, defaultValue = "asc") String sortDirection) {
        return ResponseEntity.ok(partnerProductService.findAllByAd(size, sortDirection));
    }
    @GetMapping("/admin/export/partners/products/bulk")
    public ResponseEntity<Void> exportAllProducts(){
        partnerProductService.exportBulkPartnerProducts();
        return ResponseEntity.noContent().build();

    }
    @PostMapping("/admin/partner/products/bulk")
    public ResponseEntity<Void> saveBulkPartnerProducts(@RequestBody RDPartnerProductBulkImportDto partnerProducts) {
        partnerProductService.saveBulkPartnerProducts(partnerProducts);
        return ResponseEntity.noContent().build();
    }
}