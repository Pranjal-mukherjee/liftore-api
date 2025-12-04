package com.liftore.apis.authentication.serviceimpl;

import com.liftore.apis.authentication.dto.RDAuthenticationResponse;
import com.liftore.apis.authentication.service.IRDSSOAuthenticationService;
import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDPartner;
import com.liftore.apis.entity.RDPartnerDetail;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.enums.RDMessageTemplateType;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.jwt.RDJwtService;
import com.liftore.apis.service.IRDOTPService;
import com.liftore.apis.service.IRDPartnerService;
import com.liftore.apis.service.IRDUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;

@Service
public class RDSSOAuthenticationService implements IRDSSOAuthenticationService {
    private static final String CMS_USER_VALIDATE_URL = "/dev/h-api/validateUser";
    private Logger logger = LoggerFactory.getLogger(RDSSOAuthenticationService.class);

    private final PasswordEncoder passwordEncoder;

    private final IRDPartnerService partnerService;
    private final RDHeaderService headerService;
    private final RestTemplate restTemplate;
    private final IRDUserService userService;
    private final RDJwtService jwtService;
    private final IRDOTPService otpService;

    public RDSSOAuthenticationService(PasswordEncoder passwordEncoder, IRDPartnerService partnerService, RDHeaderService headerService, RestTemplate restTemplate, IRDUserService userService, RDJwtService jwtService, IRDOTPService otpService) {
        this.passwordEncoder = passwordEncoder;
        this.partnerService = partnerService;
        this.headerService = headerService;
        this.restTemplate = restTemplate;
        this.userService = userService;
        this.jwtService = jwtService;
        this.otpService = otpService;
    }

    @Override
    public RDAuthenticationResponse validateAndTokenGeneration(HttpServletRequest request) {

        String code = request.getParameter("code");
        if (!CommonUtils.isValidString(code)) {
            code = request.getParameter("token");
        }

        //validate data
        if (!CommonUtils.isValidString(code)) {
            throw new RDBaseException("Required data code is missing", HttpStatus.BAD_REQUEST.value());
        }

        //get the user object from cms
        //call api and fetch data

        String partnerName = headerService.getPartner();
        JSONObject userData = getUserDataFromAPI(code, partnerName);
        String email = userData.optString("email", null);
        String phone = userData.optString("phone", null);
        String firstName = userData.optString("first_name", null);
        String lastName = userData.optString("last_name", null);
        Integer userId = userData.optInt("userId", 0);
        if (!CommonUtils.isValidString(firstName)) {
            firstName = "SSO";
        }

        logger.info("SSo User Info: {}", userData);

        if (CommonUtils.isValidInteger(userId)) {
            phone = CommonUtils.extractLast10Digits(phone);
            RDUser user = userService.findBySsoUserIdAndPartner(userId, partnerName);

            if (user == null) {
                //create user
                user = new RDUser();
                if (!CommonUtils.isValidString(firstName)) {
                    firstName = "SSO";
                }
                user.setFirstName(firstName);
                if (!CommonUtils.isValidString(lastName)) {
                    lastName = "User";
                }
                user.setLastName(lastName);
                user.setEmail(email);

                if (CommonUtils.isValidString(phone)) {
                    user.setMobileNumber(phone);
                }

                user.setPartner(partnerName);
                user.setPassword(passwordEncoder.encode(CommonUtils.getUniqueId()));
                user.setSsoUserId(userId);
                userService.save(user);

                RDAuthenticationResponse authenticationResponse = new RDAuthenticationResponse();
                authenticationResponse.setNumberVerified(false);
                if (CommonUtils.isValidString(user.getMobileNumber())) {
                    authenticationResponse.setMobileNumber(user.getMobileNumber());

                    //send otp
                    otpService.deleteUserAllOTP(user, phone);
                    otpService.createUserOtpByMobile(user, phone, RDMessageTemplateType.MOBILE_NUMBER_VERIFICATION);
                }
                return authenticationResponse;
            } else {
                //validate if existing info is same or else update
                boolean isUserModified = false;
                if (CommonUtils.isValidString(firstName) && !user.getFirstName().equals(firstName)) {
                    user.setFirstName(firstName);
                    isUserModified = true;
                }
                if (CommonUtils.isValidString(lastName) && !user.getLastName().equals(lastName)) {
                    user.setLastName(lastName);
                    isUserModified = true;
                }

              if(CommonUtils.isValidString(phone) && !CommonUtils.isValidString(user.getMobileNumber())) {
                    user.setMobileNumber(phone);
                    user.setNumberVerified(false);
                    isUserModified = true;
                }

                if (!CommonUtils.isValidInteger(user.getSsoUserId())) {
                    user.setSsoUserId(userId);
                }

                if (isUserModified) {
                    userService.save(user);
                }

                RDAuthenticationResponse authenticationResponse = new RDAuthenticationResponse(user.getFirstName(), user.getLastName(), user.getMobileNumber(), null);
                if (!user.isNumberVerified()) {
                    authenticationResponse = new RDAuthenticationResponse();
                    authenticationResponse.setNumberVerified(false);
                    if (CommonUtils.isValidString(user.getMobileNumber())) {
                        authenticationResponse.setMobileNumber(user.getMobileNumber());

                        //send otp
                        if (!CommonUtils.isValidString(phone)) {
                            phone = user.getMobileNumber();
                        }
                        otpService.deleteUserAllOTP(user, phone);
                        otpService.createUserOtpByMobile(user, phone, RDMessageTemplateType.MOBILE_NUMBER_VERIFICATION);
                    }
                } else {
                    authenticationResponse.setNumberVerified(true);
                    HashMap<String, Object> claims = new HashMap<>();
                    claims.put("role", "ROLE_USER");
                    String jwtToken = jwtService.generateToken(user, claims);
                    authenticationResponse.setToken(jwtToken);
                }
                return authenticationResponse;
            }
        } else {
            throw new RDBaseException("User not found", HttpStatus.NOT_FOUND.value());
        }
    }

