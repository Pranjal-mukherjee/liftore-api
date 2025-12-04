package com.liftore.apis.authentication.controller;

import com.liftore.apis.authentication.dto.RDAuthenticationResponse;
import com.liftore.apis.authentication.service.IRDSSOAuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public/sso-authentications")
public class RDSSOAuthenticationController {
    private final IRDSSOAuthenticationService authenticationService;

    public RDSSOAuthenticationController(IRDSSOAuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @GetMapping("/validate")
    public ResponseEntity<RDAuthenticationResponse> validateAndRedirect(HttpServletRequest request) {
        return ResponseEntity.ok(authenticationService.validateAndTokenGeneration(request));
    }
}
