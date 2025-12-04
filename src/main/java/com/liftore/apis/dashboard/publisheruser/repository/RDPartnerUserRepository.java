package com.liftore.apis.dashboard.publisheruser.repository;

import com.liftore.apis.dashboard.publisheruser.entity.RDPartnerUser;
import com.liftore.apis.entity.RDPartner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RDPartnerUserRepository extends JpaRepository<RDPartnerUser,Long> {

    Optional<RDPartnerUser> findByEmail(String email);

    Page<RDPartnerUser> findAllByPartner(Optional<RDPartner> partnerOptional, Pageable pageable);
}
