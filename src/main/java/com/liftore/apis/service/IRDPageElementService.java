package com.liftore.apis.service;

import com.liftore.apis.dto.pageelement.RDPageElementRequestDto;
import com.liftore.apis.entity.RDPageElement;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.enums.RDSection;
import com.liftore.apis.enums.RDTheme;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IRDPageElementService {

    RDPageElement save(RDPageElement pageElement);

    RDPageElement save(RDPageElementRequestDto pageElementRequest);

    RDPageElement update(Long id, RDPageElementRequestDto pageElement);

    RDPageElement findById(Long id);

    Page<RDPageElement> findAll(Integer pageNo, Integer size);

    void delete(Long id);

    List<RDPageElement> findAllByFilter(Integer pageNo, Integer size, RDTheme theme, RDPage page, RDSection section);
}