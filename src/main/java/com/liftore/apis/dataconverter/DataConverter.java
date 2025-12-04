package com.liftore.apis.dataconverter;

import com.liftore.apis.common.CommonUtils;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DataConverter {

    private final ModelMapper modelMapper;

    public DataConverter(ModelMapper mapper, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public <E, D> D convertToDto(E entity, Class<D> dtoClass) {
        if (entity == null) {
            return null;
        }
        return modelMapper.map(entity, dtoClass);
    }

    public <E, D> List<D> convertToDtoList(List<E> entities, Class<D> dtoClass) {
        if (entities == null) return new ArrayList<>();
        return entities.stream()
                .map(entity -> convertToDto(entity, dtoClass))
                .collect(Collectors.toList());
    }

    public <E, D> Page<D> convertToDtoPage(Page<E> entities, Class<D> dtoClass, Integer pageNo, Integer size) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        List<D> dtoList = entities.stream()
                .map(entity -> convertToDto(entity, dtoClass))
                .collect(Collectors.toList());
        return new PageImpl<>(dtoList, pageable, entities.getTotalElements());
    }

    public <E, D> E convertToEntity(D dto, Class<E> entityClass) {
        if (dto == null) return null;
        return modelMapper.map(dto, entityClass);
    }

    public <E, D> List<E> convertToEntityList(List<D> dtos, Class<E> entityClass) {
        if (dtos == null) return new ArrayList<>();
        return dtos.stream()
                .map(dto -> convertToDto(dto, entityClass))
                .collect(Collectors.toList());
    }
}