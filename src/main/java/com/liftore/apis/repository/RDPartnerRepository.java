package com.liftore.apis.repository;

import com.liftore.apis.entity.RDPartner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RDPartnerRepository extends JpaRepository<RDPartner, Long> {
    RDPartner findByEmail(String email);

    RDPartner findByMobileNumber(String mobileNumber);

    @Query("from RDPartner p where p.partner =:partnerName and p.visibility=true")
    RDPartner findByPartner(String partnerName);

    @Query("SELECT r FROM RDPartner r LEFT JOIN r.otherDomains od WHERE r.domain = :domain OR od IN :otherDomains")
    Optional<RDPartner> findByDomainOrOtherDomains(String domain, List<String> otherDomains);

    Page<RDPartner> findAllByNameIsLike(String name, Pageable pageable);

}