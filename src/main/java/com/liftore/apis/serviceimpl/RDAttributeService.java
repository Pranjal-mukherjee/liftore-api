package com.liftore.apis.serviceimpl;


import com.liftore.apis.entity.RDAttribute;
import com.liftore.apis.repository.RDAttributeRepository;
import com.liftore.apis.service.IRDAttributeService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RDAttributeService implements IRDAttributeService {
    private final RDAttributeRepository attributeRepository;

    public RDAttributeService(RDAttributeRepository attributeRepository) {
        this.attributeRepository = attributeRepository;
    }

    @Override
    public List<RDAttribute> findAll() {
        return attributeRepository.findAll();
    }

    @Override
    public Optional<RDAttribute> findById(Long id) {
        return this.attributeRepository.findById(id);
    }

    @Override
    public RDAttribute save(RDAttribute entity) {
        return null;
    }

    @Override
    public void deleteById(Long aLong) {

    }

    @Override
    public List<RDAttribute> findAllByCategory(long categoryId) {
        return attributeRepository.findAllByCategory(categoryId);
    }
}
