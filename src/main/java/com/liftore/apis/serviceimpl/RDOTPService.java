package com.liftore.apis.serviceimpl;

import com.liftore.apis.authentication.entity.RDOTPRequestLimit;
import com.liftore.apis.authentication.repository.RDOTPLimitRepository;
import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDOTP;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.enums.RDAuthType;
import com.liftore.apis.enums.RDMessageTemplateType;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDOTPRepository;
import com.liftore.apis.service.IRDMessageService;
import com.liftore.apis.service.IRDOTPService;
import com.liftore.apis.service.IRDUserService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class RDOTPService implements IRDOTPService {


    private final RDOTPRepository otpRepository;
    private final IRDUserService userService;
    private final RDHeaderService headerService;
    private final IRDMessageService otpMessageService;
    private final RDOTPLimitRepository limitRepository;

    public RDOTPService(RDOTPRepository otpRepository, IRDUserService userService, RDHeaderService headerService, IRDMessageService otpMessageService, RDOTPLimitRepository limitRepository) {
        this.otpRepository = otpRepository;
        this.userService = userService;
        this.headerService = headerService;
        this.otpMessageService = otpMessageService;
        this.limitRepository = limitRepository;
    }

    @Override
    public List<RDOTP> findAll() {
        return null;
    }

    @Override
    public Optional<RDOTP> findById(Long id) {
        return otpRepository.findById(id);
    }

    @Override
    public RDOTP save(RDOTP entity) {
        return otpRepository.save(entity);
    }

    @Override
    public void deleteById(Long aLong) {

    }

    @Override
    public RDOTP findByOtpAndUserAndType(String otp, RDUser user, String username, RDMessageTemplateType type) {
        return otpRepository.findByOtpAndUserAndPartnerAndType(otp, user, username, headerService.getPartner(), type);
    }

    @Override
    public void deleteUserAllOTP(RDUser user, String username) {
        otpRepository.deleteUserAllOTP(user, username, headerService.getPartner());
    }

    @Override
    public void delete(RDOTP otp) {
        otpRepository.delete(otp);
    }

    @Override
    public RDUser createUserOtpByMobile(RDUser user, String mobileNumber, RDMessageTemplateType templateType) {
        return getUserOTP(user, mobileNumber, RDAuthType.MOBILE, templateType);
    }

    @Override
    public boolean isResendOtpAllowed(String mobileNumber) {
        LocalDate today = LocalDate.now();
        Optional<RDOTPRequestLimit> requestLimit = limitRepository.findByMobileNumberAndRequestDate(mobileNumber, today);

        if (requestLimit.isPresent()) {
            RDOTPRequestLimit limit = requestLimit.get();
            if (limit.getRequestCount() >= 3) {
                return false; // Daily limit reached
            }
            limit.setRequestCount(limit.getRequestCount() + 1); // Increment count
            limitRepository.save(limit);
        } else {
            // First request of the day
            RDOTPRequestLimit newLimit = new RDOTPRequestLimit(mobileNumber, today, 1);
            limitRepository.save(newLimit);
        }
        return true;
    }

    @Transactional
    private RDUser getUserOTP(RDUser user, String username, RDAuthType authType, RDMessageTemplateType templateType) {
        RDOTP otp = new RDOTP();
        String otpString = CommonUtils.generateOTP();
        otp.setOtp(otpString);
        otp.setUser(user);
        Instant expiry = Instant.now().plus(10, ChronoUnit.MINUTES);
        otp.setExpiry(expiry);
        otp.setAuthType(authType);
        otp.setUsername(username);
        otp.setType(templateType);
        otp.setPartner(headerService.getPartner());
        user.addOTP(otp);
        user = userService.save(user);
        boolean messageSending = otpMessageService.sendOTPMessage(username, otpString, templateType);
        //send otp to user mobile
        if (messageSending) {
            return user;
        } else {
            throw new RDBaseException("Something went wrong", HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
}