package com.liftore.apis.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.config.RDConfigKeyRequestDto;
import com.liftore.apis.entity.RDConfigKey;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDConfigKeyRepository;
import com.liftore.apis.service.IRDConfigKeyService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class RDConfigKeyService implements IRDConfigKeyService {
    private final RDConfigKeyRepository configKeyRepository;
    private final DataConverter dataConverter;

    public RDConfigKeyService(RDConfigKeyRepository configKeyRepository, DataConverter dataConverter) {
        this.configKeyRepository = configKeyRepository;
        this.dataConverter = dataConverter;
    }

    @Override
    public RDConfigKey save(RDConfigKeyRequestDto requestDto) {
        if (requestDto == null) {
            throw new RDBaseException("Invalid Data", HttpStatus.BAD_REQUEST.value());
        }
        return save(dataConverter.convertToEntity(requestDto, RDConfigKey.class));
    }

    @Override
    public RDConfigKey save(RDConfigKey configKey) {
        return configKeyRepository.save(configKey);
    }

    @Override
    public Page<RDConfigKey> findAll(Integer pageNo, Integer size) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        return configKeyRepository.findAllByVisibility(true, pageable);
    }

    @Override
    public Optional<RDConfigKey> findById(Long id) {
        return configKeyRepository.findById(id);
    }

    @Override
    public Optional<RDConfigKey> findByName(String name) {
        return configKeyRepository.findByNameAndVisibility(name, true);
    }

    @Transactional
    @Override
    public RDConfigKey update(Long id, RDConfigKeyRequestDto requestDto) {
        Optional<RDConfigKey> existingEntity = findById(id);
        if (existingEntity.isEmpty() || !existingEntity.get().isVisibility()) {
            throw new RDBaseException("Config Key not found", HttpStatus.NOT_FOUND.value());
        }
        RDConfigKey configKey = dataConverter.convertToEntity(requestDto, RDConfigKey.class);
        if (configKey == null) {
            throw new RDBaseException("Bad Request", HttpStatus.BAD_REQUEST.value());
        }
        RDConfigKey existingEntityData = existingEntity.get();
        existingEntityData.setDescription(requestDto.getDescription());
        existingEntityData.setName(requestDto.getName());
        existingEntityData.setGroupName(requestDto.getGroupName());
        return save(existingEntityData);
    }

    @Transactional
    @Override
    public void delete(Long id) {
        configKeyRepository.deleteById(id);
    }

    @Override
    public RDConfigKey createConfigKeyByName(String name) {
        if (!CommonUtils.isValidString(name)) {
            throw new RDBaseException("Invalid Data", HttpStatus.BAD_REQUEST.value());
        }

        Optional<RDConfigKey> existingConfigKey = configKeyRepository.findByName(name);
        if (existingConfigKey.isPresent()) {
            return existingConfigKey.get();
        }
        RDConfigKey configKey = new RDConfigKey();
        configKey.setName(name);
        configKey.setVisibility(true);
        return configKeyRepository.save(configKey);
    }
}