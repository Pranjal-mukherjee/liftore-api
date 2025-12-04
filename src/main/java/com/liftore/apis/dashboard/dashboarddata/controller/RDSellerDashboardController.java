package com.liftore.apis.dashboard.dashboarddata.controller;

import com.liftore.apis.dashboard.dashboarddata.dto.RDSellerDataListDto;
import com.liftore.apis.dashboard.dashboarddata.dto.RDSellerUploadResponseDto;
import com.liftore.apis.dashboard.dashboarddata.service.IRDSellerDashboardService;
import com.liftore.apis.dataconverter.DataConverter;
import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/dashboard/sellers/analytics")
public class RDSellerDashboardController {
    private final IRDSellerDashboardService dashboardService;


    public RDSellerDashboardController(IRDSellerDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping(value = "/counts/orders", produces = "application/json")
    public ResponseEntity<String> countOrders() {
        JSONObject jsonObject = dashboardService.countOrders();
        if (jsonObject != null) {
            return new ResponseEntity<>(jsonObject.toString(), HttpStatus.OK);
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/orders")
    public ResponseEntity<Page<RDSellerDataListDto>> getSellerOrders(HttpServletRequest request) {
        return ResponseEntity.ok(dashboardService.getOrders(request));
    }

}
