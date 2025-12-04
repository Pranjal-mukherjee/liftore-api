package com.liftore.apis.serviceimpl;

import com.liftore.apis.dto.attribute.RDAttributePropertyRequestDto;
import com.liftore.apis.entity.RDAttributeProperty;
import com.liftore.apis.repository.RDAttributePropertyRepository;
import com.liftore.apis.service.IRDAttributePropertyService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RDAttributePropertyService implements IRDAttributePropertyService {
    private final RDAttributePropertyRepository attributePropertyRepository;

    public RDAttributePropertyService(RDAttributePropertyRepository attributePropertyRepository) {
        this.attributePropertyRepository = attributePropertyRepository;
    }

    @Override
    public List<RDAttributeProperty> findAll() {
        return null;
    }

    @Override
    public Optional<RDAttributeProperty> findById(Long id) {
        return attributePropertyRepository.findById(id);
    }

    @Override
    public RDAttributeProperty save(RDAttributePropertyRequestDto property) {
        return null;
    }

    @Override
    public void deleteById(Long id) {

    }

    @Override
    public Optional<RDAttributeProperty> findByName(String color) {
        return attributePropertyRepository.findByName(color);
    }
}
