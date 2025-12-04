package com.liftore.apis.authentication.serviceimpl;

import com.liftore.apis.authentication.dto.*;
import com.liftore.apis.authentication.service.IRDAuthenticationService;
import com.liftore.apis.authentication.service.IRDSSOAuthenticationService;
import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonAPIs;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDOTP;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.entity.RDUserAddress;
import com.liftore.apis.enums.RDMessageTemplateType;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.jwt.RDJwtService;
import com.liftore.apis.repository.RDUserAddressRepository;
import com.liftore.apis.service.IRDEmailSendingService;
import com.liftore.apis.service.IRDOTPService;
import com.liftore.apis.service.IRDUserService;
import jakarta.mail.MessagingException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
public class RDAuthenticationService implements IRDAuthenticationService {
    private Logger logger = LoggerFactory.getLogger(RDAuthenticationService.class);

    private final IRDUserService userService;
    private final IRDOTPService otpService;
    private final RDJwtService jwtService;
    private final RDHeaderService headerService;
    private final RDRateLimiter RDRateLimiter = new RDRateLimiter(1, 60);
    private final PasswordEncoder passwordEncoder;
    private final RDUserAddressRepository userAddressRepository;
    private final IRDSSOAuthenticationService authenticationService;
    private final IRDEmailSendingService emailSendingService;

    RDAuthenticationService(IRDUserService userService, IRDOTPService otpService, RDJwtService jwtService, RDHeaderService headerService, PasswordEncoder passwordEncoder, RDUserAddressRepository userAddressRepository, IRDSSOAuthenticationService authenticationService, IRDEmailSendingService emailSendingService) {
        this.userService = userService;
        this.otpService = otpService;
        this.jwtService = jwtService;
        this.headerService = headerService;
        this.passwordEncoder = passwordEncoder;
        this.userAddressRepository = userAddressRepository;
        this.authenticationService = authenticationService;
        this.emailSendingService = emailSendingService;
    }

