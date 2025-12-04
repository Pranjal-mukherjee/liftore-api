package com.liftore.apis.dashboard.dashboarddata.repository;

import com.liftore.apis.dashboard.dashboarddata.entity.RDSellerUpload;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RDSellerUploadRepository extends JpaRepository<RDSellerUpload, Long> {

}
