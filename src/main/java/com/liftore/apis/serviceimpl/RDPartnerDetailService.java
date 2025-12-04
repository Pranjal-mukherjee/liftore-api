package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.partner.RDPartnerDetailRequestDto;
import com.liftore.apis.dto.partner.RDPartnerDetailResponseDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDPartnerDetailRepository;
import com.liftore.apis.repository.RDPartnerRepository;
import com.liftore.apis.service.IRDFileService;
import com.liftore.apis.service.IRDPartnerDetailService;
import com.liftore.apis.service.IRDPartnerService;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RDPartnerDetailService implements IRDPartnerDetailService {
    private final RDHeaderService headerService;
    private final IRDPartnerService partnerService;
    private final RDPartnerDetailRepository partnerDetailRepository;
    private final IRDFileService fileService;
    private final DataConverter dataConverter;
    private final RDPartnerRepository partnerRepository;

    public RDPartnerDetailService(RDHeaderService headerService, IRDPartnerService partnerService, RDPartnerDetailRepository partnerDetailRepository, IRDFileService fileService, DataConverter dataConverter, RDPartnerRepository partnerRepository) {
        this.headerService = headerService;
        this.partnerService = partnerService;
        this.partnerDetailRepository = partnerDetailRepository;
        this.fileService = fileService;
        this.dataConverter = dataConverter;
        this.partnerRepository = partnerRepository;
    }

    @Override
    public Page<RDPartnerDetail> findAll(Integer pageNo, Integer size) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        return partnerDetailRepository.findAll(pageable);
    }
    @Override
    @Cacheable(value = "partnerDetails")
    public RDPartnerDetailResponseDto findById(Long id) {
        System.out.println("Fetching Partner Detail from db");
        Optional<RDPartnerDetail> partnerDetail = partnerDetailRepository.findById(id);
        if (partnerDetail.isPresent()) {
            return dataConverter.convertToDto(partnerDetail.get(), RDPartnerDetailResponseDto.class);
        }
        throw new RDBaseException("Partner Not Found", HttpStatus.NOT_FOUND.value());
    }

    @Override
    public RDPartnerDetail save(RDPartnerDetailRequestDto requestDto, Long partnerId) {
        Optional<RDPartner> partner = partnerService.findById(partnerId);
        if (partner.isEmpty()) {
            throw new RDBaseException("Partner not found", HttpStatus.NOT_FOUND.value());
        }

        RDPartnerDetail partnerDetail = getPartnerDetailObject(new RDPartnerDetail(), requestDto, partner.get());
        partnerDetail.setPartnerPageLayouts(dataConverter.convertToEntityList(requestDto.getPartnerPageLayouts(), RDPartnerPageLayout.class));
        return partnerDetailRepository.save(partnerDetail);
    }

    @Override
    @CachePut(value = "partnerDetails", key = "#id")
    public RDPartnerDetailResponseDto update(RDPartnerDetailRequestDto requestDto, Long id) {
        Optional<RDPartnerDetail> partnerDetailEntity = partnerDetailRepository.findById(id);
        if (partnerDetailEntity.isEmpty()) {
            throw new RDBaseException("Partner Data does not exist", HttpStatus.BAD_REQUEST.value());
        }

        RDPartnerDetail partnerDetail = partnerDetailEntity.get();
        partnerDetail = getPartnerDetailObject(partnerDetail, requestDto, partnerDetailEntity.get().getPartner());
        partnerDetail.getPartnerPageLayouts().clear();
        partnerDetail.setPartnerPageLayouts(dataConverter.convertToEntityList(requestDto.getPartnerPageLayouts(), RDPartnerPageLayout.class));
        return dataConverter.convertToDto(partnerDetailRepository.save(partnerDetail), RDPartnerDetailResponseDto.class);
    }

    @NotNull
    private RDPartnerDetail getPartnerDetailObject(RDPartnerDetail partnerDetail, RDPartnerDetailRequestDto requestDto, RDPartner partner) {

        partnerDetail.setPartner(partner);
        partnerDetail.setTitle(requestDto.getTitle());
        partnerDetail.setPartnerTagLine(requestDto.getPartnerTagLine());
        partnerDetail.setPartnerDescription(requestDto.getPartnerDescription());

        partnerDetail.setLogo(fileService.save(requestDto.getLogo()));
        partnerDetail.setHeroBg(fileService.save(requestDto.getHeroBg()));
        partnerDetail.setHeroMobileBg(fileService.save(requestDto.getHeroMobileBg()));

        partnerDetail.setTheme(requestDto.getTheme());
        partnerDetail.setGoogleAnalyticsKey(requestDto.getGoogleAnalyticsKey());
        partnerDetail.setPartnerWebsiteUrl(requestDto.getPartnerWebsiteUrl());

        partnerDetail.setContactNumbers(requestDto.getContactNumbers());
        partnerDetail.setFacebook(requestDto.getFacebook());
        partnerDetail.setInstagram(requestDto.getInstagram());
        partnerDetail.setTwitter(requestDto.getTwitter());
        partnerDetail.setLinkedin(requestDto.getLinkedin());
        partnerDetail.setMail(requestDto.getMail());
        partnerDetail.setCustomDescription(requestDto.getCustomDescription());
        RDFile cssFile = fileService.save(requestDto.getCssFile());
        if (cssFile != null) {
            partnerDetail.setCssFile(cssFile);
        }

        partnerDetail.setApiSecret(requestDto.getApiSecret());
        partnerDetail.setPartnerSSOWebsiteUrl(requestDto.getPartnerSSOWebsiteUrl());
        partnerDetail.setPartnerCMSUrl(requestDto.getPartnerCMSUrl());
        partnerDetail.setSSOEnabled(requestDto.isSSOEnabled());
        partnerDetail.setSignInButtonText(requestDto.getSignInButtonText());
        partnerDetail.setHeaderData(requestDto.getHeaderData());
        partnerDetail.setBodyData(requestDto.getBodyData());

        RDFile favicon = fileService.save(requestDto.getFavicon());
        if (favicon != null) {
            partnerDetail.setFavicon(favicon);
        }
        return partnerDetail;
    }

    @Override
    public void deleteById(Long id) {

    }

    @Override
    public JSONArray findAllPartnerPageLayoutKeys(String sections, RDPage page) {
        RDPartner partner = partnerRepository.findByPartner(headerService.getPartner());
        if (partner == null) {
            throw new RDBaseException("Partner not found", HttpStatus.NOT_FOUND.value());
        }

        if (partner.getPartnerDetail() == null) {
            return new JSONArray();
        }
        List<RDPartnerPageLayout> pageLayouts = partner.getPartnerDetail().getPartnerPageLayouts();
        if (page != null) {
            pageLayouts = pageLayouts.stream().filter(pageLayout -> page.equals(pageLayout.getPage())).toList();
        }
        // Check if the list is empty or null
        if (pageLayouts == null || pageLayouts.isEmpty()) {
            return new JSONArray(); // Return an empty JSON array if no data
        }

        if (CommonUtils.isValidString(sections)) {
            JSONArray jsonArray = new JSONArray();
            List<String> sectionList = Arrays.asList(sections.split(","));

            for (RDPartnerPageLayout layout : pageLayouts) {
                if (sectionList.contains(layout.getSection().name())) {
                    getKeyObject(layout, jsonArray);
                }
            }
            return jsonArray;

        } else {
            JSONArray jsonArray = new JSONArray();

            for (RDPartnerPageLayout layout : pageLayouts) {
                getKeyObject(layout, jsonArray);
            }
            return jsonArray;
        }
    }

    private static void getKeyObject(RDPartnerPageLayout layout, JSONArray jsonArray) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("section", layout.getSection().name());
        jsonObject.put("page", layout.getPage().name());
        jsonObject.put("keyName", layout.getKeyName());
        jsonArray.put(jsonObject);
    }
}