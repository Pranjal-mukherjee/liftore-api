package com.liftore.apis.payment.order;

import com.liftore.apis.entity.RDUser;
import com.liftore.apis.enums.RDPaymentStatus;
import com.liftore.apis.enums.RDProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface RDOrderRepository extends JpaRepository<RDOrder, Long> {
    @Query("SELECT o FROM RDOrder o WHERE o.user = :user AND o.paymentStatus <>:paymentStatus ORDER BY o.id DESC")
    List<RDOrder> findAllByUserAndPaymentStatusNotAndOrderStatusNotOrderByIdDesc(RDUser user, RDPaymentStatus paymentStatus);

    Optional<RDOrder> findByOrderId(String orderId);

    Optional<RDOrder> findByOrderIdAndPaymentStatusAndOrderStatus(String orderId, RDPaymentStatus paymentStatus, RDProductStatus productStatus);

    Optional<RDOrder> findByOrderIdAndPaymentIdAndUser(String orderId, String paymentId, RDUser user);

    Optional<RDOrder> findByPaymentId(String paymentId);

    Page<RDOrder> findAllByOrderStatus(RDProductStatus orderStatus, Pageable pageable);
}
