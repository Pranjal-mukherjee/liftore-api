package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.config.RDConfigRequestDto;
import com.liftore.apis.dto.config.RDConfigResponseDto;
import com.liftore.apis.entity.RDConfig;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.service.IRDConfigService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Tag(name = "Configuration")
@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Partner")
@RestController
@RequestMapping("/api/v1/admin/configs")
public class RDConfigController {

    private final IRDConfigService configService;
    private final DataConverter dataConverter;

    public RDConfigController(IRDConfigService configService, DataConverter dataConverter) {
        this.configService = configService;
        this.dataConverter = dataConverter;
    }

    @SecurityRequirement(name = "Token")
    @PostMapping
    public ResponseEntity<RDConfigResponseDto> save(@RequestBody RDConfigRequestDto requestDto) {
        RDConfig config = configService.save(requestDto);
        RDConfigResponseDto responseDto = dataConverter.convertToDto(config, RDConfigResponseDto.class);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RDConfigResponseDto> findById(@PathVariable Long id) {
        Optional<RDConfig> configOptional = configService.findById(id);
        if (configOptional.isEmpty()) {
            throw new RDBaseException("Config not found", HttpStatus.NOT_FOUND.value());
        }
        RDConfigResponseDto responseDto = dataConverter.convertToDto(configOptional.get(), RDConfigResponseDto.class);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @GetMapping("/key/{configKeyName}")
    public ResponseEntity<RDConfigResponseDto> findByConfigKeyName(@PathVariable String configKeyName) {
        Optional<RDConfig> configOptional = configService.findByConfigKeyName(configKeyName);
        if (configOptional.isEmpty()) {
            throw new RDBaseException("Config not found", HttpStatus.NOT_FOUND.value());
        }
        RDConfigResponseDto responseDto = dataConverter.convertToDto(configOptional.get(), RDConfigResponseDto.class);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @SecurityRequirement(name = "Token")
    @PutMapping("/{id}")
    public ResponseEntity<RDConfigResponseDto> update(@PathVariable Long id, @RequestBody RDConfigRequestDto requestDto) {
        RDConfig updatedConfig = configService.update(id, requestDto);
        RDConfigResponseDto responseDto = dataConverter.convertToDto(updatedConfig, RDConfigResponseDto.class);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

    @SecurityRequirement(name = "Token")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        configService.delete(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}