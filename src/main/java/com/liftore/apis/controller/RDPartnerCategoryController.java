package com.liftore.apis.controller;
import com.liftore.apis.dto.category.RDCategoryBasicDataDto;
import com.liftore.apis.service.IRDCategoryService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@Tag(name = "Partner Category")
@RestController
@RequestMapping("/api/v1/admin/partners/categories")
public class RDPartnerCategoryController {

    private final IRDCategoryService categoryService;

    public RDPartnerCategoryController(IRDCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/children/basic-info")
    public ResponseEntity<List<RDCategoryBasicDataDto>> findAllChildrenBasicInfo(@RequestParam String partner) {
        return ResponseEntity.ok(categoryService.findAllByPartner(partner));
    }
}