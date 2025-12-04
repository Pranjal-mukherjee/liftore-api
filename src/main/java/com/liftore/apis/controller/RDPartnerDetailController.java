package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.partner.RDPartnerDetailRequestDto;
import com.liftore.apis.dto.partner.RDPartnerDetailResponseDto;
import com.liftore.apis.entity.RDPartnerDetail;
import com.liftore.apis.service.IRDPartnerDetailService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/admin/partners/details")
@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
@Tag(name = "Partner Detail")
public class RDPartnerDetailController {

    private final IRDPartnerDetailService partnerDetailService;
    private final DataConverter dataConverter;

    public RDPartnerDetailController(IRDPartnerDetailService partnerDetailService, DataConverter dataConverter) {
        this.partnerDetailService = partnerDetailService;
        this.dataConverter = dataConverter;
    }

    // Get all partners
    @GetMapping
    public ResponseEntity<Page<RDPartnerDetailResponseDto>> findAll(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size) {
        Page<RDPartnerDetail> partnerDetails = partnerDetailService.findAll(pageNo, size);
        return ResponseEntity.ok(dataConverter.convertToDtoPage(partnerDetails, RDPartnerDetailResponseDto.class, pageNo, size));
    }

    // Get a partner by ID
    @GetMapping("/{id}")
    public ResponseEntity<RDPartnerDetailResponseDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(partnerDetailService.findById(id));
    }

    // Create a new partner
    @PostMapping("/{partnerId}")
    public ResponseEntity<RDPartnerDetailResponseDto> save(@PathVariable Long partnerId, @RequestBody RDPartnerDetailRequestDto requestDto) {
        RDPartnerDetail partnerDetail = partnerDetailService.save(requestDto, partnerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(dataConverter.convertToDto(partnerDetail, RDPartnerDetailResponseDto.class));
    }

    // Update an existing partner
    @PutMapping("/{id}")
    public ResponseEntity<RDPartnerDetailResponseDto> update(@RequestBody RDPartnerDetailRequestDto requestDto, @PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(partnerDetailService.update(requestDto, id));
    }
}