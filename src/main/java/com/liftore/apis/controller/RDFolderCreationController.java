package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.foldercreation.RDFolderCreationRequestDto;
import com.liftore.apis.dto.foldercreation.RDFolderCreationResponseDto;
import com.liftore.apis.entity.RDFolderCreation;
import com.liftore.apis.service.IRDFolderCreationService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/folder-creation")
public class RDFolderCreationController {

    private final IRDFolderCreationService folderCreationService;
    private final DataConverter dataConverter;

    public RDFolderCreationController(IRDFolderCreationService folderCreationService, DataConverter dataConverter) {
        this.folderCreationService = folderCreationService;
        this.dataConverter = dataConverter;
    }

    @PostMapping
    public ResponseEntity<RDFolderCreationResponseDto> save(@RequestBody RDFolderCreationRequestDto requestDto) {
        RDFolderCreation createdEntity = folderCreationService.save(requestDto);
        RDFolderCreationResponseDto responseDto = dataConverter.convertToDto(createdEntity, RDFolderCreationResponseDto.class);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RDFolderCreationResponseDto> update(@PathVariable Long id, @RequestBody RDFolderCreationRequestDto requestDto) {
        RDFolderCreation entity = dataConverter.convertToEntity(requestDto, RDFolderCreation.class);
        entity.setId(id);
        RDFolderCreation updatedEntity = folderCreationService.update(entity);
        RDFolderCreationResponseDto responseDto = dataConverter.convertToDto(updatedEntity, RDFolderCreationResponseDto.class);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping
    public ResponseEntity<Page<RDFolderCreationResponseDto>> findAll(@RequestParam(defaultValue = "0") Integer pageNo,
                                                                    @RequestParam(defaultValue = "25") Integer size) {
        Page<RDFolderCreation> entities = folderCreationService.findAll(pageNo, size);
        if (entities == null || entities.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        Page<RDFolderCreationResponseDto> responseDtos = dataConverter.convertToDtoPage(entities, RDFolderCreationResponseDto.class, pageNo, size);
        return ResponseEntity.ok(responseDtos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        folderCreationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}