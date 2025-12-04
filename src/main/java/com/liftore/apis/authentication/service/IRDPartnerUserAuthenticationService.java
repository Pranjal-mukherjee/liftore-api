package com.liftore.apis.authentication.service;

import com.liftore.apis.authentication.dto.RDAuthenticationPartnerResponse;
import com.liftore.apis.authentication.dto.RDAuthenticationRequestDto;
import com.liftore.apis.authentication.dto.RDAuthenticationResponse;

public interface IRDPartnerUserAuthenticationService {
    RDAuthenticationPartnerResponse authenticate(RDAuthenticationRequestDto authRequest);
}
