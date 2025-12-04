package com.liftore.apis.dashboard.sellerUser.repository;

import com.liftore.apis.entity.RDSeller;
import com.liftore.apis.dashboard.sellerUser.entity.RDSellerUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RDSellerUserRepository extends JpaRepository<RDSellerUser, Long> {
    Optional<RDSellerUser> findByEmail(String email);

    Page<RDSellerUser> findAllBySeller(RDSeller seller, Pageable pageable);

    Optional<RDSellerUser> findByEmailAndSeller(String email, RDSeller seller);
}