    @Override
    public JSONObject getUserDataObjectFromAPI(String code, String partnerName) {
        return getUserDataFromAPI(code, partnerName);
    }

    private JSONObject getUserDataFromAPI(String code, String partnerName) {

        //sending request to the cms and fetching user data to verify if user exist or not

        RDPartner partner = partnerService.findByPartner(partnerName);

        if (partner == null || partner.getPartnerDetail() == null) {
            throw new RDBaseException("Partner not found", HttpStatus.BAD_REQUEST.value());
        }

        RDPartnerDetail partnerDetail = partner.getPartnerDetail();

        //sessionId is like user unique it or jwt token
        String sessionId = code;

        //s-id is like api key for the cms
        String sId = partnerDetail.getApiSecret();

        if (!CommonUtils.isValidString(sId)) {
            throw new RDBaseException("Required data api secret is missing", HttpStatus.BAD_REQUEST.value());
        }

        String apiEndpoint = partnerDetail.getPartnerCMSUrl();

        String url = apiEndpoint + CMS_USER_VALIDATE_URL;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("s-id", sId);

        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("sessionId", sessionId);

        HttpEntity<LinkedMultiValueMap<String, String>> entity = new HttpEntity<>(params, headers);

        String userResponse = null;
        try {
            userResponse = restTemplate.postForObject(url, entity, String.class);
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            // Extract the status code from the exception
            HttpStatusCode statusCode = e.getStatusCode();
            HttpStatus httpStatus = HttpStatus.valueOf(statusCode.value());

            //if response is not body means session id is missing or wrong
            logger.error("Exception in CMS user validate api reason {}, status code {}", httpStatus.getReasonPhrase(), httpStatus.value());

            String message = e.getMessage();

            if (httpStatus.value() == HttpStatus.UNAUTHORIZED.value()) {
                message += ". Reason could be missing or wrong sessionId, or user does not exist.";
            }
            throw new RDBaseException(message, HttpStatus.INTERNAL_SERVER_ERROR.value());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new RDBaseException(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
        return new JSONObject(userResponse);
    }

}
