package com.liftore.apis.dataimport;

import io.swagger.v3.oas.annotations.Hidden;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Hidden
@RestController
@RequestMapping("/api/v1/admin/imports")
public class RDDataImportController {

    private static final Logger logger = LoggerFactory.getLogger(RDDataImportController.class);
    private final RDDataImportService dataImportService;

    @Autowired
    public RDDataImportController(RDDataImportService dataImportService) {
        this.dataImportService = dataImportService;
    }

    @PostMapping
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam("type") String type,
                                             @RequestParam(value = "fileType", required = false) String fileType,
                                             @RequestParam("sellerEmail") String sellerEmail, @RequestParam(required = false, defaultValue = "0") Integer sheetNumber) {
        try {
            dataImportService.importData(file, type, fileType, sellerEmail, sheetNumber);
            return ResponseEntity.ok("File imported successfully");
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Error importing file: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @PostMapping("/recover-images")
    public ResponseEntity<String> recoverFile(@RequestParam("file") MultipartFile file,
                                              @RequestParam("sellerEmail") String sellerEmail, @RequestParam(required = false, defaultValue = "0") Integer sheetNumber) {
        try {
            logger.info("Seller email {} ", sellerEmail);
            dataImportService.recoverImages(file, sellerEmail, sheetNumber);
            return ResponseEntity.ok("File imported successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/update-products")
    public ResponseEntity<String> updateProducts(@RequestParam("file") MultipartFile file,
                                                 @RequestParam("sellerEmail") String sellerEmail, @RequestParam(required = false, defaultValue = "0") Integer sheetNumber) {
        try {
            dataImportService.updateProductDetails(file, sellerEmail, sheetNumber);
            return ResponseEntity.ok("File imported successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
