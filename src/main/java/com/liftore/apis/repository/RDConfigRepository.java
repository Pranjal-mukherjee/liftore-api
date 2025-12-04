package com.liftore.apis.repository;

import com.liftore.apis.entity.RDConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RDConfigRepository extends JpaRepository<RDConfig, Long> {
    @Query("from RDConfig ck where ck.configKey.name =:configKeyName and partner =:partner")
    List<RDConfig> findByConfigKeyNameAndPartner(String configKeyName, String partner);
}
