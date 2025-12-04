package com.liftore.apis.repository;

import com.liftore.apis.entity.RDUser;
import com.liftore.apis.entity.RDUserAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RDUserAddressRepository extends JpaRepository<RDUserAddress, Long> {
    List<RDUserAddress> findByUserId(Long userId);
    Optional<RDUserAddress> findByIdAndUser(long id, RDUser user);
    List<RDUserAddress> findAllByUser(RDUser user);
}