package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dao.RDPageElementDao;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.pageelement.RDPageElementRequestDto;
import com.liftore.apis.entity.RDPageElement;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.enums.RDSection;
import com.liftore.apis.enums.RDTheme;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDPageElementRepository;
import com.liftore.apis.service.IRDPageElementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RDPageElementService implements IRDPageElementService {

    private final RDPageElementRepository pageElementRepository;

    private final DataConverter dataConverter;
    private final RDHeaderService headerService;
    private final RDPageElementDao pageElementDao;

    public RDPageElementService(RDPageElementRepository pageElementRepository, DataConverter dataConverter, RDHeaderService headerService, RDPageElementDao pageElementDao) {
        this.pageElementRepository = pageElementRepository;
        this.dataConverter = dataConverter;
        this.headerService = headerService;
        this.pageElementDao = pageElementDao;
    }

    @Override
    public RDPageElement save(RDPageElement pageElement) {
        return pageElementRepository.save(pageElement);
    }

    @Override
    public RDPageElement save(RDPageElementRequestDto pageElementDto) {
        String partnerName = headerService.getPartner();
        RDTheme theme = pageElementDto.getTheme();
        RDPage page = pageElementDto.getPage();
        RDSection section = pageElementDto.getSection();
        Optional<RDPageElement> existingPageElementEntity = pageElementRepository.findByPartnerAndThemeAndPageAndSection(partnerName, theme, page, section);
        if (existingPageElementEntity.isPresent()) {
            throw new RDBaseException("Page element with same 'theme name ,page name and section name' exists", HttpStatus.CONFLICT.value());
        }
        RDPageElement pageElement = dataConverter.convertToEntity(pageElementDto, RDPageElement.class);
        pageElement.setPartner(partnerName);
        pageElement.setKeyName(pageElementDto.getKeyName());
        return pageElementRepository.save(pageElement);
    }

    @Override
    public RDPageElement update(Long id, RDPageElementRequestDto pageElementDto) {
        Optional<RDPageElement> pageElementEntity = pageElementRepository.findById(id);
        if (pageElementEntity.isEmpty()) {
            throw new RDBaseException("Page element not found", HttpStatus.NOT_FOUND.value());
        }

        String partnerName = headerService.getPartner();
        RDTheme theme = pageElementDto.getTheme();
        RDPage page = pageElementDto.getPage();
        RDSection section = pageElementDto.getSection();

        Optional<RDPageElement> existingPageElementEntity = pageElementRepository.findByPartnerAndThemeAndPageAndSection(partnerName, theme, page, section);

        if (existingPageElementEntity.isPresent() && !id.equals(existingPageElementEntity.get().getId())) {
            throw new RDBaseException("Page element with same 'theme name ,page name and section name' exists", HttpStatus.CONFLICT.value());
        }

        RDPageElement pageElement = pageElementEntity.get();
        pageElement.setPartner(headerService.getPartner());
        pageElement.setTheme(theme);
        pageElement.setPage(page);
        pageElement.setSection(section);
        pageElement.setContent(pageElementDto.getContent());
        pageElement.setOtherInfo(pageElementDto.getOtherInfo());
        pageElement.setKeyName(pageElementDto.getKeyName());
        return pageElementRepository.save(pageElement);
    }

    @Override
    public RDPageElement findById(Long id) {
        return pageElementRepository.findById(id)
                .orElseThrow(() -> new RDBaseException("Page element not found", HttpStatus.NOT_FOUND.value()));
    }

    @Override
    public Page<RDPageElement> findAll(Integer pageNo, Integer size) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        return pageElementRepository.findAll(pageable);
    }

    @Override
    public void delete(Long id) {
        pageElementRepository.deleteById(id);
    }

    @Override
    public List<RDPageElement> findAllByFilter(Integer pageNo, Integer size, RDTheme theme, RDPage page, RDSection section) {
        String partnerName = headerService.getPartner();
        return pageElementDao.findAllByFilter(pageNo, size, theme, page, section, partnerName);
    }
}