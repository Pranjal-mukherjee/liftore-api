package com.liftore.apis.service;

import com.liftore.apis.base.IRDBaseService;
import com.liftore.apis.entity.RDAttribute;

import java.util.List;


public interface IRDAttributeService extends IRDBaseService<RDAttribute, Long> {
    List<RDAttribute> findAllByCategory(long categoryId);
}
