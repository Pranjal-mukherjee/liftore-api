package com.liftore.apis.dashboard.dashboarddata.controller;


import com.liftore.apis.dashboard.dashboarddata.dto.RDAdminUploadResponseDto;
import com.liftore.apis.dashboard.dashboarddata.dto.RDSellerUploadRequestDto;
import com.liftore.apis.dashboard.dashboarddata.dto.RDSellerUploadResponseDto;
import com.liftore.apis.dashboard.dashboarddata.entity.RDSellerUpload;
import com.liftore.apis.dashboard.dashboarddata.service.IRDSellerDashboardService;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.category.RDCategoryRequestDto;
import com.liftore.apis.entity.RDFile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name = "Token")
@Tag(name = "seller-file-uploads")
@SecurityRequirement(name = "APIKey")
public class RDSellerUploadController {
    private final DataConverter dataConverter;
    private final IRDSellerDashboardService dashboardService;
    public RDSellerUploadController(DataConverter dataConverter, IRDSellerDashboardService dashboardService) {
        this.dataConverter = dataConverter;
        this.dashboardService = dashboardService;
    }

    @PostMapping(value = "/dashboard/sellers/products/upload", consumes = "multipart/form-data")
    @Operation(summary = "Uploads Products File", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(mediaType = "multipart/form-data", schema = @Schema(implementation = MultipartFile.class))))
    public ResponseEntity<RDSellerUploadResponseDto> uploadProducts(MultipartFile file) {
        return ResponseEntity.ok(dataConverter.convertToDto(dashboardService.uploadFile(file), RDSellerUploadResponseDto.class));
    }
    @GetMapping("/dashboard/sellers/products/upload")
    public ResponseEntity<Page<RDSellerUploadResponseDto>> findAllUploads(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(dashboardService.findAllUploads(pageNo,size));
    }
    @GetMapping("/admin/sellers/products/upload/{id}")
    public ResponseEntity<RDAdminUploadResponseDto> findById(@PathVariable Long id) {
        Optional<RDSellerUpload> sellerUploadOptional = dashboardService.findById(id);
        if (sellerUploadOptional.isPresent()) {
            RDSellerUpload sellerUpload = sellerUploadOptional.get();
            return ResponseEntity.ok(dataConverter.convertToDto(sellerUpload, RDAdminUploadResponseDto.class));
        }
       return ResponseEntity.notFound().build();
    }
    @PutMapping("/admin/sellers/products/upload/{id}")
    @Operation(summary = "Update Status For Uploaded File", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(mediaType = "application/json", schema = @Schema(implementation = RDSellerUploadRequestDto.class))))
    public ResponseEntity<RDSellerUploadResponseDto> updateById(@PathVariable Long id, @RequestBody RDSellerUploadRequestDto requestDto) {
        return ResponseEntity.ok(dataConverter.convertToDto(dashboardService.updateStatus(id,requestDto),RDSellerUploadResponseDto.class));
    }
    @GetMapping("/admin/sellers/products/download/{id}")
    public ResponseEntity<byte[]> downloadExcel(@PathVariable Long id) throws IOException {
        Optional<RDSellerUpload> sellerUploadOptional = dashboardService.findById(id);
        if (sellerUploadOptional.isPresent()) {
            RDSellerUpload sellerUpload = sellerUploadOptional.get();
            RDFile file = sellerUpload.getFile();
            byte[] data = dashboardService.downloadFile(file);
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename= " + file.getDisplayName());
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            return new ResponseEntity<>(data, headers, HttpStatus.OK);
        }
        return ResponseEntity.notFound().build();
    }
    @GetMapping("/admin/sellers/products/upload")
    public ResponseEntity<Page<RDAdminUploadResponseDto>> findAllAdminUploads(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(dashboardService.findAllUploadsForAdmin(pageNo,size));
    }
}
