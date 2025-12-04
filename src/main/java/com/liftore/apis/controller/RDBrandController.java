package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.brand.RDBrandBasicDataDto;
import com.liftore.apis.dto.brand.RDBrandRequestDto;
import com.liftore.apis.dto.brand.RDBrandResponseDto;
import com.liftore.apis.dto.category.RDCategoryRequestDto;
import com.liftore.apis.dto.seller.RDSellerBasicDataDto;
import com.liftore.apis.service.IRDBrandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "APIKey")
@Tag(name = "Brand")
@RestController
@RequestMapping("/api/v1/admin/brands")
public class RDBrandController {
    private final IRDBrandService brandService;
    private final DataConverter dataConverter;

    public RDBrandController(IRDBrandService brandService, DataConverter dataConverter) {
        this.brandService = brandService;
        this.dataConverter = dataConverter;
    }

    @GetMapping
    public ResponseEntity<List<RDBrandResponseDto>> findAll() {
        return ResponseEntity.ok(dataConverter.convertToDtoList(brandService.findAll(), RDBrandResponseDto.class));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RDBrandResponseDto> findById(@PathVariable long id) {
        return ResponseEntity.ok(dataConverter.convertToDto(brandService.findById(id), RDBrandResponseDto.class));
    }

    @Operation(summary = "Save a new brand with form data",
            requestBody = @RequestBody(content = @Content(mediaType = "multipart/form-data",
                    schema = @Schema(implementation = RDBrandRequestDto.class))))
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<RDBrandResponseDto> save(@ModelAttribute RDBrandRequestDto brand) {
        return ResponseEntity.ok(dataConverter.convertToDto(brandService.save(brand), RDBrandResponseDto.class));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        brandService.deleteById(id);
    }

    @GetMapping("/basic-info")
    public ResponseEntity<List<RDBrandBasicDataDto>> findAllBasicInfo() {
        return ResponseEntity.ok(brandService.findAllBasicInfo());
    }
}