package com.liftore.apis.controller;


import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.filter.RDFilterAttributeResponseDto;
import com.liftore.apis.dto.filter.RDFilterDataResponseDto;
import com.liftore.apis.service.IRDFilterAttributeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Partner")
@Tag(name = "Filter Attribute")
@RestController
@RequestMapping("/api/v1/public/filter-attributes")
public class RDFilterAttributeController {
    private final IRDFilterAttributeService filterAttributeService;
    private final DataConverter dataConverter;

    public RDFilterAttributeController(IRDFilterAttributeService filterAttributeService, DataConverter dataConverter) {
        this.filterAttributeService = filterAttributeService;
        this.dataConverter = dataConverter;
    }

    @GetMapping
    public ResponseEntity<List<RDFilterAttributeResponseDto>> findAll() {
        return ResponseEntity.ok(dataConverter.convertToDtoList(filterAttributeService.findAll(), RDFilterAttributeResponseDto.class));
    }

    @GetMapping("/data")
    public ResponseEntity<List<RDFilterDataResponseDto>> findAllByURL(@RequestParam(required = false) String url, @RequestParam(required = false) String searchString) {
        return ResponseEntity.ok(filterAttributeService.findAllByURL(url,searchString));
    }
}
