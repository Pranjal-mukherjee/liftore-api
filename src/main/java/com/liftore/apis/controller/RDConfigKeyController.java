package com.liftore.apis.controller;

import com.liftore.apis.dto.config.RDConfigKeyRequestDto;
import com.liftore.apis.dto.config.RDConfigKeyResponseDto;
import com.liftore.apis.entity.RDConfigKey;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.service.IRDConfigKeyService;
import com.liftore.apis.dataconverter.DataConverter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Tag(name = "Configuration Key")
@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@RestController
@RequestMapping("/api/v1/admin/config-keys")
public class RDConfigKeyController {

    private final IRDConfigKeyService configKeyService;
    private final DataConverter dataConverter;

    public RDConfigKeyController(IRDConfigKeyService configKeyService, DataConverter dataConverter) {
        this.configKeyService = configKeyService;
        this.dataConverter = dataConverter;
    }

    @PostMapping
    public ResponseEntity<RDConfigKeyResponseDto> save(@RequestBody RDConfigKeyRequestDto requestDto) {
        RDConfigKey configKey = configKeyService.save(requestDto);
        RDConfigKeyResponseDto responseDto = dataConverter.convertToDto(configKey, RDConfigKeyResponseDto.class);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<RDConfigKeyResponseDto>> findAll(@RequestParam(value = "pageNo", defaultValue = "0") Integer pageNo,
                                                                @RequestParam(value = "size", defaultValue = "25") Integer size) {
        Page<RDConfigKey> configKeys = configKeyService.findAll(pageNo, size);
        Page<RDConfigKeyResponseDto> responseDtos = dataConverter.convertToDtoPage(configKeys, RDConfigKeyResponseDto.class, pageNo, size);
        return new ResponseEntity<>(responseDtos, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RDConfigKeyResponseDto> findById(@PathVariable Long id) {
        Optional<RDConfigKey> configKeyOptional = configKeyService.findById(id);
        if (configKeyOptional.isEmpty()) {
            throw new RDBaseException("Config Key not found", HttpStatus.NOT_FOUND.value());
        }
        RDConfigKeyResponseDto responseDto = dataConverter.convertToDto(configKeyOptional.get(), RDConfigKeyResponseDto.class);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<RDConfigKeyResponseDto> findByName(@PathVariable String name) {
        Optional<RDConfigKey> configKeyOptional = configKeyService.findByName(name);
        if (configKeyOptional.isEmpty()) {
            throw new RDBaseException("Config Key not found", HttpStatus.NOT_FOUND.value());
        }
        RDConfigKeyResponseDto responseDto = dataConverter.convertToDto(configKeyOptional.get(), RDConfigKeyResponseDto.class);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RDConfigKeyResponseDto> update(@PathVariable Long id, @RequestBody RDConfigKeyRequestDto requestDto) {
        RDConfigKey updatedConfigKey = configKeyService.update(id, requestDto);
        RDConfigKeyResponseDto responseDto = dataConverter.convertToDto(updatedConfigKey, RDConfigKeyResponseDto.class);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        configKeyService.delete(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
