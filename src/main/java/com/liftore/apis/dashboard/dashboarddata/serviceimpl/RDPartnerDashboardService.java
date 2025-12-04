package com.liftore.apis.dashboard.dashboarddata.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dao.RDPartnerDao;
import com.liftore.apis.dashboard.dashboarddata.dto.RDPartnerDataListDto;
import com.liftore.apis.dashboard.dashboarddata.service.IRDPartnerDashboardService;
import com.liftore.apis.payment.order.RDOrderShipmentItemRepository;
import com.liftore.apis.dashboard.publisheruser.entity.RDPartnerUser;
import jakarta.servlet.http.HttpServletRequest;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import static com.liftore.apis.common.CommonUtils.*;

@Service
public class RDPartnerDashboardService implements IRDPartnerDashboardService {
    private final RDOrderShipmentItemRepository orderShipmentItemRepository;
    private final RDPartnerDao partnerDao;
    public RDPartnerDashboardService(RDOrderShipmentItemRepository orderShipmentItemRepository, RDPartnerDao partnerDao) {
        this.orderShipmentItemRepository = orderShipmentItemRepository;
        this.partnerDao = partnerDao;
    }

    @Override
    public JSONObject countOrders() {
        RDPartnerUser partnerUser = (RDPartnerUser) CommonUtils.getUserPrincipal();
        String partner = partnerUser.getPartner().getPartner();
        Long totalProcessOrders = orderShipmentItemRepository.countTotalOrdersByPartnerAndStatus(partner, processOrders);
        Object[] totalDeliveredOrders = orderShipmentItemRepository.countTotalOrdersAndRevenueByPartnerAndStatus(partner, deliveredOrders);
        Long totalCancelledOrders = orderShipmentItemRepository.countTotalOrdersByPartnerAndStatus(partner, cancelledOrders);
        return generateDashboardData(totalDeliveredOrders, totalProcessOrders, totalCancelledOrders);
    }

    @NotNull
    public static JSONObject generateDashboardData(Object[] totalDeliveredOrders, Long totalProcessOrders, Long totalCancelledOrders) {
        JSONObject json = new JSONObject();

        for (Object obj : totalDeliveredOrders) {
            Object[] record = (Object[]) obj;
            Long key = (Long) record[0];
            Object value = record[1];
            json.put("totalDeliveredOrdersRevenue", value);
            json.put("totalDeliveredOrders", key);
            json.put("totalOrders", totalProcessOrders + totalCancelledOrders + key);
        }


        json.put("totalProcessOrders", totalProcessOrders);

        json.put("totalCancelledOrders", totalCancelledOrders);

        return json;
    }

    @Override
    public Page<RDPartnerDataListDto> getOrders(HttpServletRequest request) {
        RDPartnerUser partnerUser = (RDPartnerUser)CommonUtils.getUserPrincipal();
        String partner = partnerUser.getPartner().getPartner();

        return partnerDao.findPartnerOrdersByFilter(request,partner,allOrdersStatus);
    }
}
