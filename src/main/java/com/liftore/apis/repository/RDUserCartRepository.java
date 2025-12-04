package com.liftore.apis.repository;

import com.liftore.apis.entity.RDUser;
import com.liftore.apis.entity.RDUserCart;
import com.liftore.apis.enums.RDProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RDUserCartRepository extends JpaRepository<RDUserCart, Long> {
    RDUserCart findByUserAndPartnerAndProductIdAndVariantIdAndStatus(RDUser user, String partner, Long productId, Long productVariantId, RDProductStatus rdProductStatus);

    Optional<RDUserCart> findByIdAndPartner(Long cartId, String partner);

    void deleteByUserAndIdAndPartner(RDUser user, Long id, String partner);

    List<RDUserCart> findAllByUserAndPartner(RDUser user, String partner);

    List<RDUserCart> findAllByUserAndPartnerAndStatus(RDUser rdUser, String partnerName, RDProductStatus rdProductStatus);

}