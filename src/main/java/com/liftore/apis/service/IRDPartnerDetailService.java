package com.liftore.apis.service;

import com.liftore.apis.dto.partner.RDPartnerDetailRequestDto;
import com.liftore.apis.dto.partner.RDPartnerDetailResponseDto;
import com.liftore.apis.entity.RDPartnerDetail;
import com.liftore.apis.enums.RDPage;
import org.json.JSONArray;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface IRDPartnerDetailService {
    Page<RDPartnerDetail> findAll(Integer pageNo, Integer size);

    RDPartnerDetailResponseDto findById(Long id);

    RDPartnerDetail save(RDPartnerDetailRequestDto requestDto, Long partnerId);

    RDPartnerDetailResponseDto update(RDPartnerDetailRequestDto requestDto, Long id);

    void deleteById(Long id);

    JSONArray findAllPartnerPageLayoutKeys(String sections, RDPage page);
}
