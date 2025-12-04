package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.config.RDConfigRequestDto;
import com.liftore.apis.entity.RDConfig;
import com.liftore.apis.entity.RDConfigKey;
import com.liftore.apis.enums.RDClause;
import com.liftore.apis.enums.RDConfigName;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDConfigRepository;
import com.liftore.apis.service.IRDConfigKeyService;
import com.liftore.apis.service.IRDConfigService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class RDConfigService implements IRDConfigService {

    private final RDConfigRepository configRepository;
    private final RDHeaderService headerService;
    private final DataConverter dataConverter;
    private final IRDConfigKeyService configKeyService;

    public RDConfigService(RDConfigRepository configRepository, RDHeaderService headerService, DataConverter dataConverter,
                           IRDConfigKeyService configKeyService) {
        this.configRepository = configRepository;
        this.headerService = headerService;
        this.dataConverter = dataConverter;
        this.configKeyService = configKeyService;
    }

    @Override
    public RDConfig save(RDConfigRequestDto requestDto) {
        if (!CommonUtils.isValidLong(requestDto.getConfigId())) {
            throw new RDBaseException("Config key id is missing", HttpStatus.BAD_REQUEST.value());
        }
        Optional<RDConfigKey> configKey = configKeyService.findById(requestDto.getConfigId());
        if (configKey.isEmpty()) {
            throw new RDBaseException("Config key not found", HttpStatus.NOT_FOUND.value());
        }
        RDConfig config = dataConverter.convertToEntity(requestDto, RDConfig.class);
        config.setId(null);
        config.setPartner(headerService.getPartner());
        config.setConfigKey(configKey.get());
        return configRepository.save(config);
    }

    @Override
    public RDConfig save(RDConfig config) {
        return configRepository.save(config);
    }

    @Override
    public Optional<RDConfig> findById(Long id) {
        if (!CommonUtils.isValidLong(id)) {
            throw new RDBaseException("Entity id is missing", HttpStatus.BAD_REQUEST.value());
        }
        return configRepository.findById(id);
    }

    @Override
    public Optional<RDConfig> findByConfigKeyName(String configKeyName) {
        return findByConfigKeyNameAndPartner(configKeyName, headerService.getPartner());
    }

    @Override
    public Optional<RDConfig> findByConfigKeyNameAndPartner(String configKeyName, String partner) {
        if (!CommonUtils.isValidString(configKeyName)) {
            throw new RDBaseException("Config key name is missing", HttpStatus.BAD_REQUEST.value());
        }
        List<RDConfig> configs = configRepository.findByConfigKeyNameAndPartner(configKeyName, partner);
        return configs != null && !configs.isEmpty() ? Optional.of(configs.getFirst()) : Optional.empty();
    }

    @Transactional
    @Override
    public RDConfig update(Long id, RDConfigRequestDto requestDto) {
        if (!CommonUtils.isValidLong(id)) {
            throw new RDBaseException("Config id is missing", HttpStatus.BAD_REQUEST.value());
        }
        Optional<RDConfig> existingConfig = configRepository.findById(id);
        if (existingConfig.isEmpty()) {
            throw new RDBaseException("Config not found", HttpStatus.NOT_FOUND.value());
        }
        RDConfig config = existingConfig.get();
        config.setValue(requestDto.getValue());
        if (CommonUtils.isValidString(requestDto.getPartner())) {
            config.setPartner(requestDto.getPartner());
        }
        config.setPartner(headerService.getPartner());
        return configRepository.save(config);
    }

    @Transactional
    @Override
    public void delete(Long id) {
        if (!CommonUtils.isValidLong(id)) {
            throw new RDBaseException("Config id is missing", HttpStatus.BAD_REQUEST.value());
        }
        configRepository.deleteById(id);
    }

    @Override
    public Integer getConfigInteger(String partner, RDConfigName keyName, int defaultValue) {
        String value = getConfig(partner, keyName, null);
        if (CommonUtils.isValidString(value)) {
            try {
                return Integer.parseInt(value);
            } catch (Exception ignored) {
            }
        }
        return defaultValue;
    }

    @Override
    public Double getConfigDouble(String partner, RDConfigName keyName, double defaultValue) {
        String value = getConfig(partner, keyName, null);
        if (CommonUtils.isValidString(value)) {
            try {
                return Double.parseDouble(value);
            } catch (Exception ignored) {
            }
        }
        return defaultValue;
    }

    @Override
    public Boolean getConfigBoolean(String partner, RDConfigName keyName, boolean defaultValue) {
        String value = getConfig(partner, keyName, null);
        if (CommonUtils.isValidString(value)) {
            try {
                return Boolean.parseBoolean(value);
            } catch (Exception ignored) {
            }
        }
        return defaultValue;
    }

    @Override
    public String getConfig(String partner, RDConfigName keyName, String defaultValue) {
        if (keyName != null && CommonUtils.isValidString(partner)) {
            Optional<RDConfig> config = findByConfigKeyNameAndPartner(keyName.toString(), partner);
            if (config.isPresent()) {
                String value = config.get().getValue();
                if (CommonUtils.isValidString(value)) {
                    return value;
                }
            }
        }
        return defaultValue;
    }

    @Override
    public RDConfig createConfig(String partnerName, RDConfigName configName, String value) {
        if (CommonUtils.isValidMultipleStrings(RDClause.AND, partnerName, value) && configName != null) {
            RDConfigKey configKey = configKeyService.createConfigKeyByName(configName.name());

            RDConfig config = new RDConfig();
            config.setPartner(partnerName);
            config.setConfigKey(configKey);
            config.setValue(value);
            return configRepository.save(config);
        }
        return null;
    }
}