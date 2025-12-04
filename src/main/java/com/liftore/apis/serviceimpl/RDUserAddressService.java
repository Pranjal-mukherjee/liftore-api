package com.liftore.apis.serviceimpl;

import com.liftore.apis.common.CommonAPIs;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dto.user.address.RDUserAddressRequestDto;
import com.liftore.apis.entity.RDBillingUserAddress;
import com.liftore.apis.entity.RDUserAddress;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDShippingUserAddressRepository;
import com.liftore.apis.repository.RDUserAddressRepository;
import com.liftore.apis.service.IRDUserAddressService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class RDUserAddressService implements IRDUserAddressService {

    private final RDUserAddressRepository addressRepository;
    private final RDUserService userService;
    private final RDShippingUserAddressRepository shippingUserAddressRepository;

    public RDUserAddressService(RDUserAddressRepository addressRepository, RDUserService userService, RDShippingUserAddressRepository shippingUserAddressRepository) {
        this.addressRepository = addressRepository;
        this.userService = userService;
        this.shippingUserAddressRepository = shippingUserAddressRepository;
    }

    @Override
    public Optional<RDUserAddress> findById(long id) {
        String userName = CommonUtils.getUserName();
        RDUser user = userService.findByMobileNumber(userName);
        if (user == null) {
            throw new RDBaseException("User not found", HttpStatus.NOT_FOUND.value());
        }
        return addressRepository.findByIdAndUser(id, user);
    }

    @Override
    public List<RDUserAddress> findAll() {
        String userName = CommonUtils.getUserName();
        RDUser user = userService.findByMobileNumber(userName);
        if (user == null) {
            throw new RDBaseException("User not found", HttpStatus.NOT_FOUND.value());
        }
        return addressRepository.findAllByUser(user);
    }

    @Override
    public RDUserAddress save(RDUserAddress address) {
        return addressRepository.save(address);
    }

    @Transactional
    @Override
    public RDUserAddress save(RDUserAddressRequestDto dto) {
        String userName = CommonUtils.getUserName();
        RDUser user = userService.findByMobileNumber(userName);
        if (user == null) {
            throw new RDBaseException("User not found", HttpStatus.NOT_FOUND.value());
        }
        if (dto.isDefault()) {
            setDefaultAddressFalse(user);
        }

        RDUserAddress address = new RDUserAddress();
        address.setUser(user);
        if (dto.isDefault()) {
            address.setDefault(dto.isDefault());
        } else if (user.getAddresses() == null || user.getAddresses().isEmpty()) {
            address.setDefault(true);
        }
        address.setFullName(dto.getFullName());
        address.setMobileNumber(dto.getMobileNumber());
        address.setEmail(dto.getEmail());
        address.setPinCode(dto.getPinCode());
        address.setAddress(dto.getAddress());
        address.setDistrict(dto.getDistrict());
        String state = CommonAPIs.getValidStateFromPincode(dto.getPinCode());
        if (state != null) {
            address.setState(state);
        }else{
            address.setState(dto.getState());
        }
        setAddressType(address,dto.getAddressType());
        address.setLandmark(dto.getLandmark());
        address.setShippingIsBilling(true);
        if(!dto.getShippingIsBilling()){
            address.setShippingIsBilling(false);
            RDBillingUserAddress billingUserAddress = new RDBillingUserAddress();
            billingUserAddress.setUserAddress(address);
            billingUserAddress.setDefault(dto.getShippingAddress().isDefault());
            billingUserAddress.setPinCode(dto.getShippingAddress().getPinCode());
            billingUserAddress.setDistrict(dto.getShippingAddress().getDistrict());
            billingUserAddress.setUser(user);
            billingUserAddress.setAddress(dto.getShippingAddress().getAddress());
            billingUserAddress.setState(dto.getShippingAddress().getState());
            billingUserAddress.setEmail(dto.getShippingAddress().getEmail());
            billingUserAddress.setMobileNumber(dto.getShippingAddress().getMobileNumber());
            billingUserAddress.setFullName(dto.getShippingAddress().getFullName());
            billingUserAddress.setLandmark(dto.getShippingAddress().getLandmark());
            address.setBillingUserAddress(billingUserAddress);
            shippingUserAddressRepository.save(billingUserAddress);

        }
        return addressRepository.save(address);
    }

    private void setAddressType(RDUserAddress address,String dtoAddressType) {
        if (CommonUtils.isValidString(dtoAddressType)) {
            RDUserAddress.ADDRESS_TYPE addressType = null;
            try {
                addressType = RDUserAddress.ADDRESS_TYPE.valueOf(dtoAddressType.toUpperCase());
            } catch (Exception e) {
                addressType = RDUserAddress.ADDRESS_TYPE.OTHER;
            }
            address.setAddressType(addressType);
        }
    }

    @Transactional
    @Override
    public RDUserAddress update(Long id, RDUserAddressRequestDto dto) {
        String userName = CommonUtils.getUserName();
        RDUser user = userService.findByMobileNumber(userName);
        if (user == null) {
            throw new RDBaseException("User not found", HttpStatus.NOT_FOUND.value());
        }
        Optional<RDUserAddress> existingAddress = findById(id);
        if (existingAddress.isEmpty()) {
            throw new RDBaseException("Address not found", HttpStatus.NOT_FOUND.value());
        }
        RDUserAddress address = existingAddress.get();
        if (dto.isDefault()) {
            setDefaultAddressFalse(user);
        }

        address.setDefault(dto.isDefault());
        address.setFullName(dto.getFullName());
        address.setMobileNumber(dto.getMobileNumber());
        address.setEmail(dto.getEmail());
        address.setPinCode(dto.getPinCode());
        address.setPinCode(dto.getPinCode());
        address.setAddress(dto.getAddress());
        address.setDistrict(dto.getDistrict());
        String state = CommonAPIs.getValidStateFromPincode(dto.getPinCode());
        if (state != null) {
            address.setState(state);
        }else{
            address.setState(dto.getState());
        }
        address.setAddressType(RDUserAddress.ADDRESS_TYPE.valueOf(dto.getAddressType()));
        address.setLandmark(dto.getLandmark());
        address.setShippingIsBilling(true);
        if(!dto.getShippingIsBilling()){
            address.setShippingIsBilling(false);
            RDBillingUserAddress billingUserAddress = new RDBillingUserAddress();
            billingUserAddress.setUserAddress(address);
            billingUserAddress.setDefault(dto.getShippingAddress().isDefault());
            billingUserAddress.setPinCode(dto.getShippingAddress().getPinCode());
            billingUserAddress.setDistrict(dto.getShippingAddress().getDistrict());
            billingUserAddress.setUser(user);
            billingUserAddress.setAddress(dto.getShippingAddress().getAddress());
            billingUserAddress.setState(dto.getShippingAddress().getState());
            billingUserAddress.setEmail(dto.getShippingAddress().getEmail());
            billingUserAddress.setMobileNumber(dto.getShippingAddress().getMobileNumber());
            billingUserAddress.setFullName(dto.getShippingAddress().getFullName());
            billingUserAddress.setLandmark(dto.getShippingAddress().getLandmark());
            address.setBillingUserAddress(billingUserAddress);
            shippingUserAddressRepository.save(billingUserAddress);

        }
        return addressRepository.save(address);
    }

    @Override
    @Transactional
    public void deleteById(long id) {
        addressRepository.deleteById(id);
    }

    @Transactional
    public void delete(Long id) {
        String userName = CommonUtils.getUserName();
        RDUser user = userService.findByMobileNumber(userName);
        if (user == null) {
            throw new RDBaseException("User not found", HttpStatus.NOT_FOUND.value());
        }
        Optional<RDUserAddress> address = addressRepository.findByIdAndUser(id, user);
        if (address.isPresent()) {
            addressRepository.delete(address.get());
        } else {
            throw new RDBaseException("Address not found. Unable to delete", HttpStatus.NOT_FOUND.value());
        }
    }

    @Transactional
    private void setDefaultAddressFalse(RDUser user) {
        List<RDUserAddress> addresses = user.getAddresses();
        for (RDUserAddress address : addresses) {
            if (address.isDefault()) {
                address.setDefault(false);
            }
        }
        userService.save(user);
    }
}