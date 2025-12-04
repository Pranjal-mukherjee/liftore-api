package com.liftore.apis.payment.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RDOrderShipmentRepository extends JpaRepository<RDOrderShipment, Long> {
    RDOrderShipment findByShipmentId(String shippingId);

    Optional<RDOrderShipment> findByDeliveryServiceOrderId(String orderId);

    @Query(value =
            "SELECT COUNT(id) AS count " +
                    "FROM rdes_order_shipment " +
                    "WHERE seller_id = :sellerId AND shipment_status IN (:shipmentStatusList)",
            nativeQuery = true)
    Long countTotalOrdersBySellerAndStatus(long sellerId, List<String> shipmentStatusList);
}
