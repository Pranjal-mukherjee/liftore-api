package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.pageelement.RDPageElementRequestDto;
import com.liftore.apis.dto.pageelement.RDPageElementResponseDto;
import com.liftore.apis.entity.RDPageElement;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.enums.RDSection;
import com.liftore.apis.enums.RDTheme;
import com.liftore.apis.service.IRDPageElementService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "Page Elements")
@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
@RestController
@RequestMapping("/api/v1")
public class RDPageElementController {

    private final IRDPageElementService pageElementService;
    private final DataConverter dataConverter;

    public RDPageElementController(IRDPageElementService pageElementService, DataConverter dataConverter) {
        this.pageElementService = pageElementService;
        this.dataConverter = dataConverter;
    }

    @PostMapping("/admin/page-elements")
    public ResponseEntity<RDPageElementResponseDto> save(@RequestBody RDPageElementRequestDto requestDto) {
        RDPageElement pageElement = pageElementService.save(requestDto);
        RDPageElementResponseDto response = dataConverter.convertToDto(pageElement, RDPageElementResponseDto.class);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/admin/page-elements/{id}")
    public ResponseEntity<RDPageElementResponseDto> update(@PathVariable Long id, @RequestBody RDPageElementRequestDto requestDto) {
        RDPageElement pageElement = pageElementService.update(id, requestDto);
        RDPageElementResponseDto response = dataConverter.convertToDto(pageElement, RDPageElementResponseDto.class);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/page-elements/{id}")
    public ResponseEntity<RDPageElementResponseDto> findById(@PathVariable Long id) {
        RDPageElement pageElement = pageElementService.findById(id);
        RDPageElementResponseDto response = dataConverter.convertToDto(pageElement, RDPageElementResponseDto.class);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/page-elements")
    public ResponseEntity<Page<RDPageElementResponseDto>> findAll(@RequestParam(defaultValue = "0") Integer pageNo, @RequestParam(defaultValue = "25") Integer size) {
        Page<RDPageElement> pageElements = pageElementService.findAll(pageNo, size);
        Page<RDPageElementResponseDto> response = dataConverter.convertToDtoPage(pageElements, RDPageElementResponseDto.class, pageNo, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/public/page-elements/filter")
    public ResponseEntity<List<RDPageElementResponseDto>> findAllByFilter(@RequestParam(defaultValue = "0") Integer pageNo, @RequestParam(defaultValue = "25") Integer size,
                                                                          @RequestParam(required = false) RDTheme theme, @RequestParam(required = false) RDPage page,
                                                                          @RequestParam(required = false) RDSection section) {
        List<RDPageElement> pageElements = pageElementService.findAllByFilter(pageNo, size, theme, page, section);
        List<RDPageElementResponseDto> response = dataConverter.convertToDtoList(pageElements, RDPageElementResponseDto.class);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/admin/page-elements/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pageElementService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin/page-elements/themes/list")
    public ResponseEntity<List<RDTheme>> themes() {
        List<RDTheme> themes = Arrays.stream(RDTheme.values()).collect(Collectors.toList());
        return ResponseEntity.ok(themes);
    }

    @GetMapping("/admin/page-elements/pages/list")
    public ResponseEntity<List<RDPage>> pages() {
        List<RDPage> pages = Arrays.stream(RDPage.values()).collect(Collectors.toList());
        return ResponseEntity.ok(pages);
    }

    @GetMapping("/admin/page-elements/sections/list")
    public ResponseEntity<List<RDSection>> sections() {
        List<RDSection> sections = Arrays.stream(RDSection.values()).collect(Collectors.toList());
        return ResponseEntity.ok(sections);
    }
}