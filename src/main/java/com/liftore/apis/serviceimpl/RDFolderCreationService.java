package com.liftore.apis.serviceimpl;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.foldercreation.RDFolderCreationRequestDto;
import com.liftore.apis.entity.RDFolderCreation;
import com.liftore.apis.repository.RDFolderCreationRepository;
import com.liftore.apis.service.IRDFolderCreationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RDFolderCreationService implements IRDFolderCreationService {

    private final RDFolderCreationRepository folderCreationRepository;
    private final DataConverter dataConverter;

    public RDFolderCreationService(RDFolderCreationRepository folderCreationRepository, DataConverter dataConverter) {
        this.folderCreationRepository = folderCreationRepository;
        this.dataConverter = dataConverter;
    }

    @Override
    public RDFolderCreation save(RDFolderCreation entity) {
        return folderCreationRepository.save(entity);
    }

    @Override
    public RDFolderCreation save(RDFolderCreationRequestDto requestDto) {
        RDFolderCreation entity = dataConverter.convertToEntity(requestDto, RDFolderCreation.class);
        return folderCreationRepository.save(entity);
    }

    @Override
    public RDFolderCreation update(RDFolderCreation entity) {
        return folderCreationRepository.save(entity);
    }

    @Override
    public List<RDFolderCreation> findAll() {
        return folderCreationRepository.findAll();
    }

    @Override
    public Page<RDFolderCreation> findAll(Integer pageNo, Integer size) {
        Pageable pageable = PageRequest.of(pageNo, size);
        return folderCreationRepository.findAll(pageable);
    }

    @Override
    public void delete(Long id) {
        folderCreationRepository.deleteById(id);
    }
}