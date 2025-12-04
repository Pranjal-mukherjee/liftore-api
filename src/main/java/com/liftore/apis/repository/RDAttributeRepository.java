package com.liftore.apis.repository;

import com.liftore.apis.entity.RDAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RDAttributeRepository extends JpaRepository<RDAttribute, Long> {
    @Query("SELECT a FROM RDAttribute a JOIN a.categories c WHERE c.id = :categoryId")
    List<RDAttribute> findAllByCategory(long categoryId);

    Optional<RDAttribute> findByDisplayName(String displayName);
}
