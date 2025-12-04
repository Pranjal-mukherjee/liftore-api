package com.liftore.apis.service;

import com.liftore.apis.dto.filter.RDFilterDataResponseDto;
import com.liftore.apis.entity.RDFilterAttribute;

import java.util.List;
import java.util.Optional;

public interface IRDFilterAttributeService {
    List<RDFilterAttribute> findAll();

    Optional<RDFilterAttribute> findById(Long id);

    List<RDFilterDataResponseDto> findAllByURL(String url, String search);
}
