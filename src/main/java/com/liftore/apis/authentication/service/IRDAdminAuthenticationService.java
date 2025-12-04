package com.liftore.apis.authentication.service;

import com.liftore.apis.authentication.dto.RDAuthenticationRequestDto;
import com.liftore.apis.authentication.dto.RDAdminRegistrationRequestDto;
import com.liftore.apis.authentication.dto.RDAuthenticationResponse;

public interface IRDAdminAuthenticationService {

    RDAuthenticationResponse authenticate(RDAuthenticationRequestDto authRequest);
    RDAuthenticationResponse register(RDAdminRegistrationRequestDto authRequest);
}