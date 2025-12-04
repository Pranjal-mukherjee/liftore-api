package com.liftore.apis.authentication.repository;

import com.liftore.apis.authentication.entity.RDOTPRequestLimit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
@Repository
public interface RDOTPLimitRepository extends JpaRepository<RDOTPRequestLimit,Long> {
    Optional<RDOTPRequestLimit> findByMobileNumberAndRequestDate(String mobileNumber, LocalDate requestDate);
}
