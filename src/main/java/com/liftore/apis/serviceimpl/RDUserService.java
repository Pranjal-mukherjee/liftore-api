package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dto.user.RDUserProfileRequestDto;
import com.liftore.apis.dto.user.RDUserProfileResponseDto;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.enums.RDGender;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDUserRepository;
import com.liftore.apis.service.IRDUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class RDUserService implements IRDUserService {

    private Logger logger = LoggerFactory.getLogger(RDUserService.class);

    private final RDUserRepository userRepository;
    private final RDHeaderService headerService;

    RDUserService(RDUserRepository userRepository, RDHeaderService headerService) {
        this.userRepository = userRepository;
        this.headerService = headerService;
    }

    @Override
    public RDUser findByMobileNumber(String mobileNumber) {
        if (CommonUtils.isValidString(mobileNumber)) {
            String partnerName = headerService.getPartner();
            System.out.println("Mobile number " + mobileNumber + " partnerName " + partnerName);
            return userRepository.findByMobileNumberAndPartner(mobileNumber, partnerName).orElse(null);
        }
        return null;
    }

    @Override
    public RDUser findByVerifiedMobileNumber(String mobileNumber) {
        if (CommonUtils.isValidString(mobileNumber)) {
            return userRepository.findByVerifiedMobileNumberAndPartner(mobileNumber, headerService.getPartner()).orElse(null);
        }
        return null;
    }

    @Override
    public RDUser save(RDUser user) {
        user.setPartner(headerService.getPartner());
        return userRepository.save(user);
    }

    @Override
    public Optional<RDUser> findById(long id) {
        return userRepository.findById(id);
    }

    @Override
    public RDUserProfileResponseDto findUser() {
        RDUser userObj = findByVerifiedMobileNumber(CommonUtils.getUserName());
        if (userObj != null) {
            RDUserProfileResponseDto userProfileResponseDto = new RDUserProfileResponseDto();
            userProfileResponseDto.setEmail(userObj.getEmail());
            userProfileResponseDto.setUserId(userObj.getId());
            userProfileResponseDto.setFirstName(userObj.getFirstName());
            userProfileResponseDto.setGender(userObj.getGender());
            userProfileResponseDto.setLastName(userObj.getLastName());
            userProfileResponseDto.setGenderList(Arrays.asList(RDGender.MALE, RDGender.FEMALE, RDGender.OTHER));
            return userProfileResponseDto;
        }
        throw new RDBaseException("User Not Found", HttpStatus.NOT_FOUND.value());
    }

    @Override
    public RDUserProfileResponseDto updateUser(RDUserProfileRequestDto userProfileRequestDto) {
        RDUser userObj = findByVerifiedMobileNumber(CommonUtils.getUserName());
        if (userObj != null) {

            RDUserProfileResponseDto userProfileResponseDto = new RDUserProfileResponseDto();
            if (userProfileRequestDto.getEmail() != null) {
                userObj.setEmail(userProfileRequestDto.getEmail());
                userProfileResponseDto.setEmail(userProfileRequestDto.getEmail());
            }
            if (userProfileRequestDto.getGender() != null) {
                userObj.setGender(userProfileRequestDto.getGender());
                userProfileResponseDto.setGender(userProfileRequestDto.getGender());
            }
            if (userProfileRequestDto.getFirstName() != null) {
                userObj.setFirstName(userProfileRequestDto.getFirstName());
                userProfileResponseDto.setFirstName(userProfileRequestDto.getFirstName());
            }
            if (userProfileRequestDto.getLastName() != null) {
                userObj.setLastName(userProfileRequestDto.getLastName());
                userProfileResponseDto.setLastName(userProfileRequestDto.getLastName());
            }
            userProfileResponseDto.setUserId(userObj.getId());
            userRepository.save(userObj);
            return userProfileResponseDto;
        }
        throw new RDBaseException("User Not Found", HttpStatus.NOT_FOUND.value());
    }

    @Override
    public Page<RDUser> findByAllByPartner(Integer pageNo, Integer size) {
        String partnerName = headerService.getHeader("Partner", true);
        Pageable pageable = CommonUtils.getPageable(pageNo, size, 25, "id", "desc");
        if (CommonUtils.isValidString(partnerName)) {
            return userRepository.findAllByPartner(partnerName, pageable);
        } else {
            List<String> partners = List.of("shopperce");
            return userRepository.findAllNotInPartner(partners, pageable);
        }
    }

    @Override
    public RDUser findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public RDUser findByEmailAndPartner(String email, String partnerName) {
        return userRepository.findByEmailAndPartner(email, partnerName);
    }


    public Page<RDUser> getUsersByPattern(String searchString,Integer pageNo, Integer size) {
        String search = "%" + searchString + "%";
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        return userRepository.findAllByFirstNameIsLikeOrLastNameIsLike(search, search,pageable);
    }

    @Override
    public RDUser findBySsoUserIdAndPartner(Integer userId, String partnerName) {
        return userRepository.findBySsoUserIdAndPartner(userId, partnerName);
    }
}