package com.liftore.apis.controller;

import com.liftore.apis.dto.invoice.RDExcelSheetRequestDto;
import com.liftore.apis.enums.RDSellerPaymentStatus;
import com.liftore.apis.service.IRDDownloadExcelService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@SecurityRequirement(name = "Token")
@Tag(name = "Excel")
public class RDExcelDataController {
   private final IRDDownloadExcelService downloadExcelService;

    public RDExcelDataController(IRDDownloadExcelService downloadExcelService) {
        this.downloadExcelService = downloadExcelService;
    }
    @PostMapping(value = "/download-excel",consumes = "multipart/form-data", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<byte[]> downloadExcel(@ModelAttribute RDExcelSheetRequestDto request) {
        byte[] excelData = downloadExcelService.getExcel(request);
        // Set headers for Excel download
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=orders.xlsx");
        headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        // Return the response entity
        return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
    }

}
