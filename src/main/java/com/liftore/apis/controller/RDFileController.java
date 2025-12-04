package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.enums.RDFileType;
import com.liftore.apis.service.IRDFileService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@SecurityRequirement(name = "APIKey")
@Tag(name = "File")
@Controller
@RequestMapping("/api/v1/admin/files")
public class RDFileController {
    private final IRDFileService fileService;
    private final DataConverter dataConverter;

    public RDFileController(IRDFileService fileService, DataConverter dataConverter) {
        this.fileService = fileService;
        this.dataConverter = dataConverter;
    }

    @ResponseBody
    @RequestMapping(method = RequestMethod.POST, consumes = "multipart/form-data")
    public List<RDFileDto> save(@RequestParam List<MultipartFile> files) {
        return dataConverter.convertToDtoList(fileService.saveAll(files, true), RDFileDto.class);
    }

    @ResponseBody
    @GetMapping
    public ResponseEntity<Page<RDFileDto>> findAll(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size,@RequestParam(required = false) RDFileType type) {
        return ResponseEntity.ok(dataConverter.convertToDtoPage(fileService.findAll(pageNo, size,type), RDFileDto.class, pageNo, size));
    }
    @ResponseBody
    @DeleteMapping
    public ResponseEntity<String> delete(@RequestParam String name) {
        return ResponseEntity.ok(fileService.delete(name));
    }
}