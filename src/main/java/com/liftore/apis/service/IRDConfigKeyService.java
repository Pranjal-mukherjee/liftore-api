package com.liftore.apis.service;

import com.liftore.apis.dto.config.RDConfigKeyRequestDto;
import com.liftore.apis.entity.RDConfigKey;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface IRDConfigKeyService {
    RDConfigKey save(RDConfigKeyRequestDto requestDto);

    RDConfigKey save(RDConfigKey configKey);

    Page<RDConfigKey> findAll(Integer pageNo, Integer size);

    Optional<RDConfigKey> findById(Long id);

    Optional<RDConfigKey> findByName(String name);

    @Transactional
    RDConfigKey update(Long id, RDConfigKeyRequestDto requestDto);

    @Transactional
    void delete(Long id);

    RDConfigKey createConfigKeyByName(String name);
}