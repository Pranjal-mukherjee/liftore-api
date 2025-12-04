package com.liftore.apis.service;

import com.liftore.apis.base.IRDBaseService;
import com.liftore.apis.entity.RDOTP;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.enums.RDMessageTemplateType;

public interface IRDOTPService extends IRDBaseService<RDOTP, Long> {

    RDOTP findByOtpAndUserAndType(String otp, RDUser user, String username, RDMessageTemplateType type);

    void deleteUserAllOTP(RDUser user, String username);

    void delete(RDOTP otp);

    RDUser createUserOtpByMobile(RDUser user, String mobileNumber, RDMessageTemplateType messageTemplateType);

    boolean isResendOtpAllowed(String mobileNumber);
}
