package com.liftore.apis.serviceimpl;

import com.liftore.apis.entity.RDProductVariantAttribute;
import com.liftore.apis.repository.RDProductVariantAttributeRepository;
import com.liftore.apis.service.IRDProductVariantAttributeService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RDProductVariantAttributeService implements IRDProductVariantAttributeService {
    private final RDProductVariantAttributeRepository productVariantAttributeRepository;

    public RDProductVariantAttributeService(RDProductVariantAttributeRepository productVariantAttributeRepository) {
        this.productVariantAttributeRepository = productVariantAttributeRepository;
    }

    @Override
    public RDProductVariantAttribute save(RDProductVariantAttribute productVariantAttribute) {
        return productVariantAttributeRepository.save(productVariantAttribute);
    }

    @Override
    public RDProductVariantAttribute findById(long id) {
        Optional<RDProductVariantAttribute> productVariantAttribute = productVariantAttributeRepository.findById(id);
        if(productVariantAttribute.isPresent()){
            return productVariantAttribute.get();
        }
        return null;
    }
}
