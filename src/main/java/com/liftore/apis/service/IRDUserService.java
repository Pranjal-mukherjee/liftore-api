package com.liftore.apis.service;

import com.liftore.apis.dto.user.RDUserProfileRequestDto;
import com.liftore.apis.dto.user.RDUserProfileResponseDto;
import com.liftore.apis.entity.RDUser;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface IRDUserService {
    RDUser findByMobileNumber(String mobileNumber);

    RDUser findByVerifiedMobileNumber(String mobileNumber);

    RDUser save(RDUser user);

    Optional<RDUser> findById(long id);

    RDUserProfileResponseDto findUser();

    RDUserProfileResponseDto updateUser(RDUserProfileRequestDto userProfileRequestDto);

    Page<RDUser> findByAllByPartner(Integer pageNo, Integer size);

    RDUser findByEmail(String email);
    RDUser findByEmailAndPartner(String email, String partnerName);

    Page<RDUser> getUsersByPattern(String searchString,Integer pageNo, Integer size);

    RDUser findBySsoUserIdAndPartner(Integer userId, String partnerName);
}
