package com.liftore.apis.dashboard.dashboarddata.controller;

import com.liftore.apis.dashboard.dashboarddata.dto.RDPartnerDataListDto;
import com.liftore.apis.dashboard.dashboarddata.service.IRDPartnerDashboardService;
import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard/partners/analytics")
public class RDPartnerDashboardController {

    private final IRDPartnerDashboardService dashboardService;

    public RDPartnerDashboardController(IRDPartnerDashboardService dashboardService) {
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
    public ResponseEntity<Page<RDPartnerDataListDto>> getPartnerOrders(HttpServletRequest request) {
        return ResponseEntity.ok(dashboardService.getOrders(request));
    }

}
