package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.category.RDCategoryBasicDataDto;
import com.liftore.apis.dto.category.RDCategoryRequestDto;
import com.liftore.apis.dto.category.RDCategoryResponseDto;
import com.liftore.apis.entity.RDCategory;
import com.liftore.apis.service.IRDCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@Tag(name = "Category")
@RestController
@RequestMapping("/api/v1/admin/categories")
public class RDCategoryController {

    private final IRDCategoryService categoryService;
    private final DataConverter converter;

    public RDCategoryController(IRDCategoryService categoryService, DataConverter converter) {
        this.categoryService = categoryService;
        this.converter = converter;
    }

    @Operation(summary = "Save a new category with form data", requestBody = @RequestBody(content = @Content(mediaType = "multipart/form-data", schema = @Schema(implementation = RDCategoryRequestDto.class))))
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<RDCategoryResponseDto> save(@Valid @ModelAttribute RDCategoryRequestDto categoryRequest) {
        RDCategoryResponseDto categoryResponseDto = converter.convertToDto(categoryService.save(categoryRequest), RDCategoryResponseDto.class);
        return ResponseEntity.ok(categoryResponseDto);
    }

    @GetMapping
    public ResponseEntity<Page<RDCategoryResponseDto>> findAll(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size) {
        Page<RDCategory> categories = categoryService.findAll(pageNo, size);
        return ResponseEntity.ok(converter.convertToDtoPage(categories, RDCategoryResponseDto.class, pageNo, size));
    }

    @GetMapping("/children")
    public ResponseEntity<Page<RDCategoryResponseDto>> findAllChildren(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size) {
        Page<RDCategory> categories = categoryService.findAllChildren(pageNo, size);
        return ResponseEntity.ok(converter.convertToDtoPage(categories, RDCategoryResponseDto.class, pageNo, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RDCategoryResponseDto> findById(@PathVariable long id) {
        RDCategoryResponseDto categoryResponseDto = converter.convertToDto(categoryService.findById(id), RDCategoryResponseDto.class);
        return ResponseEntity.ok(categoryResponseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/basic-info")
    public ResponseEntity<List<RDCategoryBasicDataDto>> findAllBasicInfo() {
        return ResponseEntity.ok(categoryService.findAllBasicInfo());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update category with form data", requestBody = @RequestBody(content = @Content(mediaType = "multipart/form-data", schema = @Schema(implementation = RDCategoryRequestDto.class))))
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<RDCategoryResponseDto> update(@Valid @ModelAttribute RDCategoryRequestDto categoryRequest, @PathVariable Long id) {
        RDCategoryResponseDto categoryResponseDto = converter.convertToDto(categoryService.update(id, categoryRequest), RDCategoryResponseDto.class);
        return ResponseEntity.ok(categoryResponseDto);
    }
    @PostMapping("/hierarchy")
    public ResponseEntity<Void> hierarchy(){
        categoryService.updateHierarchy();
        return ResponseEntity.noContent().build();
    }
}