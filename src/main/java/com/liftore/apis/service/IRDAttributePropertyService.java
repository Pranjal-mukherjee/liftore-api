package com.liftore.apis.service;

import com.liftore.apis.dto.attribute.RDAttributePropertyRequestDto;
import com.liftore.apis.entity.RDAttributeProperty;

import java.util.List;
import java.util.Optional;

public interface IRDAttributePropertyService {
    List<RDAttributeProperty> findAll();
    Optional<RDAttributeProperty> findById(Long id);
    RDAttributeProperty save(RDAttributePropertyRequestDto property);
    void deleteById(Long id);

    Optional<RDAttributeProperty> findByName(String color);
}
