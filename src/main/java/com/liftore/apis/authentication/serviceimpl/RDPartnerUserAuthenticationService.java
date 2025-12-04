package com.liftore.apis.authentication.serviceimpl;

import com.liftore.apis.authentication.dto.RDAuthenticationPartnerResponse;
import com.liftore.apis.authentication.dto.RDAuthenticationRequestDto;
import com.liftore.apis.authentication.dto.RDAuthenticationResponse;
import com.liftore.apis.authentication.service.IRDPartnerUserAuthenticationService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.jwt.RDJwtService;
import com.liftore.apis.dashboard.publisheruser.entity.RDPartnerUser;
import com.liftore.apis.dashboard.publisheruser.repository.RDPartnerUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RDPartnerUserAuthenticationService implements IRDPartnerUserAuthenticationService {
    private final RDPartnerUserRepository partnerUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final RDJwtService jwtService;

    public RDPartnerUserAuthenticationService(RDPartnerUserRepository partnerUserRepository, PasswordEncoder passwordEncoder, RDJwtService jwtService) {
        this.partnerUserRepository = partnerUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public RDAuthenticationPartnerResponse authenticate(RDAuthenticationRequestDto authRequest) {
        if (!CommonUtils.isValidString(authRequest.getEmail())) {
            throw new RDBaseException("Invalid Email.", HttpStatus.BAD_REQUEST.value());
        }
        Optional<RDPartnerUser> partnerUserEntity = partnerUserRepository.findByEmail(authRequest.getEmail());
        if (partnerUserEntity.isEmpty()) {
            throw new RDBaseException("User not found.", HttpStatus.BAD_REQUEST.value());
        }
        RDPartnerUser partnerUser = partnerUserEntity.get();

        RDAuthenticationResponse authenticationResponse =  CommonUtils.authenticateAndGenerateResponse(partnerUser, authRequest.getPassword(),
                partnerUser.getRolesString(), partnerUser.getFirstName(), partnerUser.getLastName(),
                partnerUser.getEmail(), passwordEncoder, jwtService);
        return new RDAuthenticationPartnerResponse(authenticationResponse.getFirstName(),authenticationResponse.getLastName(), authenticationResponse.getEmail(), authenticationResponse.getMobileNumber(), authenticationResponse.getToken(),partnerUser.getPartner().getName());
    }
}

