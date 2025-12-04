package com.liftore.apis.payment.order;

import com.liftore.apis.dashboard.dashboarddata.dto.RDSellerDataListDto;
import com.liftore.apis.entity.RDSeller;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.enums.RDProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RDOrderShipmentItemRepository extends JpaRepository<RDOrderShipmentItem, Long> {
    @Query("select si from RDOrderShipmentItem si where si.orderShipment.order.id =:orderPrimaryId and si.productId =:productId and si.variantId =:variantId and si.partner =:partnerName and si.orderShipment.order.user =:user")
    Optional<RDOrderShipmentItem> findByOrderIdAndProductIdAndVariantIdAndPartnerAndUser(Long orderPrimaryId, Long productId, Long variantId, String partnerName, RDUser user);
    @Query("select si from RDOrderShipmentItem si where si.orderShipment.seller.id =:sellerId")
    List<RDOrderShipmentItem> findBySeller(Long sellerId);

    @Query(value =
            "SELECT COUNT(si.id) AS count " +
                    "FROM rdes_order_shipment_item si JOIN rdes_order_shipment s on si.order_shipment_id=s.id " +
                    "WHERE s.seller_id = :sellerId AND si.shipment_item_status IN (:shipmentStatusList)",
            nativeQuery = true)
    Long countTotalOrdersBySellerAndStatus(Long sellerId, List<String> shipmentStatusList);
    @Query("SELECT COUNT(si.id) FROM RDOrderShipmentItem si WHERE si.partner = :partner AND si.shipmentItemStatus IN (:allOrders)")
    Long countTotalOrdersByPartnerAndStatus(String partner, List<String> allOrders);
    @Query("SELECT count(si.id),sum(si.totalPrice)  FROM RDOrderShipmentItem si WHERE  si.partner = :partner AND si.shipmentItemStatus IN (:deliveredOrders)")
    Object[] countTotalOrdersAndRevenueByPartnerAndStatus(String partner, List<String> deliveredOrders);
    @Query(value =
            "SELECT COUNT(si.id) AS count , sum(si.total_price)" +
                    "FROM rdes_order_shipment_item si JOIN rdes_order_shipment s on si.order_shipment_id=s.id " +
                    "WHERE s.seller_id = :sellerId AND si.shipment_item_status IN (:deliveredOrders)",
            nativeQuery = true)
    Object[] countTotalOrdersAndRevenueBySellerAndStatus(Long sellerId, List<String> deliveredOrders);
}
