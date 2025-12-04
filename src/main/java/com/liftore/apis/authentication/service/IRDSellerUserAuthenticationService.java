package com.liftore.apis.authentication.service;

import com.liftore.apis.authentication.dto.RDAuthenticationRequestDto;
import com.liftore.apis.authentication.dto.RDAuthenticationResponse;
import com.liftore.apis.authentication.dto.RDAuthenticationSellerResponse;

public interface IRDSellerUserAuthenticationService {
    RDAuthenticationSellerResponse authenticate(RDAuthenticationRequestDto authRequest);
}
