package com.liftore.apis.controller;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.category.RDCategoryResponseDto;
import com.liftore.apis.dto.partner.*;
import com.liftore.apis.dto.product.RDPartnerCreationProductResponseDto;
import com.liftore.apis.entity.RDPartner;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.service.IRDPartnerDetailService;
import com.liftore.apis.service.IRDPartnerService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.json.JSONArray;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
@Tag(name = "Partner")
public class RDPartnerController {

    private final IRDPartnerService partnerService;

    private final IRDPartnerDetailService partnerDetailService;
    private final DataConverter dataConverter;

    public RDPartnerController(IRDPartnerService partnerService, IRDPartnerDetailService partnerDetailService, DataConverter dataConverter) {
        this.partnerService = partnerService;
        this.partnerDetailService = partnerDetailService;
        this.dataConverter = dataConverter;
    }

    @GetMapping("/admin/partners/{id}")
    public ResponseEntity<RDPartnerResponseDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(partnerService.findDtoById(id));
    }

    @GetMapping("/admin/partners")
    public ResponseEntity<Page<RDPartnerListingDto>> findAll(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size, @RequestParam(required = false) String searchString) {
        Page<RDPartner> partners = partnerService.findAll(pageNo, size, searchString);
        if (!partners.getContent().isEmpty()) {
            List<RDPartnerListingDto> partnerListingDtos = partners.getContent().stream().map(partner -> {
                RDPartnerListingDto partnerListingDto = dataConverter.convertToDto(partner, RDPartnerListingDto.class);
                if (partner.getPartnerDetail() != null) {
                    partnerListingDto.setPartnerDetailId(partner.getPartnerDetail().getId());
                }
                return partnerListingDto;
            }).toList();
            Page<RDPartnerListingDto> listData = new PageImpl<>(partnerListingDtos, CommonUtils.getPageable(pageNo, size), partners.getTotalElements());
            return ResponseEntity.ok(listData);
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/admin/partners")
    public ResponseEntity<RDPartnerResponseDto> save(@Valid @RequestBody RDPartnerRequestDto partner) {
        return ResponseEntity.ok(dataConverter.convertToDto(partnerService.save(partner), RDPartnerResponseDto.class));
    }

//    @PostMapping("/mapping/category")
//    public ResponseEntity<Void> parentCategoryMapping() {
//        partnerService.parentCategoryMapping();
//        return ResponseEntity.noContent().build();
//    }
//
//    @PostMapping("/mapping/product")
//    public ResponseEntity<Void> parentProductMapping() {
//        partnerService.partnerProductMapping();
//        return ResponseEntity.noContent().build();
//    }

    @PostMapping("/admin/partners/categories-by-sellers")
    public ResponseEntity<Page<RDCategoryResponseDto>> findAllCategoriesBySellers(@RequestBody List<Long> sellerIds, @RequestParam(required = false) Integer pageNo,
                                                                                  @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(partnerService.findAllCategoriesBySellers(sellerIds, pageNo, size));
    }

    @PostMapping("/admin/partners/products-by-categories-sellers")
    public ResponseEntity<Page<RDPartnerCreationProductResponseDto>> findAllProductsByCategoriesAndSellers(@Valid @RequestBody RDPartnerCreationProductRequestDto productRequestDto, @RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(partnerService.findAllProductsByCategoriesAndSellers(productRequestDto, pageNo, size));
    }

    @PutMapping("/admin/partners/{id}")
    public ResponseEntity<RDPartnerResponseDto> update(@Valid @PathVariable Long id, @RequestBody RDPartnerRequestDto partner) {
        return ResponseEntity.ok(partnerService.update(id, partner));
    }

    @GetMapping("/public/partners/details")
    public ResponseEntity<RDPartnerBasicDetailDto> findByDomain(HttpServletRequest request) {
        String domain = CommonUtils.getDomain(request, true);
        return ResponseEntity.ok(partnerService.findByDomain(domain));
    }

    @GetMapping(value = "/admin/page-layout-customization/pages/keys", produces = "application/json")
    public ResponseEntity<String> findAllKeys(@RequestParam(required = false) String sections, @RequestParam(required = false) RDPage page) {
        JSONArray jsonArray = partnerDetailService.findAllPartnerPageLayoutKeys(sections, page);
        if (jsonArray != null && !jsonArray.isEmpty()) {
            return new ResponseEntity<>(jsonArray.toString(), HttpStatus.OK);
        }
        return ResponseEntity.noContent().build();
    }
}