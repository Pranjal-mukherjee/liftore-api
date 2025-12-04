package com.liftore.apis.service;

import com.liftore.apis.entity.RDProductVariantAttribute;

public interface IRDProductVariantAttributeService {
    RDProductVariantAttribute save(RDProductVariantAttribute productVariantAttribute);

    RDProductVariantAttribute findById(long id);
}
