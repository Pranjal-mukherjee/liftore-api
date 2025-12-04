package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.user.cart.RDUserCartDetailResponseDto;
import com.liftore.apis.dto.user.cart.RDUserCartRequestDto;
import com.liftore.apis.dto.user.cart.RDUserCartResponseDto;
import com.liftore.apis.enums.RDPaymentMode;
import com.liftore.apis.service.IRDUserCartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
@Tag(name = "User Cart")
@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
public class RDUserCartController {

    private final IRDUserCartService userCartService;
    private final DataConverter dataConverter;

    public RDUserCartController(IRDUserCartService userCartService, DataConverter dataConverter) {
        this.userCartService = userCartService;
        this.dataConverter = dataConverter;
    }

    @PostMapping("/api/v1/secure/users/carts")
    public ResponseEntity<RDUserCartResponseDto> save(@Valid @RequestBody RDUserCartRequestDto cartRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dataConverter.convertToDto(userCartService.save(cartRequestDto), RDUserCartResponseDto.class));
    }

    @Operation(summary = "Save authorized cart data",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = RDUserCartRequestDto.class,
                                            description = "An array of cart request DTOs."
                                    )
                            )
                    )
            )
    )
    @PostMapping("/api/v1/secure/users/carts/save/all")
    public ResponseEntity<RDUserCartDetailResponseDto> saveAll(@Valid @RequestBody List<RDUserCartRequestDto> cartRequestDtos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userCartService.saveAll(cartRequestDtos));
    }

    @PutMapping("/api/v1/secure/users/carts/{id}")
    public ResponseEntity<RDUserCartResponseDto> update(@Valid @RequestBody RDUserCartRequestDto cartRequestDto, @PathVariable Long id) {
        return ResponseEntity.ok(dataConverter.convertToDto(userCartService.update(id, cartRequestDto), RDUserCartResponseDto.class));
    }

    @GetMapping("/api/v1/secure/users/carts/user")
    public ResponseEntity<RDUserCartDetailResponseDto> findByUserId(@RequestParam(required = false) Long addressId, @RequestParam(required = false) String paymentType ) {
        return ResponseEntity.ok(userCartService.findByUser(addressId,paymentType));
    }
    @GetMapping("/api/v1/secure/users/carts/total-count")
    public ResponseEntity<Long> findTotalCountOfCart(){
        return ResponseEntity.ok(userCartService.findByTotalCount());
    }

    @DeleteMapping("/api/v1/secure/users/carts/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userCartService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Fetch unauthorized cart data",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = RDUserCartRequestDto.class,
                                            description = "An array of cart request DTOs."
                                    )
                            )
                    )
            )
    )
    @PostMapping("/api/v1/public/carts/fetch/all")
    public ResponseEntity<RDUserCartDetailResponseDto> fetchAll(@Valid @RequestBody List<RDUserCartRequestDto> cartRequestDtos) {
        return ResponseEntity.ok(userCartService.findAllProductVariantsDetailByCartItems(cartRequestDtos));
    }
}