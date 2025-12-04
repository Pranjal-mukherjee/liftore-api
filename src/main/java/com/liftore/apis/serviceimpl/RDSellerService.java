package com.liftore.apis.serviceimpl;

import com.liftore.apis.common.CommonAPIs;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.seller.RDSellerBasicDataDto;
import com.liftore.apis.dto.seller.RDSellerRequestDto;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.entity.RDSeller;
import com.liftore.apis.enums.RDSellerType;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDSellerRepository;
import com.liftore.apis.service.IRDFileService;
import com.liftore.apis.service.IRDSellerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RDSellerService implements IRDSellerService {
    private final RDSellerRepository sellerRepository;
    private final DataConverter dataConverter;
    private final IRDFileService fileService;

    @Autowired
    public RDSellerService(RDSellerRepository sellerRepository, DataConverter dataConverter, IRDFileService fileService) {
        this.sellerRepository = sellerRepository;
        this.dataConverter = dataConverter;
        this.fileService = fileService;
    }

    @Override
    public RDSeller save(RDSellerRequestDto sellerRequestDto) {
        RDSeller seller = dataConverter.convertToEntity(sellerRequestDto, RDSeller.class);
        String state = CommonAPIs.getValidStateFromPincode(sellerRequestDto.getPostalCode());
        if (state != null) {
            seller.setState(state);
        }
        String signatureMediaName = sellerRequestDto.getSignatureMediaName();
        if (CommonUtils.isValidString(signatureMediaName)) {
            RDFile signature = fileService.save(signatureMediaName);
            if (signature != null) {
                seller.setSignature(signature);
            }
        }
        if (sellerRequestDto.getSellerType() == null) {
            seller.setSellerType(RDSellerType.COMMISSION_X);
        }
        return sellerRepository.save(seller);
    }

    @Override
    public RDSeller update(Long id, RDSellerRequestDto sellerRequestDto) {
        RDSeller seller = sellerRepository.findById(id).orElseThrow(() -> new RDBaseException("Seller not found", HttpStatus.NOT_FOUND.value()));
        seller.setFirstName(sellerRequestDto.getFirstName());
        seller.setLastName(sellerRequestDto.getLastName());
        seller.setAddress(sellerRequestDto.getAddress());
        seller.setCity(sellerRequestDto.getCity());
        seller.setCountry(sellerRequestDto.getCountry());
        String state = CommonAPIs.getValidStateFromPincode(sellerRequestDto.getPostalCode());
        if (state != null) {
            seller.setState(state);
        }

        seller.setPostalCode(seller.getPostalCode());
        seller.setMobileNumber(sellerRequestDto.getMobileNumber());
        seller.setPostalCode(sellerRequestDto.getPostalCode());
        seller.setPickupLocation(sellerRequestDto.getPickupLocation());
        seller.setGstIN(sellerRequestDto.getGstIN());
        seller.setPanNumber(sellerRequestDto.getPanNumber());
        seller.setUTCode(sellerRequestDto.getUTCode());
        seller.setFoodSafetyNumber(sellerRequestDto.getFoodSafetyNumber());
        seller.setFixedCommission(sellerRequestDto.isFixedCommission());
        seller.setSellerPricePercentage(sellerRequestDto.getSellerPricePercentage());
        seller.setEmail(sellerRequestDto.getEmail());

        seller.setShopperceCommissionPercentage(sellerRequestDto.getShopperceCommissionPercentage());
        seller.setSellerBearableLogisticPercentage(sellerRequestDto.getSellerBearableLogisticPercentage());

        if (sellerRequestDto.getSellerType() == null) {
            seller.setSellerType(RDSellerType.COMMISSION_X);
        } else {
            seller.setSellerType(sellerRequestDto.getSellerType());
        }

        String signatureMediaName = sellerRequestDto.getSignatureMediaName();
        if (CommonUtils.isValidString(signatureMediaName)) {
            RDFile signature = fileService.save(signatureMediaName);
            if (signature != null) {
                seller.setSignature(signature);
            }
        }

        return sellerRepository.save(seller);
    }

    @Override
    public void delete(Long id) {
        sellerRepository.deleteById(id);
    }

    @Override
    public RDSeller findById(Long id) {
        return sellerRepository.findById(id).orElseThrow(() -> new RDBaseException("Seller not found", HttpStatus.NOT_FOUND.value()));
    }

    @Override
    public Page<RDSeller> findAll( Integer pageNo, Integer size, String searchString) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        if(CommonUtils.isValidString(searchString)) {
            String firstName = "%" + searchString + "%";
            String lastName = "%" + searchString + "%";
            return sellerRepository.findAllByFirstNameIsLikeOrLastNameIsLike(firstName,lastName,pageable);
        }
        return sellerRepository.findAll(pageable);
    }

    @Override
    public List<RDSellerBasicDataDto> findAllBasicInfo() {
        return sellerRepository.findAllBasicInfo();
    }

    @Override
    public RDSeller findByEmail(String sellerEmail) {
        Optional<RDSeller> sellerEntity = sellerRepository.findByEmail(sellerEmail);
        return sellerEntity.orElse(null);
    }

    @Override
    public List<RDSeller> findAllByIdIn(List<Long> sellerIds) {
        return sellerRepository.findAllByIdIn(sellerIds);
    }

}