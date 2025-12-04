package com.liftore.apis.authentication.service;

import com.liftore.apis.authentication.dto.*;
import org.springframework.http.ResponseEntity;

public interface IRDAuthenticationService {

    ResponseEntity<RDAuthenticationResponse> authenticate(RDAuthenticationRequest authRequest);

    ResponseEntity<String> register(RDRegistrationRequest authRequest);

    RDAuthenticationResponse verifyOTP(RDOTPVerificationRequest otpRequest);

    ResponseEntity<String> resendOTP(RDResendOTPRequest request);

    ResponseEntity<String> sendChangeNumberOTP(RDUserVerificationNumberRequestDto authRequest);


    ResponseEntity<String> sendForgetPasswordOTP(RDUserVerificationNumberRequestDto userVerificationNumberDto);

    ResponseEntity<String> updatePassword(RDAuthenticationRequest authRequest);

    ResponseEntity<String> changeNumber(RDUserVerificationNumberRequestDto authRequest);

    ResponseEntity<String> registerGuest(RDGuestRegistrationRequestDto regRequest);

    ResponseEntity<String> userMobileNumberVerification(RDUserVerificationNumberRequestDto userVerificationNumberDto);

    RDUserVerificationNumberResponseDto isUserNumberVerified();
}
