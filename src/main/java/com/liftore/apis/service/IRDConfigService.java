package com.liftore.apis.service;

import com.liftore.apis.dto.config.RDConfigRequestDto;
import com.liftore.apis.entity.RDConfig;
import com.liftore.apis.enums.RDConfigName;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface IRDConfigService {
    RDConfig save(RDConfigRequestDto requestDto);

    RDConfig save(RDConfig config);

    Optional<RDConfig> findById(Long id);

    Optional<RDConfig> findByConfigKeyName(String configKeyName);

    Optional<RDConfig> findByConfigKeyNameAndPartner(String configKeyName, String partner);

    @Transactional
    RDConfig update(Long id, RDConfigRequestDto requestDto);

    @Transactional
    void delete(Long id);

    Integer getConfigInteger(String partner, RDConfigName keyName, int defaultValue);

    Double getConfigDouble(String partner, RDConfigName keyName, double defaultValue);

    Boolean getConfigBoolean(String partner, RDConfigName keyName, boolean defaultValue);

    String getConfig(String partner, RDConfigName keyName, String defaultValue);

    RDConfig createConfig(String partnerName, RDConfigName configName, String value);
}