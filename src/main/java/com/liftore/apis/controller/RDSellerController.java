package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.category.RDCategoryBasicDataDto;
import com.liftore.apis.dto.seller.RDSellerBasicDataDto;
import com.liftore.apis.dto.seller.RDSellerRequestDto;
import com.liftore.apis.dto.seller.RDSellerResponseDto;
import com.liftore.apis.service.IRDSellerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Seller")
@RestController
@RequestMapping("/api/v1/admin/sellers")
public class RDSellerController {
    private final IRDSellerService sellerService;
    private final DataConverter dataConverter;

    public RDSellerController(IRDSellerService sellerService, DataConverter dataConverter) {
        this.sellerService = sellerService;
        this.dataConverter = dataConverter;
    }

    @GetMapping
    public ResponseEntity<Page<RDSellerResponseDto>> findAll(@RequestParam(required = false) Integer pageNo, @RequestParam(required = false) Integer size,@RequestParam(required = false) String searchString) {
        return ResponseEntity.ok(dataConverter.convertToDtoPage(sellerService.findAll(pageNo,size, searchString), RDSellerResponseDto.class,pageNo,size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RDSellerResponseDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(dataConverter.convertToDto(sellerService.findById(id), RDSellerResponseDto.class));
    }

    @PostMapping
    public ResponseEntity<RDSellerResponseDto> save(@Valid @RequestBody RDSellerRequestDto sellerRequestDto) {
        return ResponseEntity.ok(dataConverter.convertToEntity(sellerService.save(sellerRequestDto), RDSellerResponseDto.class));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RDSellerResponseDto> update(@Valid @PathVariable Long id, @RequestBody RDSellerRequestDto sellerRequestDto) {
        return ResponseEntity.ok(dataConverter.convertToDto(sellerService.update(id, sellerRequestDto), RDSellerResponseDto.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        sellerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/basic-info")
    public ResponseEntity<List<RDSellerBasicDataDto>> findAllBasicInfo() {
        return ResponseEntity.ok(sellerService.findAllBasicInfo());
    }
}