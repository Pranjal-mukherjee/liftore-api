package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.pagelayout.RDProductListCustomizationRequestDto;
import com.liftore.apis.dto.pagelayout.RDProductListCustomizationResponseDto;
import com.liftore.apis.entity.RDProductListCustomization;
import com.liftore.apis.service.IRDProductListCustomizationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/product-list-customization")
@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
@Tag(name = "ProductList Customization")
public class RDProductListCustomizationController {

    private final IRDProductListCustomizationService productListCustomizationService;
    private final DataConverter dataConverter;

    public RDProductListCustomizationController(IRDProductListCustomizationService productListCustomizationService, DataConverter dataConverter) {
        this.productListCustomizationService = productListCustomizationService;
        this.dataConverter = dataConverter;
    }

    @GetMapping
    public ResponseEntity<List<RDProductListCustomizationResponseDto>> findAll(@RequestParam(defaultValue = "0", required = false) Integer pageNo, @RequestParam(defaultValue = "20", required = false) Integer size) {
        return ResponseEntity.ok(dataConverter.convertToDtoList(productListCustomizationService.findAllByPartner(), RDProductListCustomizationResponseDto.class));
    }

    @PostMapping
    public ResponseEntity<RDProductListCustomizationResponseDto> save(@RequestBody RDProductListCustomizationRequestDto productListCustomizationRequestDto) {
        RDProductListCustomization pageLayoutCustomization = productListCustomizationService.save(productListCustomizationRequestDto);
        return new ResponseEntity<>(dataConverter.convertToDto(pageLayoutCustomization, RDProductListCustomizationResponseDto.class), HttpStatus.CREATED);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<RDProductListCustomizationResponseDto>> saveAll(@RequestBody List<RDProductListCustomizationRequestDto> productListCustomizationRequestDtos) {
        List<RDProductListCustomization> pageLayoutCustomizations = productListCustomizationService.saveAll(productListCustomizationRequestDtos);
        return new ResponseEntity<>(dataConverter.convertToDtoList(pageLayoutCustomizations, RDProductListCustomizationResponseDto.class), HttpStatus.CREATED);
    }
}