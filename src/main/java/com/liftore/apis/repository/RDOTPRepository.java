package com.liftore.apis.repository;

import com.liftore.apis.entity.RDOTP;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.enums.RDMessageTemplateType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface RDOTPRepository extends JpaRepository<RDOTP, Long> {
    @Transactional
    @Query("SELECT o FROM RDOTP o WHERE o.otp = :otp AND o.user = :user and o.username = :username")
    RDOTP findByOtpAndUser(@Param("otp") String otp, @Param("user") RDUser user, String username);

    @Transactional
    @Query("SELECT o FROM RDOTP o WHERE o.otp = :otp AND o.user = :user and o.username = :username and o.type = :type and o.partner= :partner")
    RDOTP findByOtpAndUserAndPartnerAndType(String otp, @Param("user") RDUser user, String username, String partner, RDMessageTemplateType type);

    @Modifying
    @Transactional
    @Query("delete from RDOTP o where o.user =:user and o.username =:username and o.partner= :partner")
    void deleteUserAllOTP(@Param("user") RDUser user, String username, String partner);

    @Transactional
    @Query("SELECT o FROM RDOTP o WHERE o.otp = :otp AND o.user = :user and o.username = :username and o.partner= :partner")
    RDOTP findByOtpAndUserAndPartner(String otp, RDUser user, String username, String partner);
}
