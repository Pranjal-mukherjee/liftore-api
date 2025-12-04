package com.liftore.apis.serviceimpl;

import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.brand.RDBrandBasicDataDto;
import com.liftore.apis.dto.brand.RDBrandRequestDto;
import com.liftore.apis.entity.RDBrand;
import com.liftore.apis.repository.RDBrandRepository;
import com.liftore.apis.service.IRDBrandService;
import com.liftore.apis.service.IRDFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RDBrandService implements IRDBrandService {
    private final DataConverter dataConverter;
    private final IRDFileService fileService;
    @Autowired
    private final RDBrandRepository brandRepository;

    public RDBrandService(DataConverter dataConverter, IRDFileService fileService, RDBrandRepository brandRepository) {
        this.dataConverter = dataConverter;
        this.fileService = fileService;
        this.brandRepository = brandRepository;
    }

    @Override
    public List<RDBrand> findAll() {
        return brandRepository.findAll();
    }

    @Override
    public Optional<RDBrand> findById(Long id) {
        return brandRepository.findById(id);
    }

    @Override
    public RDBrand save(RDBrandRequestDto dto) {
        RDBrand brand = dataConverter.convertToEntity(dto, RDBrand.class);
        brand.setLogo(fileService.save(dto.getLogo()));
        return brandRepository.save(brand);
    }

    @Override
    public void deleteById(Long id) {
        brandRepository.deleteById(id);
    }

    @Override
    public List<RDBrandBasicDataDto> findAllBasicInfo() {
        return brandRepository.findAllBasicInfo();
    }

    @Override
    public Optional<RDBrand> findByName(String brand) {
        return brandRepository.findByName(brand);
    }
}
