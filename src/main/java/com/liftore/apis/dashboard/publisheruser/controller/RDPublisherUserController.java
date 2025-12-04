package com.liftore.apis.dashboard.publisheruser.controller;

import com.liftore.apis.dashboard.publisheruser.entity.RDPartnerUser;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dashboard.publisheruser.dto.RDPublisherUserRequestDto;
import com.liftore.apis.dashboard.publisheruser.dto.RDPublisherUserResponseDto;
import com.liftore.apis.dashboard.publisheruser.service.IRDPartnerUserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dashboard/partners/users")
public class RDPublisherUserController {
    private final IRDPartnerUserService partnerUserService;
    private final DataConverter dataConverter;

    public RDPublisherUserController(IRDPartnerUserService partnerUserService, DataConverter dataConverter) {
        this.partnerUserService = partnerUserService;
        this.dataConverter = dataConverter;
    }

    @PostMapping
    public ResponseEntity<RDPublisherUserResponseDto> register(@Valid @RequestBody RDPublisherUserRequestDto publisherUserRequestDto) {
       return ResponseEntity.ok(dataConverter.convertToDto(partnerUserService.save(publisherUserRequestDto),RDPublisherUserResponseDto.class));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        partnerUserService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<RDPublisherUserResponseDto> update(@PathVariable Long id, @Valid @RequestBody RDPublisherUserRequestDto user) {
        RDPartnerUser partnerUser = partnerUserService.update(id, user);
        return ResponseEntity.ok(dataConverter.convertToDto(partnerUser, RDPublisherUserResponseDto.class));
    }
    @GetMapping
    public ResponseEntity<Page<RDPublisherUserResponseDto>> findAllByPartner(@RequestParam Long partnerId, @RequestParam(required = false, defaultValue = "0") Integer pageNo, @RequestParam(required = false, defaultValue = "25") Integer size) {
        Page<RDPartnerUser> partnerUsers = partnerUserService.findAllByPartnerId(partnerId,pageNo,size);
        return ResponseEntity.ok(dataConverter.convertToDtoPage(partnerUsers, RDPublisherUserResponseDto.class, pageNo, size));
    }
    @GetMapping("/{id}")
    public ResponseEntity<RDPublisherUserResponseDto> findById(@PathVariable Long id){
       RDPartnerUser partnerUser = partnerUserService.findById(id);
       return ResponseEntity.ok(dataConverter.convertToDto(partnerUser, RDPublisherUserResponseDto.class));
    }
}
