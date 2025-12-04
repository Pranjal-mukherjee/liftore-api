package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.product.RDProductBriefResponseDto;
import com.liftore.apis.dto.product.RDProductDetailDto;
import com.liftore.apis.dto.product.RDProductRequestDto;
import com.liftore.apis.dto.product.RDProductResponseDto;
import com.liftore.apis.dto.variant.RDProductVariantBriefResponseDto;
import com.liftore.apis.entity.RDProduct;
import com.liftore.apis.service.IRDProductService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
@Tag(name = "Product")
@RestController
@RequestMapping("/api/v1/admin/products")
public class RDProductController {
    private final IRDProductService productService;
    private final DataConverter dataConverter;

    public RDProductController(IRDProductService productService, DataConverter dataConverter) {
        this.productService = productService;
        this.dataConverter = dataConverter;
    }

    @Hidden
    @PostMapping(consumes = "multipart/form-data", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RDProductResponseDto> save(@ModelAttribute RDProductRequestDto product) {
        RDProductResponseDto productResponse = dataConverter.convertToDto(productService.save(product), RDProductResponseDto.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(productResponse);
    }

    @GetMapping
    public ResponseEntity<Page<RDProductBriefResponseDto>> findAll(@RequestParam(required = false, name = "page_number") Integer pageNo, @RequestParam(required = false, name = "size") Integer size, @RequestParam(required = false) String searchString, @RequestParam(required = false) List<Long> sellerIds) {
        Page<RDProduct> product = productService.findAll(pageNo, size,searchString,sellerIds);
        return ResponseEntity.ok(dataConverter.convertToDtoPage(product, RDProductBriefResponseDto.class, pageNo, size));
    }

    @GetMapping("/details")
    public ResponseEntity<RDProductDetailDto> findProductDetailsByProductCode(@RequestParam UUID productCode) {
        RDProduct product = productService.findByProductCode(productCode);
        if (product != null) {
            return ResponseEntity.ok(dataConverter.convertToDto(product, RDProductDetailDto.class));
        }
        return ResponseEntity.ok(null);
    }
    @GetMapping("/variant-details")
    public ResponseEntity<List<RDProductVariantBriefResponseDto>> findVariantsByProductId(@RequestParam Long productId) {
        return ResponseEntity.ok(dataConverter.convertToDtoList(productService.getProductVariantsForReturnAndExchangeProcess(productId), RDProductVariantBriefResponseDto.class));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {
        RDProductResponseDto product = productService.findProductDtoById(id);
        return ResponseEntity.ok(product);
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RDProductResponseDto> updateProducts(@PathVariable Long id, @ModelAttribute RDProductRequestDto productRequestDto) {
        return ResponseEntity.ok(productService.update(id, productRequestDto));
    }

    @GetMapping("/mapping-edit")
    public void updateMapping(){
         productService.updateCategoryProductMapping();
    }

    @GetMapping("/ai-product/mapping-bulk")
    public void updateMappingBulk(){
        productService.addBulkPartnerProducts();
    }
}