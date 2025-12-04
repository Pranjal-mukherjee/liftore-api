package com.liftore.apis.controller;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.user.RDUserProfileRequestDto;
import com.liftore.apis.dto.user.RDUserProfileResponseDto;
import com.liftore.apis.dto.user.RDUserResponseDto;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.service.IRDUserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "User Profile")
@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
public class RDUserController {
    private final IRDUserService userService;
    private final DataConverter dataConverter;

    public RDUserController(IRDUserService userService, DataConverter dataConverter) {
        this.userService = userService;
        this.dataConverter = dataConverter;
    }

    @GetMapping("/secure/users/profile")
    public ResponseEntity<RDUserProfileResponseDto> findUser() {
        return ResponseEntity.ok(userService.findUser());
    }

    @PatchMapping("/secure/users/profile")
    public ResponseEntity<RDUserProfileResponseDto> updateUserProfile(@Valid @RequestBody RDUserProfileRequestDto userProfileRequestDto) {
        return ResponseEntity.ok(userService.updateUser(userProfileRequestDto));
    }

    @GetMapping("/admin/users/partner")
    public ResponseEntity<Page<RDUserResponseDto>> findByAllPartner(@RequestParam(defaultValue = "1") Integer pageNo, @RequestParam(defaultValue = "25") Integer size) {
        Page<RDUser> users = userService.findByAllByPartner(pageNo, size);
        if (users == null || users.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return ResponseEntity.ok(dataConverter.convertToDtoPage(users, RDUserResponseDto.class, pageNo, size));
    }
    @GetMapping("/admin/users/autocomplete")
    public ResponseEntity<Page<RDUserResponseDto>> findAllUsers(@RequestParam(defaultValue = "1") Integer pageNo, @RequestParam(defaultValue = "25") Integer size,@RequestParam String searchString) {
        return ResponseEntity.ok(dataConverter.convertToDtoPage(userService.getUsersByPattern(searchString,pageNo,size),RDUserResponseDto.class,pageNo,size));
    }
}