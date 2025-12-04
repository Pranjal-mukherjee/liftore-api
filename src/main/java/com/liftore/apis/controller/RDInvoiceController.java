package com.liftore.apis.controller;

import com.liftore.apis.service.IRDInvoiceService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1")
public class RDInvoiceController {

    @Value("${file.upload.docs.path}")
    private String BASE_PATH;
    private final IRDInvoiceService invoiceService;

    public RDInvoiceController(IRDInvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping("/secure/user/invoice/{orderId}")
    public ResponseEntity<InputStreamResource> downloadInvoice(@PathVariable String orderId) throws IOException {
        BufferedInputStream resource = null;
        String fileName = "order-" + orderId + "-invoice.pdf";
        String invoicePath = BASE_PATH + "invoices/customer-invoice/" + orderId + "/" + fileName;

        Path path = Paths.get(invoicePath);
        if (Files.exists(path)) {
            resource = new BufferedInputStream(Files.newInputStream(path));
        } else {
            resource = invoiceService.getShipmentInvoice(orderId);
        }
        if (resource == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Order-" + orderId + "-invoice.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(new InputStreamResource(resource));
        } catch (Exception e) {
            e.printStackTrace();
            // Return an internal server error if an exception occurs
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/admin/{orderId}/{shippingId}")
    public ResponseEntity<InputStreamResource> downloadShipmentInvoiceWithLabel(@PathVariable String orderId, @PathVariable String shippingId) throws IOException {
        BufferedInputStream resource = null;
        resource = invoiceService.getShipLabelInvoice(shippingId, orderId);
        if (resource == null) {
            return ResponseEntity.notFound().build();
        }
        try {
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Shipment-label-" + orderId + "-invoice.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(new InputStreamResource(resource));
        } catch (Exception e) {
            e.printStackTrace();
            // Return an internal server error if an exception occurs
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/admin/{sellerId}")
    public ResponseEntity<InputStreamResource> downloadSellerInvoice(@PathVariable Long sellerId, @RequestParam Instant fromDate, @RequestParam Instant toDate) throws IOException {
        BufferedInputStream resource = invoiceService.getSellerInvoice(sellerId, fromDate, toDate);
        if (resource == null) {
            // Return 404 if the invoice is not found
            return ResponseEntity.notFound().build();
        }
        try {
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=seller-" + sellerId + "-invoice.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(new InputStreamResource(resource));
        } catch (Exception e) {
            e.printStackTrace();
            // Return an internal server error if an exception occurs
            return ResponseEntity.status(500).build();
        }
    }
}
