package com.liftore.apis.service;


import com.liftore.apis.dto.brand.RDBrandBasicDataDto;
import com.liftore.apis.dto.brand.RDBrandRequestDto;
import com.liftore.apis.entity.RDBrand;

import java.util.List;
import java.util.Optional;

public interface IRDBrandService {
    List<RDBrand> findAll();
    Optional<RDBrand> findById(Long id);
    RDBrand save(RDBrandRequestDto requestDto);
    void deleteById(Long id);
    List<RDBrandBasicDataDto> findAllBasicInfo();

    Optional<RDBrand> findByName(String brand);
}