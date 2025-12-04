package com.liftore.apis.authentication.service;

import com.liftore.apis.authentication.dto.RDAuthenticationResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;

public interface IRDSSOAuthenticationService {
    RDAuthenticationResponse validateAndTokenGeneration(HttpServletRequest request);

    JSONObject getUserDataObjectFromAPI(String code, String partnerName);
}
