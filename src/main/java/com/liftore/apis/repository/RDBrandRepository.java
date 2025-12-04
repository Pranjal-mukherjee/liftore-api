package com.liftore.apis.repository;

import com.liftore.apis.dto.brand.RDBrandBasicDataDto;
import com.liftore.apis.entity.RDBrand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RDBrandRepository extends JpaRepository<RDBrand, Long> {
    @Query("select new com.liftore.apis.dto.brand.RDBrandBasicDataDto(b.id,b.name,tagline) from RDBrand b")
    List<RDBrandBasicDataDto> findAllBasicInfo();

    Optional<RDBrand> findByName(String brand);
}