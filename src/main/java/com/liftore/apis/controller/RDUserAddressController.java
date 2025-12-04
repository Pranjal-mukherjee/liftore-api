package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.user.address.RDUserAddressRequestDto;
import com.liftore.apis.dto.user.address.RDUserAddressResponseDto;
import com.liftore.apis.entity.RDUserAddress;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.service.IRDUserAddressService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Tag(name = "User Address")
@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
@RestController
@RequestMapping("/api/v1/secure/users/addresses")
public class RDUserAddressController {
    private final IRDUserAddressService userAddressService;
    private final DataConverter dataConverter;

    public RDUserAddressController(IRDUserAddressService userAddressService, DataConverter dataConverter) {
        this.userAddressService = userAddressService;
        this.dataConverter = dataConverter;
    }

    @GetMapping
    public ResponseEntity<List<RDUserAddressResponseDto>> findAll() {
        List<RDUserAddress> addresses = userAddressService.findAll();
        List<RDUserAddressResponseDto> responseDtos = dataConverter.convertToDtoList(addresses, RDUserAddressResponseDto.class);
        return ResponseEntity.ok(responseDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RDUserAddressResponseDto> findById(@PathVariable Long id) {
        Optional<RDUserAddress> address = userAddressService.findById(id);
        if (address.isEmpty()) {
            throw new RDBaseException("Address not found", HttpStatus.NOT_FOUND.value());
        }
        RDUserAddressResponseDto responseDto = dataConverter.convertToDto(address.get(), RDUserAddressResponseDto.class);
        return ResponseEntity.ok(responseDto);
    }


    @PostMapping
    public ResponseEntity<RDUserAddressResponseDto> save(@Valid @RequestBody RDUserAddressRequestDto requestDto) {
        RDUserAddress savedAddress = userAddressService.save(requestDto);
        RDUserAddressResponseDto responseDto = dataConverter.convertToDto(savedAddress, RDUserAddressResponseDto.class);
        return ResponseEntity.ok(responseDto);
    }

    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity<RDUserAddressResponseDto> update(@Valid @PathVariable Long id, @RequestBody RDUserAddressRequestDto requestDto) {
        RDUserAddress updatedAddress = userAddressService.update(id, requestDto);
        RDUserAddressResponseDto responseDto = dataConverter.convertToDto(updatedAddress, RDUserAddressResponseDto.class);
        return ResponseEntity.ok(responseDto);
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userAddressService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}