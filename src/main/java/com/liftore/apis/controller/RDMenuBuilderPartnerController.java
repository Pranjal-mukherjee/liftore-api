package com.liftore.apis.controller;

import com.liftore.apis.base.RDBasePartnerController;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.category.RDCategoryBasicDataDto;
import com.liftore.apis.dto.menubilder.RDMenuBuilderRequestDto;
import com.liftore.apis.dto.menubilder.RDMenuBuilderResponseDto;
import com.liftore.apis.entity.RDCategory;
import com.liftore.apis.entity.RDMenuBuilder;
import com.liftore.apis.enums.RDMenuType;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.service.IRDCategoryService;
import com.liftore.apis.service.IRDMenuBuilderService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.json.JSONArray;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Tag(name = "Menu Builder")
@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
@RestController
@RequestMapping("/api/v1")
public class RDMenuBuilderPartnerController extends RDBasePartnerController {

    private final IRDMenuBuilderService menuBuilderService;
    private final DataConverter dataConverter;
    private final IRDCategoryService categoryService;
    public RDMenuBuilderPartnerController(IRDMenuBuilderService menuBuilderService, DataConverter dataConverter, IRDCategoryService categoryService) {
        this.menuBuilderService = menuBuilderService;
        this.dataConverter = dataConverter;
        this.categoryService = categoryService;
    }

    // Fetch all menu builders with visibility check and conversion to DTO
    @GetMapping("/admin/menu-builders")
    public ResponseEntity<List<RDMenuBuilderResponseDto>> findAll() {
        List<RDMenuBuilder> menuBuilders = menuBuilderService.findAll();
        List<RDMenuBuilderResponseDto> menuBuilderResponse = new ArrayList<>();
        if (menuBuilders != null) {
            menuBuilders.forEach(menuBuilder -> {
                RDMenuBuilderResponseDto menuBuilderResponseDto = dataConverter.convertToDto(menuBuilder, RDMenuBuilderResponseDto.class);
                if (menuBuilder.getCategoryId() != null) {
                    Optional<RDCategory> category = categoryService.findById(menuBuilder.getCategoryId());
                    if (category.isPresent()) {
                        RDCategoryBasicDataDto basicDataDto = dataConverter.convertToDto(category, RDCategoryBasicDataDto.class);
                        menuBuilderResponseDto.setCategory(basicDataDto);
                    }
                }
                if (menuBuilder.getParentId() != null) {
                    Optional<RDMenuBuilder> parentMenuBuilder = menuBuilderService.findById(menuBuilder.getParentId());
                    if (parentMenuBuilder.isPresent()) {
                        RDMenuBuilderResponseDto parentMenuBuilderResponse = dataConverter.convertToDto(parentMenuBuilder, RDMenuBuilderResponseDto.class);
                        menuBuilderResponseDto.setParentMenuBuilder(parentMenuBuilderResponse);
                    }
                }

                menuBuilderResponse.add(menuBuilderResponseDto);
            });
        }
        return ResponseEntity.ok(menuBuilderResponse);
    }

    // Fetch by id
    @GetMapping("/admin/menu-builders/{id}")
    public ResponseEntity<RDMenuBuilderResponseDto> save(@PathVariable Long id) {
        Optional<RDMenuBuilder> menuBuilderEntity = menuBuilderService.findById(id);
        if (menuBuilderEntity.isEmpty()) {
            throw new RDBaseException("Menu builder not found", HttpStatus.NOT_FOUND.value());
        }
        RDMenuBuilder menuBuilder = menuBuilderEntity.get();
        RDMenuBuilderResponseDto menuBuilderResponseDto = dataConverter.convertToDto(menuBuilder, RDMenuBuilderResponseDto.class);
        if (menuBuilder.getCategoryId() != null) {
            Optional<RDCategory> category = categoryService.findById(menuBuilder.getCategoryId());
            if (category.isPresent()) {
                RDCategoryBasicDataDto basicDataDto = dataConverter.convertToDto(category, RDCategoryBasicDataDto.class);
                menuBuilderResponseDto.setCategory(basicDataDto);
            }
        }
        if (menuBuilder.getParentId() != null) {
            Optional<RDMenuBuilder> parentMenuBuilder = menuBuilderService.findById(menuBuilder.getParentId());
            if (parentMenuBuilder.isPresent()) {
                RDMenuBuilderResponseDto parentMenuBuilderResponse = dataConverter.convertToDto(parentMenuBuilder, RDMenuBuilderResponseDto.class);
                menuBuilderResponseDto.setParentMenuBuilder(parentMenuBuilderResponse);
            }
        }
        return ResponseEntity.ok(menuBuilderResponseDto);
    }

