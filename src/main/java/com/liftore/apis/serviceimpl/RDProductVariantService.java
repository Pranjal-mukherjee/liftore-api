package com.liftore.apis.serviceimpl;

import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.entity.RDProductVariantSpecification;
import com.liftore.apis.repository.RDProductVariantRepository;
import com.liftore.apis.service.IRDProductVariantService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RDProductVariantService implements IRDProductVariantService {
    private final RDProductVariantRepository productVariantRepository;

    public RDProductVariantService(RDProductVariantRepository productVariantRepository) {
        this.productVariantRepository = productVariantRepository;
    }

    @Override
    public void save(RDProductVariant variant) {
        productVariantRepository.save(variant);
    }

    @Override
    public Optional<RDProductVariant> findById(Long id) {
        return productVariantRepository.findById(id);
    }

}
