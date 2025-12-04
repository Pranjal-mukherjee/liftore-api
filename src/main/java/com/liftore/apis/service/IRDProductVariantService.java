package com.liftore.apis.service;

import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.entity.RDProductVariantSpecification;

import java.util.Optional;

public interface IRDProductVariantService{
    void save(RDProductVariant variant);

    Optional<RDProductVariant> findById(Long id);
}
