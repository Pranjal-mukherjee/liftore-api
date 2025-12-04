package com.liftore.apis.service;

import com.liftore.apis.entity.RDAdmin;

import java.util.List;
import java.util.Optional;

public interface IRDAdminService {
    List<RDAdmin> findAll();

    Optional<RDAdmin> findById(Long id);

    RDAdmin save(RDAdmin admin);

    void deleteById(Long id);

    Optional<RDAdmin> findByEmail(String email);
}
