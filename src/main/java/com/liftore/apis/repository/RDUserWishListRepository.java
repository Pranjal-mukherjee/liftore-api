package com.liftore.apis.repository;

import com.liftore.apis.entity.RDUser;
import com.liftore.apis.entity.RDUserWishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RDUserWishListRepository extends JpaRepository<RDUserWishlist, Long> {
    RDUserWishlist findByUserAndProductIdAndPartner(RDUser user, Long productId, String partner);

    @Query(value = "SELECT rw.productId FROM  RDUserWishlist rw WHERE rw.user = :user AND rw.partner = :partner")
    List<Long> findByUserAndPartner(RDUser user, String partner);

    void deleteByUserAndProductIdAndPartner(RDUser user, Long productId, String partner);
}
