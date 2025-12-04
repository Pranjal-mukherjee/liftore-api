package com.liftore.apis.authentication.serviceimpl;

import com.liftore.apis.authentication.dto.RDAuthenticationRequestDto;
import com.liftore.apis.authentication.dto.RDAdminRegistrationRequestDto;
import com.liftore.apis.authentication.dto.RDAuthenticationResponse;
import com.liftore.apis.authentication.service.IRDAdminAuthenticationService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDAdmin;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.jwt.RDJwtService;
import com.liftore.apis.repository.RDAdminRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Optional;

@Service
public class RDAdminAuthenticationService implements IRDAdminAuthenticationService {
    private final RDAdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final RDJwtService jwtService;

    public RDAdminAuthenticationService(RDAdminRepository adminRepository, PasswordEncoder passwordEncoder, RDJwtService jwtService) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public RDAuthenticationResponse authenticate(RDAuthenticationRequestDto authRequest) {
        if (!CommonUtils.isValidString(authRequest.getEmail())) {
            throw new RDBaseException("Invalid Email.", HttpStatus.BAD_REQUEST.value());
        }
        Optional<RDAdmin> admin = adminRepository.findByEmail(authRequest.getEmail());
        if (admin.isEmpty()) {
            throw new RDBaseException("User not found.", HttpStatus.BAD_REQUEST.value());
        }
        RDAdmin adminObj = admin.get();
        return CommonUtils.authenticateAndGenerateResponse(adminObj, authRequest.getPassword(),
                adminObj.getRolesString(), adminObj.getFirstName(), adminObj.getLastName(),
                adminObj.getEmail(), passwordEncoder, jwtService);
    }

    @Override
    public RDAuthenticationResponse register(RDAdminRegistrationRequestDto authRequest) {
        if (!CommonUtils.isValidString(authRequest.getEmail())) {
            throw new RDBaseException("Invalid Email.", HttpStatus.BAD_REQUEST.value());
        }
        Optional<RDAdmin> admin = adminRepository.findByEmail(authRequest.getEmail());

        if (admin.isPresent()) {
            throw new RDBaseException("User with given email already exist.", HttpStatus.CONFLICT.value());
        }

        RDAdmin adminObj = new RDAdmin();
        adminObj.setFirstName(authRequest.getFirstName());
        adminObj.setLastName(authRequest.getLastName());
        adminObj.setMobileNumber(authRequest.getMobileNumber());
        adminObj.setEmail(authRequest.getEmail());
        adminObj.setPassword(passwordEncoder.encode(authRequest.getPassword()));
        adminRepository.save(adminObj);
        HashMap<String, Object> claims = new HashMap<>();
        claims.put("role", adminObj.getRolesString());
        String token = jwtService.generateToken(adminObj, claims);
        return new RDAuthenticationResponse(adminObj.getFirstName(), adminObj.getLastName(), adminObj.getEmail(), null, token);
    }
}