    @Override
    public ResponseEntity<RDAuthenticationResponse> authenticate(RDAuthenticationRequest authRequest) {
        if (!CommonUtils.isValidPhoneNumber(authRequest.getMobileNumber())) {
            throw new RDBaseException("Invalid mobile number.", HttpStatus.BAD_REQUEST.value());
        }
        RDUser user = userService.findByMobileNumber(authRequest.getMobileNumber());
        if (user == null) {
            throw new RDBaseException("User not found", HttpStatus.NOT_FOUND.value());
        }

        if (!passwordEncoder.matches(authRequest.getPassword(), user.getPassword())) {
            throw new RDBaseException("Incorrect mobile number or password!", HttpStatus.BAD_REQUEST.value());
        }

        if (!user.isNumberVerified()) {
            otpService.deleteUserAllOTP(user, authRequest.getMobileNumber());
            user = otpService.createUserOtpByMobile(user, authRequest.getMobileNumber(), RDMessageTemplateType.REGISTER);
            throw new RDBaseException("User is not verified", HttpStatus.FORBIDDEN.value());
        }

        HashMap<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRolesString());
        claims.put("partner", headerService.getPartner());
        String jwtToken = jwtService.generateToken(user, claims);
        if (jwtToken != null) {
            RDAuthenticationResponse authenticationResponse = new RDAuthenticationResponse();
            authenticationResponse.setFirstName(user.getFirstName());
            authenticationResponse.setEmail(user.getEmail());
            authenticationResponse.setToken(jwtToken);
            authenticationResponse.setMobileNumber(user.getMobileNumber());
            authenticationResponse.setLastName(user.getLastName());
            return ResponseEntity.ok(authenticationResponse);
        }
        throw new RDBaseException("Something Went Wrong", HttpStatus.BAD_REQUEST.value());
    }

    @Override
    public ResponseEntity<String> register(RDRegistrationRequest authRequest) {
        if (!CommonUtils.isValidPhoneNumber(authRequest.getMobileNumber())) {
            throw new RDBaseException("Invalid mobile number.", HttpStatus.BAD_REQUEST.value());
        }
        RDUser user = userService.findByMobileNumber(authRequest.getMobileNumber());
        if (user != null && user.isNumberVerified()) {
            throw new RDBaseException("User with given number already exist.", HttpStatus.CONFLICT.value());
        }
        if (user == null) {
            user = new RDUser();
            user.setFirstName(authRequest.getFirstName());
            user.setLastName(authRequest.getLastName());
            user.setMobileNumber(authRequest.getMobileNumber());
            user.setEmail(authRequest.getEmail());
            user.setPartner(headerService.getPartner());
            String encodedPassword = passwordEncoder.encode(authRequest.getPassword());
            user.setPassword(encodedPassword);
            userService.save(user);
            //set a limit for the user to create otp
        }
        otpService.deleteUserAllOTP(user, authRequest.getMobileNumber());
        user = otpService.createUserOtpByMobile(user, authRequest.getMobileNumber(), RDMessageTemplateType.REGISTER);
        if (user.getOtps() != null && !user.getOtps().isEmpty()) {
            return ResponseEntity.ok("An OTP has been sent to your mobile number. Please enter the 6-digit number to proceed. The OTP will expire in 10 minutes.");
        }
        return null;
    }

    @Override
    public ResponseEntity<String> registerGuest(RDGuestRegistrationRequestDto regRequest) {
        if (!CommonUtils.isValidPhoneNumber(regRequest.getMobileNumber())) {
            throw new RDBaseException("Invalid mobile number.", HttpStatus.BAD_REQUEST.value());
        }
        RDUser user = userService.findByMobileNumber(regRequest.getMobileNumber());
        if (user != null && user.isNumberVerified()) {
            throw new RDBaseException("User with given number already exist.", HttpStatus.CONFLICT.value());
        }
        if (user == null) {
            user = new RDUser();
            user.setFirstName(regRequest.getFirstName());
            user.setLastName(regRequest.getLastName());
            user.setMobileNumber(regRequest.getMobileNumber());
            user.setEmail(regRequest.getEmail());
            user.setPartner(headerService.getPartner());
            String encodedPassword = passwordEncoder.encode(CommonUtils.getUniqueId());
            user.setPassword(encodedPassword);

            RDUserAddress address = new RDUserAddress();
            address.setUser(user);
            address.setDefault(true);
            address.setFullName(regRequest.getAddressFullName());
            address.setMobileNumber(regRequest.getAddressMobileNumber());
            address.setEmail(regRequest.getAddressEmail());
            address.setPinCode(regRequest.getAddressPinCode());
            address.setAddress(regRequest.getAddressDetail());
            address.setDistrict(regRequest.getAddressDistrict());
            String state = CommonAPIs.getValidStateFromPincode(regRequest.getAddressPinCode());
            if (state != null) {
                address.setState(state);
            }
            address.setAddressType(RDUserAddress.ADDRESS_TYPE.HOME);
            address.setLandmark(regRequest.getAddressLandmark());
            address.setShippingIsBilling(true);

            List<RDUserAddress> addresses = new ArrayList<>();
            addresses.add(address);

            user.setAddresses(addresses);
            userAddressRepository.save(address);

            //send otp
            otpService.deleteUserAllOTP(user, regRequest.getMobileNumber());
            user = otpService.createUserOtpByMobile(user, regRequest.getMobileNumber(), RDMessageTemplateType.REGISTER);
            if (user.getOtps() != null && !user.getOtps().isEmpty()) {
                return ResponseEntity.ok("An OTP has been sent to your mobile number. Please enter the 6-digit number to proceed. The OTP will expire in 10 minutes.");
            }
        }
        throw new RDBaseException("User with given number already exist.", HttpStatus.CONFLICT.value());
    }

    @Override
    public RDAuthenticationResponse verifyOTP(RDOTPVerificationRequest otpRequest) {
        if (!CommonUtils.isValidPhoneNumber(otpRequest.getMobileNumber())) {
            throw new RDBaseException("Invalid mobile number.", HttpStatus.BAD_REQUEST.value());
        }
        RDUser user = userService.findByMobileNumber(otpRequest.getMobileNumber());
        if (user == null) {
            throw new RDBaseException("User not found.", HttpStatus.NOT_FOUND.value());
        }
        RDOTP rdotp = otpService.findByOtpAndUserAndType(otpRequest.getOtp(), user, otpRequest.getMobileNumber(), otpRequest.getType());
        if (rdotp != null) {
            Instant currentTime = Instant.now();
            if (currentTime.isAfter(rdotp.getExpiry())) {
                otpService.delete(rdotp);
                throw new RDBaseException("Your OTP Is Expired", HttpStatus.GONE.value());
            }
            HashMap<String, Object> claims = new HashMap<>();
            claims.put("role", user.getRolesString());
            claims.put("partner", headerService.getPartner());
            String jwtToken = jwtService.generateToken(user, claims);
            otpService.delete(rdotp);
            if (!user.isNumberVerified()) {
                user.setNumberVerified(true);
                userService.save(user);
                try {
                    if (RDMessageTemplateType.REGISTER.equals(otpRequest.getType())) {
                        sendWelcomeEmailAsync(user.getEmail(), headerService.getPartner());
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
            RDAuthenticationResponse response = new RDAuthenticationResponse(user.getFirstName(), user.getLastName(), user.getMobileNumber(), jwtToken);
            if (user.getAddresses() != null && !user.getAddresses().isEmpty()) {
                response.setAddressId(user.getAddresses().getFirst().getId());
            }
            return response;
        }
        throw new RDBaseException("Wrong OTP entered.", HttpStatus.BAD_REQUEST.value());
    }

    @Override
    public ResponseEntity<String> resendOTP(RDResendOTPRequest resendOTPRequest) {
        if (!otpService.isResendOtpAllowed(resendOTPRequest.getMobileNumber())) {
            throw new RDBaseException("Maximum Limit Reached For OTP", HttpStatus.BANDWIDTH_LIMIT_EXCEEDED.value());
        }
        RDUser user = userService.findByMobileNumber(resendOTPRequest.getMobileNumber());
        otpService.deleteUserAllOTP(user, resendOTPRequest.getMobileNumber());
        if (user == null) {
            throw new RDBaseException("User Not Found", HttpStatus.NOT_FOUND.value());
        }
        userService.save(user);
        if (resendOTPRequest.getType().equals(RDMessageTemplateType.CHANGE_NUMBER)) {
            user = otpService.createUserOtpByMobile(user, resendOTPRequest.getMobileNumber(), RDMessageTemplateType.CHANGE_NUMBER);
        } else if (resendOTPRequest.getType().equals(RDMessageTemplateType.FORGET_PASSWORD)) {
            user = otpService.createUserOtpByMobile(user, resendOTPRequest.getMobileNumber(), RDMessageTemplateType.FORGET_PASSWORD);
        } else {
            user = otpService.createUserOtpByMobile(user, resendOTPRequest.getMobileNumber(), RDMessageTemplateType.REGISTER);
        }


        if (user.getOtps() != null && !user.getOtps().isEmpty()) {
            return ResponseEntity.ok("An OTP has been sent to your mobile number. Please enter the 6-digit number to proceed. The OTP will expire in 10 minutes.");
        }
        return ResponseEntity.internalServerError().body("Something went wrong.");
    }

    @Override
    public ResponseEntity<String> sendChangeNumberOTP(RDUserVerificationNumberRequestDto userVerificationNumberDto) {
        return sendOTP(userVerificationNumberDto, RDMessageTemplateType.CHANGE_NUMBER);
    }

    @Override
    public ResponseEntity<String> sendForgetPasswordOTP(RDUserVerificationNumberRequestDto userVerificationNumberDto) {
        return sendOTP(userVerificationNumberDto, RDMessageTemplateType.FORGET_PASSWORD);
    }

    @Override
    public ResponseEntity<String> updatePassword(RDAuthenticationRequest authRequest) {
        String userName = CommonUtils.getUserName();

        RDUser loggedInUser = userService.findByMobileNumber(userName);
        RDUser existingUser = userService.findByMobileNumber(authRequest.getMobileNumber());
        if (existingUser == null || loggedInUser == null) {
            throw new RDBaseException("User Not Found", HttpStatus.NOT_FOUND.value());
        }
        if (!loggedInUser.isNumberVerified()) {
            throw new RDBaseException("User is not verified", HttpStatus.FORBIDDEN.value());
        }
        String encodedPassword = passwordEncoder.encode(authRequest.getPassword());
        if (passwordEncoder.matches(authRequest.getPassword(), loggedInUser.getPassword())) {
            throw new RDBaseException("Password Already In Use", HttpStatus.CONFLICT.value());
        }
        loggedInUser.setMobileNumber(authRequest.getMobileNumber());
        loggedInUser.setPassword(encodedPassword);
        userService.save(loggedInUser);
        return ResponseEntity.ok("Password Updated");
    }

    private ResponseEntity<String> sendOTP(RDUserVerificationNumberRequestDto userVerificationNumberDto, RDMessageTemplateType type) {
        String mobileNumber = userVerificationNumberDto.getMobileNumber();
        RDUser loggedInUser = userService.findByMobileNumber(mobileNumber);
        if (loggedInUser == null) {
            throw new RDBaseException("User not Found", HttpStatus.NOT_FOUND.value());
        }
        if (!CommonUtils.isValidPhoneNumber(mobileNumber)) {
            throw new RDBaseException("Invalid mobile number.", HttpStatus.BAD_REQUEST.value());
        }
        if (loggedInUser == null || !loggedInUser.getMobileNumber().equals(mobileNumber)) {
            throw new RDBaseException("User not found", HttpStatus.NOT_FOUND.value());
        }
        if (!loggedInUser.isNumberVerified()) {
            throw new RDBaseException("User is not Verified", HttpStatus.FORBIDDEN.value());
        }
        // Check if the request is allowed
        if (!RDRateLimiter.isAllowed(mobileNumber)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("Too many requests. Please try again later.");
        }

        otpService.deleteUserAllOTP(loggedInUser, mobileNumber);
        loggedInUser = otpService.createUserOtpByMobile(loggedInUser, mobileNumber, type);
        if (loggedInUser.getOtps() != null && !loggedInUser.getOtps().isEmpty()) {
            return ResponseEntity.ok("An OTP has been sent to your mobile number. Please enter the 6-digit number to proceed. The OTP will expire in 10 minutes.");
        }
        return ResponseEntity.internalServerError().body("Something went wrong.");

    }

    @Override
    public ResponseEntity<String> changeNumber(RDUserVerificationNumberRequestDto authRequest) {
        String userName = CommonUtils.getUserName();

        RDUser loggedInUser = userService.findByMobileNumber(userName);
        if (loggedInUser == null) {
            throw new RDBaseException("User not found", HttpStatus.NOT_FOUND.value());
        }
        if (!loggedInUser.isNumberVerified()) {
            throw new RDBaseException("User is not verified", HttpStatus.FORBIDDEN.value());
        }
        if (loggedInUser.getMobileNumber().equals(authRequest.getMobileNumber())) {
            throw new RDBaseException("Mobile Number Already Exists", HttpStatus.CONFLICT.value());
        }
        loggedInUser.setMobileNumber(authRequest.getMobileNumber());
        userService.save(loggedInUser);
        return ResponseEntity.ok("Mobile Number Updated");
    }

    @Override
    public ResponseEntity<String> userMobileNumberVerification(RDUserVerificationNumberRequestDto userVerificationNumberDto) {
        String mobileNumber = userVerificationNumberDto.getMobileNumber();
        String token = userVerificationNumberDto.getToken();
        String partnerName = headerService.getPartner();

        JSONObject userData = authenticationService.getUserDataObjectFromAPI(token, partnerName);
        Integer userId = userData.optInt("userId", 0);
        if (userId.equals(0)) {
            throw new RDBaseException("User not Found", HttpStatus.NOT_FOUND.value());
        }
        RDUser loggedInUser = userService.findByMobileNumber(mobileNumber);
        if (loggedInUser != null && !userId.equals(loggedInUser.getSsoUserId())) {
            throw new RDBaseException("User already exist with given number", HttpStatus.CONFLICT.value());
        }
        if (loggedInUser == null) {
            loggedInUser = userService.findBySsoUserIdAndPartner(userId, partnerName);

            if (loggedInUser == null) {
                throw new RDBaseException("User not Found", HttpStatus.NOT_FOUND.value());
            }
        }

        loggedInUser.setMobileNumber(mobileNumber);
        userService.save(loggedInUser);

        otpService.deleteUserAllOTP(loggedInUser, mobileNumber);
        otpService.createUserOtpByMobile(loggedInUser, mobileNumber, RDMessageTemplateType.MOBILE_NUMBER_VERIFICATION);
        return ResponseEntity.ok("An OTP has been sent to your mobile number. Please enter the 6-digit number to proceed. The OTP will expire in 10 minutes.");
    }

    @Override
    public RDUserVerificationNumberResponseDto isUserNumberVerified() {
        RDUser user = userService.findByMobileNumber(CommonUtils.getUserName());
        if (user == null) {
            throw new RDBaseException("User Not Found", HttpStatus.NOT_FOUND.value());
        }

        String mobileNumber = user.getMobileNumber();
        boolean isNumberVerified = user.isNumberVerified();
        if (CommonUtils.isValidString(mobileNumber) && CommonUtils.isValidPhoneNumber(mobileNumber) && !isNumberVerified) {
            //send otp
            logger.info("User mobile number verification: otp sent: {}", mobileNumber);
            otpService.deleteUserAllOTP(user, mobileNumber);
            otpService.createUserOtpByMobile(user, mobileNumber, RDMessageTemplateType.MOBILE_NUMBER_VERIFICATION);
        } else {
            mobileNumber = null;
        }

        return new RDUserVerificationNumberResponseDto(mobileNumber, isNumberVerified);
    }


    @Async
    public void sendWelcomeEmailAsync(String email, String partner) {
        try {
            emailSendingService.sendWelcomeMail(new String[]{email}, partner);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }
}