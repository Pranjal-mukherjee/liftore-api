package com.liftore.apis.service;

import com.liftore.apis.base.IRDBaseService;
import com.liftore.apis.dto.category.RDCategoryBasicDataDto;
import com.liftore.apis.dto.category.RDCategoryNavbarResponseDto;
import com.liftore.apis.dto.category.RDCategoryRequestDto;
import com.liftore.apis.dto.category.RDCategoryResponseDto;
import com.liftore.apis.entity.RDCategory;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface IRDCategoryService extends IRDBaseService<RDCategory, Long> {
    @Transactional
    RDCategory save(RDCategoryRequestDto category);

    void setHierrachyUrl(RDCategory category);

    Page<RDCategory> findAll(Integer pageNo, Integer size);

    Page<RDCategory> findAllChildren(Integer pageNo, Integer size);

    Page<RDCategory> findAllByFilter(Pageable pageable);

    List<RDCategoryNavbarResponseDto> findAllByShowInNavbar();

    List<RDCategory> getParentHierarchy(List<RDCategory> linkedCategories, RDCategory category);

    List<RDCategory> findAllByVisibility(boolean isVisible);

    List<RDCategoryBasicDataDto> findAllBasicInfo();

    Optional<RDCategory> findByName(String name);

    Object update(Long id, @Valid RDCategoryRequestDto categoryRequest);

    List<RDCategory> findAllParent();

    List<RDCategory> findAllChildrenByParentId(Long parentId);

    List<Long> findAllCategoriesBySellers(List<Long> sellerIds);

    Page<RDCategoryResponseDto> findAllCategoriesBySellers(List<Long> sellerIds, Integer pageNo, Integer size);

    void updateHierarchy();

    List<RDCategoryBasicDataDto> findAllByPartner(String partner);
}