    // Save a new menu builder and return the saved entity as a response DTO
    @PostMapping("/admin/menu-builders")
    public ResponseEntity<RDMenuBuilderResponseDto> save(@RequestBody RDMenuBuilderRequestDto menu) {
        RDMenuBuilder menuBuilder = menuBuilderService.save(menu);
        return ResponseEntity.ok(dataConverter.convertToDto(menuBuilder, RDMenuBuilderResponseDto.class));
    }

    // Fetch all menu builders by menu type, return response as DTOs
    @GetMapping("/public/menu-builders/type/{menuType}")
    public ResponseEntity<List<RDMenuBuilderResponseDto>> findAllByMenuType(@PathVariable RDMenuType menuType) {
        return ResponseEntity.ok(menuBuilderService.findAllByMenuType(menuType));
    }

    @GetMapping("/public/menu-builders/type/hierarchy/{menuType}")
    public ResponseEntity<List<RDMenuBuilderResponseDto>> findAllMenuTypeByHierarchy(@PathVariable RDMenuType menuType) {
        List<RDMenuBuilder> menuBuilders = menuBuilderService.findAllMenuTypeByHierarchy(menuType);
        return ResponseEntity.ok(dataConverter.convertToDtoList(menuBuilders, RDMenuBuilderResponseDto.class));
    }

    // Fetch all menu builders by category ID, return response as DTOs
    @GetMapping("/admin/menu-builders/category/{categoryId}")
    public ResponseEntity<List<RDMenuBuilderResponseDto>> findAllByCategoryId(@PathVariable long categoryId) {
        List<RDMenuBuilder> menuBuilders = menuBuilderService.findAllByCategoryId(categoryId);
        return ResponseEntity.ok(dataConverter.convertToDtoList(menuBuilders, RDMenuBuilderResponseDto.class));
    }

    // Update an existing menu builder and return the updated entity as a DTO
    @PutMapping("/admin/menu-builders/{id}")
    public ResponseEntity<RDMenuBuilderResponseDto> update(@PathVariable long id, @RequestBody RDMenuBuilderRequestDto menuDetails) {
        RDMenuBuilder updatedMenu = menuBuilderService.update(id, menuDetails);
        return ResponseEntity.ok(dataConverter.convertToDto(updatedMenu, RDMenuBuilderResponseDto.class));
    }

    // Delete a menu builder by ID
    @DeleteMapping("/admin/menu-builders/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        menuBuilderService.delete(id);
        return ResponseEntity.noContent().build();
    }

    //Fetch all Menu Types
    @GetMapping("/public/menu-builders/menu-types")
    public ResponseEntity<List<RDMenuType>> getMenuTypes() {
        return ResponseEntity.ok(Arrays.asList(RDMenuType.values()));
    }

    //bulk save
    @PostMapping("/admin/menu-builders/save/bulk")
    public ResponseEntity<Void> createBulkMenuBuilder(@RequestBody String menuBuilderRequestString) {
        JSONArray menuBuilderRequest = new JSONArray(menuBuilderRequestString);
        menuBuilderService.createBulkMenuBuilder(menuBuilderRequest);
        return ResponseEntity.noContent().build();
    }
}