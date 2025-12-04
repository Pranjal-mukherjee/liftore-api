package com.liftore.apis.authentication.serviceimpl;

import com.liftore.apis.authentication.dto.RDAuthenticationRequestDto;
import com.liftore.apis.authentication.dto.RDAuthenticationResponse;
import com.liftore.apis.authentication.dto.RDAuthenticationSellerResponse;
import com.liftore.apis.authentication.service.IRDSellerUserAuthenticationService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.jwt.RDJwtService;
import com.liftore.apis.dashboard.sellerUser.entity.RDSellerUser;
import com.liftore.apis.dashboard.sellerUser.repository.RDSellerUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RDSellerUserAuthenticationService implements IRDSellerUserAuthenticationService {

    private final RDSellerUserRepository sellerUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final RDJwtService jwtService;

    public RDSellerUserAuthenticationService(RDSellerUserRepository sellerUserRepository, PasswordEncoder passwordEncoder, RDJwtService jwtService) {
        this.sellerUserRepository = sellerUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public RDAuthenticationSellerResponse authenticate(RDAuthenticationRequestDto authRequest) {
        if (!CommonUtils.isValidString(authRequest.getEmail())) {
            throw new RDBaseException("Invalid Email.", HttpStatus.BAD_REQUEST.value());
        }
        Optional<RDSellerUser> sellerEntity = sellerUserRepository.findByEmail(authRequest.getEmail());
        if (sellerEntity.isEmpty()) {
            throw new RDBaseException("User not found.", HttpStatus.BAD_REQUEST.value());
        }
        RDSellerUser sellerUser = sellerEntity.get();
        RDAuthenticationResponse authenticationResponse = CommonUtils.authenticateAndGenerateResponse(sellerUser, authRequest.getPassword(),
                sellerUser.getRolesString(), sellerUser.getFirstName(), sellerUser.getLastName(),
                sellerUser.getEmail(), passwordEncoder, jwtService);
        return new RDAuthenticationSellerResponse(authenticationResponse.getFirstName(), authenticationResponse.getLastName(), authenticationResponse.getEmail(), authenticationResponse.getMobileNumber(), authenticationResponse.getToken(), sellerUser.getSeller().getFullName());
    }
}
