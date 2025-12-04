package com.liftore.apis.service;

import com.liftore.apis.dto.foldercreation.RDFolderCreationRequestDto;
import com.liftore.apis.entity.RDFolderCreation;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IRDFolderCreationService {
    RDFolderCreation save(RDFolderCreation entity);

    RDFolderCreation save(RDFolderCreationRequestDto requestDto);

    RDFolderCreation update(RDFolderCreation entity);

    List<RDFolderCreation> findAll();

    Page<RDFolderCreation> findAll(Integer pageNo, Integer size);

    void delete(Long id);
}