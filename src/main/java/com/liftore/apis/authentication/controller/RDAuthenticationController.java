package com.liftore.apis.authentication.controller;

import com.liftore.apis.authentication.dto.*;
import com.liftore.apis.authentication.service.IRDAdminAuthenticationService;
import com.liftore.apis.authentication.service.IRDAuthenticationService;
import com.liftore.apis.authentication.service.IRDPartnerUserAuthenticationService;
import com.liftore.apis.authentication.service.IRDSellerUserAuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Authentication & Authorization")
@SecurityRequirement(name = "APIKey")
@SecurityRequirement(name = "Token")
@SecurityRequirement(name = "Partner")
@RestController
@RequestMapping("/api/v1/auth")
public class RDAuthenticationController {

    private final IRDAuthenticationService authenticationService;
    private final IRDAdminAuthenticationService adminAuthenticationService;
    private final IRDSellerUserAuthenticationService sellerAuthenticationService;
    private final IRDPartnerUserAuthenticationService partnerUserAuthenticationService;

    public RDAuthenticationController(IRDAuthenticationService authenticationService, IRDAdminAuthenticationService adminAuthenticationService, IRDSellerUserAuthenticationService sellerAuthenticationService, IRDPartnerUserAuthenticationService partnerUserAuthenticationService) {
        this.authenticationService = authenticationService;
        this.adminAuthenticationService = adminAuthenticationService;
        this.sellerAuthenticationService = sellerAuthenticationService;
        this.partnerUserAuthenticationService = partnerUserAuthenticationService;
    }

    @PostMapping("/public/users/authenticate")
    public ResponseEntity<RDAuthenticationResponse> authentication(@Valid @RequestBody RDAuthenticationRequest authRequest) {
        return authenticationService.authenticate(authRequest);
    }

    @PostMapping("/public/users/register")
    public ResponseEntity<String> register(@Valid @RequestBody RDRegistrationRequest regRequest) {
        return authenticationService.register(regRequest);
    }

    @PostMapping("/public/users/register/guest")
    public ResponseEntity<String> registerGuest(@Valid @RequestBody RDGuestRegistrationRequestDto regRequest) {
        return authenticationService.registerGuest(regRequest);
    }

    @Operation(summary = "JWT token is required")
    @PatchMapping("/secure/users/password/update-password")
    public ResponseEntity<String> updatePassword(@Valid @RequestBody RDAuthenticationRequest authRequest) {
        return authenticationService.updatePassword(authRequest);
    }

    @Operation(summary = "JWT token is required")
    @PatchMapping("/secure/users/number/change-number")
    public ResponseEntity<String> updatedNumber(@Valid @RequestBody RDUserVerificationNumberRequestDto userVerificationNumberDto) {
        return authenticationService.changeNumber(userVerificationNumberDto);
    }

    @GetMapping("/secure/users/check-number-verification")
    public ResponseEntity<RDUserVerificationNumberResponseDto> isUserNumberVerified() {
        return ResponseEntity.ok(authenticationService.isUserNumberVerified());
    }

    @PostMapping("/public/users/otp/verify")
    public ResponseEntity<RDAuthenticationResponse> verifyOTP(@Valid @RequestBody RDOTPVerificationRequest otpRequest) {
        return ResponseEntity.ok(authenticationService.verifyOTP(otpRequest));
    }

    @PostMapping("/public/users/otp/resend")
    public ResponseEntity<String> resendOTP(@Valid @RequestBody RDResendOTPRequest request) {
        return authenticationService.resendOTP(request);
    }


    @PostMapping("/public/users/number/otp-request")
    public ResponseEntity<String> changeNumberOTP(@Valid @RequestBody RDUserVerificationNumberRequestDto authRequest) {
        return authenticationService.sendChangeNumberOTP(authRequest);
    }

    @PostMapping("/public/users/password/otp-request")
    public ResponseEntity<String> changePasswordOTP(@Valid @RequestBody RDUserVerificationNumberRequestDto userVerificationNumberDto) {
        return authenticationService.sendForgetPasswordOTP(userVerificationNumberDto);
    }

    @PostMapping("/public/users/number/verify")
    public ResponseEntity<String> userMobileNumberVerification(@Valid @RequestBody RDUserVerificationNumberRequestDto userVerificationNumberDto) {
        return authenticationService.userMobileNumberVerification(userVerificationNumberDto);
    }

    //admin authentication and registration

    @PostMapping("/public/authenticate")
    public ResponseEntity<RDAuthenticationResponse> authenticationAdmin(@Valid @RequestBody RDAuthenticationRequestDto authRequest) {
        return ResponseEntity.ok(adminAuthenticationService.authenticate(authRequest));
    }

    @PostMapping("/admin/register")
    public ResponseEntity<RDAuthenticationResponse> registerAdmin(@Valid @RequestBody RDAdminRegistrationRequestDto regRequest) {
        return ResponseEntity.ok(adminAuthenticationService.register(regRequest));
    }

    @PostMapping("/public/authenticate/sellers")
    public ResponseEntity<RDAuthenticationSellerResponse> authenticationSellers(@Valid @RequestBody RDAuthenticationRequestDto authRequest) {
        return ResponseEntity.ok(sellerAuthenticationService.authenticate(authRequest));
    }

    @PostMapping("/public/authenticate/partners")
    public ResponseEntity<RDAuthenticationPartnerResponse> authenticationPartners(@Valid @RequestBody RDAuthenticationRequestDto authRequest) {
        return ResponseEntity.ok(partnerUserAuthenticationService.authenticate(authRequest));
    }
}