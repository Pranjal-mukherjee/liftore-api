package com.liftore.apis.dashboard.publisheruser.service;

import com.liftore.apis.dashboard.publisheruser.dto.RDPublisherUserRequestDto;
import com.liftore.apis.dashboard.publisheruser.entity.RDPartnerUser;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;

public interface IRDPartnerUserService {
    RDPartnerUser save(@Valid RDPublisherUserRequestDto publisherUserRequestDto);

    void delete(Long id);

    RDPartnerUser update(Long id, @Valid RDPublisherUserRequestDto publisherUserRequestDto);

    Page<RDPartnerUser> findAllByPartnerId(Long partnerId, Integer pageNo, Integer size);

    RDPartnerUser findById(Long id);
}
