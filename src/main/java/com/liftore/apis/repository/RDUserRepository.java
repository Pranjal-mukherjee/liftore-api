package com.liftore.apis.repository;

import com.liftore.apis.entity.RDUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RDUserRepository extends JpaRepository<RDUser, Long> {
    @Query("from RDUser u where u.visibility=true and u.mobileNumber =:mobileNumber and u.isNumberVerified = true and u.partner =:partner")
    Optional<RDUser> findByVerifiedMobileNumberAndPartner(String mobileNumber, String partner);

    @Query("select u from RDUser u where u.visibility=true and u.mobileNumber =:mobileNumber and u.partner =:partner")
    Optional<RDUser> findByMobileNumberAndPartner(String mobileNumber, String partner);


    Optional<RDUser> findByMobileNumberAndEmail(String string, String email);

    @Query("SELECT u FROM RDUser u WHERE u.partner = :partner")
    Page<RDUser> findAllByPartner(String partner, Pageable pageable);

    @Query("from RDUser u where u.partner NOT IN(:partners)")
    Page<RDUser> findAllNotInPartner(List<String> partners, Pageable pageable);

    RDUser findByEmail(String email);


    Page<RDUser> findAllByFirstNameIsLikeOrLastNameIsLike(String firstName, String lastName,Pageable pageable);

    RDUser findBySsoUserIdAndPartner(Integer ssoUserId, String partnerName);

    RDUser findByEmailAndPartner(String email, String partnerName);
}
