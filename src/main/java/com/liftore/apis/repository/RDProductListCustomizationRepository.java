package com.liftore.apis.repository;

import com.liftore.apis.entity.RDProductListCustomization;
import com.liftore.apis.enums.RDPage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RDProductListCustomizationRepository extends JpaRepository<RDProductListCustomization, Long> {

    Page<RDProductListCustomization> findAllByPartner(String partner, Pageable pageable);

    List<RDProductListCustomization> findAllByPartner(String partner);

    Optional<RDProductListCustomization> findByKeyNameAndPartner(String keyName, String partnerName);

    @Query("from RDProductListCustomization pc where pc.keyName = :keyName and pc.partner = :partnerName and pc.page = :page")
    Optional<RDProductListCustomization> findByKeyNameAndPartnerAndPage(String keyName, RDPage page, String partnerName);
}