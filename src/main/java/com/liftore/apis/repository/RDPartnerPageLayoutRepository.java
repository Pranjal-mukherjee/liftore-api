package com.liftore.apis.repository;

import com.liftore.apis.entity.RDPartnerPageLayout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RDPartnerPageLayoutRepository extends JpaRepository<RDPartnerPageLayout, Long> {
}
