package com.liftore.apis.dashboard.publisheruser.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dashboard.publisheruser.dto.RDPublisherUserRequestDto;
import com.liftore.apis.dashboard.publisheruser.entity.RDPartnerUser;
import com.liftore.apis.dashboard.publisheruser.repository.RDPartnerUserRepository;
import com.liftore.apis.dashboard.publisheruser.service.IRDPartnerUserService;
import com.liftore.apis.dashboard.sellerUser.dto.RDSellerUserRequestDto;
import com.liftore.apis.entity.RDPartner;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDPartnerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RDPartnerUserService implements IRDPartnerUserService {
    private final RDPartnerUserRepository partnerUserRepository;
    private final RDPartnerRepository partnerRepository;
    private final PasswordEncoder passwordEncoder;

    public RDPartnerUserService(RDPartnerUserRepository partnerUserRepository, RDPartnerRepository partnerRepository, PasswordEncoder passwordEncoder) {
        this.partnerUserRepository = partnerUserRepository;
        this.partnerRepository = partnerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public RDPartnerUser save(RDPublisherUserRequestDto publisherUserRequestDto) {
        Optional<RDPartnerUser> partnerUserOptional = partnerUserRepository.findByEmail(publisherUserRequestDto.getEmail());
        if (partnerUserOptional.isPresent()) {
            throw new RDBaseException("User with same email exist", HttpStatus.NOT_FOUND.value());
        }
        Optional<RDPartner> partnerOptional = partnerRepository.findById(publisherUserRequestDto.getPartnerId());
        RDPartner partner = partnerOptional.orElseThrow(() ->
                new RDBaseException("Partner not found", HttpStatus.NOT_FOUND.value()));

        RDPartnerUser partnerUser = new RDPartnerUser();
        partnerUser.setEmail(publisherUserRequestDto.getEmail());
        partnerUser.setFirstName(publisherUserRequestDto.getFirstName());
        partnerUser.setLastName(publisherUserRequestDto.getLastName());
        partnerUser.setPassword(passwordEncoder.encode(publisherUserRequestDto.getPassword()));
        partnerUser.setPartner(partner);

        return partnerUserRepository.save(partnerUser);
    }

    @Override
    public void delete(Long id) {
        Optional<RDPartnerUser> partnerOptional = partnerUserRepository.findById(id);
        RDPartnerUser partner = partnerOptional.orElseThrow(() ->
                new RDBaseException("Partner not found", HttpStatus.NOT_FOUND.value()));
        partnerUserRepository.delete(partner);
    }

    @Override
    public RDPartnerUser update(Long id, RDPublisherUserRequestDto partnerUserRequestDto) {
        Optional<RDPartnerUser> partnerUserOptional = partnerUserRepository.findByEmail(partnerUserRequestDto.getEmail());
        if (partnerUserOptional.isPresent() && !partnerUserOptional.get().getId().equals(id)) {
            throw new RDBaseException("User with same email exist", HttpStatus.NOT_FOUND.value());
        }
        Optional<RDPartnerUser> partnerOptional = partnerUserRepository.findById(id);
        RDPartnerUser partnerUser = partnerOptional.orElseThrow(() ->
                new RDBaseException("Partner not found", HttpStatus.NOT_FOUND.value()));
    
        partnerUser.setEmail(partnerUserRequestDto.getEmail());
        partnerUser.setFirstName(partnerUserRequestDto.getFirstName());
        partnerUser.setLastName(partnerUserRequestDto.getLastName());
        return partnerUserRepository.save(partnerUser);
    }

    @Override
    public Page<RDPartnerUser> findAllByPartnerId(Long partnerId, Integer pageNo, Integer size) {
        Optional<RDPartner> partnerOptional = partnerRepository.findById(partnerId);
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        return partnerUserRepository.findAllByPartner(partnerOptional,pageable);
    }

    @Override
    public RDPartnerUser findById(Long id) {
        return partnerUserRepository.findById(id).orElseThrow(() -> new RDBaseException("Partner not found with ID: " + id, HttpStatus.NOT_FOUND.value()));
    }
}
