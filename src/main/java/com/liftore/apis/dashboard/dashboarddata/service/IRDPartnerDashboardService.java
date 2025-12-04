package com.liftore.apis.dashboard.dashboarddata.service;

import com.liftore.apis.dashboard.dashboarddata.dto.RDPartnerDataListDto;
import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;
import org.springframework.data.domain.Page;

public interface IRDPartnerDashboardService {
    JSONObject countOrders();

    Page<RDPartnerDataListDto> getOrders(HttpServletRequest request);
}
