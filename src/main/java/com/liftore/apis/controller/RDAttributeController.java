package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.attribute.RDAttributeResponseDto;
import com.liftore.apis.dto.attribute.RDCategoryAttributeResponseDto;
import com.liftore.apis.entity.RDAttribute;
import com.liftore.apis.service.IRDAttributeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Attribute")
@SecurityRequirement(name = "APIKey")
@RestController
@RequestMapping("/api/v1/admin/attributes")
public class RDAttributeController {
    private final IRDAttributeService attributeService;
    private final DataConverter dataConverter;

    public RDAttributeController(IRDAttributeService attributeService, DataConverter dataConverter) {
        this.attributeService = attributeService;
        this.dataConverter = dataConverter;
    }

    @GetMapping("/categories/{categoryId}")
    public ResponseEntity<List<RDCategoryAttributeResponseDto>> findAllByCategory(@PathVariable long categoryId) {
        List<RDAttribute> attributesByCategory = attributeService.findAllByCategory(categoryId);
        return ResponseEntity.ok(dataConverter.convertToDtoList(attributesByCategory, RDCategoryAttributeResponseDto.class));
    }

    @GetMapping
    public ResponseEntity<List<RDAttributeResponseDto>> findAll() {
        List<RDAttribute> attributes = attributeService.findAll();
        return ResponseEntity.ok(dataConverter.convertToDtoList(attributes, RDAttributeResponseDto.class));
    }
}