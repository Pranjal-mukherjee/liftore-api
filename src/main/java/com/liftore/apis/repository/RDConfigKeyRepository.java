package com.liftore.apis.repository;

import com.liftore.apis.entity.RDConfigKey;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RDConfigKeyRepository extends JpaRepository<RDConfigKey, Long> {
    Page<RDConfigKey> findAllByVisibility(boolean visibility, Pageable pageable);

    Optional<RDConfigKey> findByName(String keyName);

    Optional<RDConfigKey> findByNameAndVisibility(String name, boolean b);

    Optional<RDConfigKey> findByIdAndVisibility(Long id, boolean b);
}
