package com.liftore.apis.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.category.RDCategoryBasicDataDto;
import com.liftore.apis.dto.category.RDCategoryNavbarResponseDto;
import com.liftore.apis.dto.category.RDCategoryRequestDto;
import com.liftore.apis.dto.category.RDCategoryResponseDto;
import com.liftore.apis.entity.RDAttribute;
import com.liftore.apis.entity.RDCategory;
import com.liftore.apis.entity.RDFilterAttribute;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDCategoryRepository;
import com.liftore.apis.service.IRDAttributeService;
import com.liftore.apis.service.IRDCategoryService;
import com.liftore.apis.service.IRDFileService;
import com.liftore.apis.service.IRDFilterAttributeService;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class RDCategoryService implements IRDCategoryService {
    private final DataConverter dataConverter;
    private final RDCategoryRepository categoryRepository;
    private final IRDFileService fileService;
    private final IRDAttributeService rdAttributeService;
    private final IRDFilterAttributeService filterAttributeService;

    public RDCategoryService(DataConverter dataConverter, RDCategoryRepository categoryRepository, IRDFileService fileService, IRDAttributeService rdAttributeService, IRDFilterAttributeService filterAttributeService) {
        this.dataConverter = dataConverter;
        this.categoryRepository = categoryRepository;
        this.fileService = fileService;
        this.rdAttributeService = rdAttributeService;
        this.filterAttributeService = filterAttributeService;
    }

    @Override
    public List<RDCategory> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    public Optional<RDCategory> findById(Long id) {
        return categoryRepository.findById(id);
    }

    @Override
    public RDCategory save(RDCategory category) {
        Long parentId = category.getParentId();
        if (CommonUtils.isValidLong(parentId)) {
            Optional<RDCategory> parentCategory = findById(parentId);
            parentCategory.ifPresent(rdCategory -> rdCategory.setLastChild(false));
        }

        category.setLastChild(true);
        categoryRepository.save(category);
        setHierrachyUrl(category);
        return categoryRepository.save(category);
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        RDCategory category = findById(id).orElse(null);
        if (category == null) {
            throw new RDBaseException("Entity does not found", HttpStatus.NOT_FOUND.value());
        }
        if (CommonUtils.isValidLong(category.getParentId())) {
            Optional<RDCategory> parent = findById(category.getParentId());
            if (parent.isPresent()) {
                List<RDCategory> children = findAllChildrenByParentId(category.getParentId());
                if (children.size() == 1) {
                    RDCategory categoryParent = parent.get();
                    categoryParent.setLastChild(true);
                    categoryRepository.save(categoryParent);
                }
            }
        }
        categoryRepository.delete(category);
    }

    @Transactional
    @Override
    public RDCategory save(RDCategoryRequestDto categoryDto) {
        if (categoryDto != null && categoryRepository.findByUrl(categoryDto.getUrl()).isPresent()) {
            throw new RDBaseException("Category with the url '" + categoryDto.getUrl() + "' already exist", HttpStatus.CONFLICT.value());
        }
        if (categoryDto != null) {
            categoryDto.setDisplayName(categoryDto.getDisplayName().trim());
        }

        RDCategory category = dataConverter.convertToEntity(categoryDto, RDCategory.class);
        if (category != null) {
            Set<Long> attributeIds = categoryDto.getAttributeIds();
            Set<Long> filterIds = categoryDto.getFilterIds();
            if (attributeIds != null && !attributeIds.isEmpty()) {
                List<RDAttribute> attributes = new ArrayList<>();
                for (Long id : attributeIds) {
                    Optional<RDAttribute> attribute = rdAttributeService.findById(id);
                    attribute.ifPresent(attributes::add);
                }
                category.setAttributes(attributes);
            }
            if (filterIds != null && !filterIds.isEmpty()) {
                List<RDFilterAttribute> filterAttributes = new ArrayList<>();
                for (Long id : filterIds) {
                    Optional<RDFilterAttribute> filterAttribute = filterAttributeService.findById(id);
                    filterAttribute.ifPresent(filterAttributes::add);
                }
                category.setFilters(filterAttributes);
            }
            category.setBannerImage(fileService.save(categoryDto.getBannerImage()));
            category.setBackgroundImage(fileService.save(categoryDto.getBackgroundImage()));
            category.setThumbnailImage(fileService.save(categoryDto.getThumbnailImage()));

            if (CommonUtils.isValidLong(categoryDto.getParentId())) {
                Optional<RDCategory> parentCategory = findById(categoryDto.getParentId());
                parentCategory.ifPresent(rdCategory -> rdCategory.setLastChild(false));
            }
            category.setLastChild(true);
            setHierrachyUrl(category);
            return categoryRepository.save(category);

        }
        throw new RDBaseException("Entity could not be saved", HttpStatus.INTERNAL_SERVER_ERROR.value());
    }

    @Override
    public void setHierrachyUrl(RDCategory category) {
        List<RDCategory> linkedCategory = new ArrayList<>();
        List<RDCategory> hierarchy = getParentHierarchy(linkedCategory, category);
        StringBuilder hierarchyString = new StringBuilder();
        hierarchy.reversed().forEach(reverseCategory -> {
            hierarchyString.append(reverseCategory.getDisplayName()).append(">");
        });
        hierarchyString.deleteCharAt(hierarchyString.length() - 1);
        category.setHierarchy(hierarchyString.toString());
    }

    @Override
    public Page<RDCategory> findAll(Integer pageNo, Integer size) {
        return categoryRepository.findAll(CommonUtils.getPageable(pageNo, size));
    }

    @Override
    public Page<RDCategory> findAllChildren(Integer pageNo, Integer size) {
        return categoryRepository.findAllByIsLastChild(true, CommonUtils.getPageable(pageNo, size));
    }

    @Override
    public Page<RDCategory> findAllByFilter(Pageable pageable) {
        return null;
    }

    @Override
    public List<RDCategoryNavbarResponseDto> findAllByShowInNavbar() {
        return findAllCategoriesWithHierarchy();
    }

    @Override
    public List<RDCategory> getParentHierarchy(List<RDCategory> linkedCategories, RDCategory category) {
        if (category != null) {
            linkedCategories.add(category);
            if (CommonUtils.isValidLong(category.getParentId())) {
                Optional<RDCategory> cat = findById(category.getParentId());
                cat.ifPresent(rdCategory -> getParentHierarchy(linkedCategories, rdCategory));
            }
        }
        return linkedCategories;
    }

    @Override
    public List<RDCategory> findAllByVisibility(boolean isVisible) {
        return categoryRepository.findAllByVisibility(isVisible);
    }

    @Override
    public List<RDCategoryBasicDataDto> findAllBasicInfo() {
        return categoryRepository.findAllBasicInfo();
    }

    @Override
    public Optional<RDCategory> findByName(String name) {
        return categoryRepository.findByName(name);
    }

    @Transactional
    @Override
    public RDCategory update(Long id, RDCategoryRequestDto categoryDto) {
        RDCategory existingCategory = findById(id).orElseThrow();
        Optional<RDCategory> categoryByUrl = categoryRepository.findByUrl(categoryDto.getUrl());

        if (categoryByUrl.isPresent() && !existingCategory.getUrl().equals(categoryDto.getUrl())) {
            throw new RDBaseException("Category with the url '" + categoryDto.getUrl() + "' already exist", HttpStatus.CONFLICT.value());
        }

        existingCategory.setName(categoryDto.getName());
        existingCategory.setUrl(categoryDto.getUrl());
        existingCategory.setDescription(categoryDto.getDescription());
        existingCategory.setDisplayName(categoryDto.getDisplayName().trim());
        Long parentId = categoryDto.getParentId();
        existingCategory.setParentId(parentId);
        existingCategory.setTitle(categoryDto.getTitle());
        existingCategory.setSortingOrder(categoryDto.getSortingOrder());

        Set<Long> attributeIds = categoryDto.getAttributeIds();
        if (attributeIds != null && !attributeIds.isEmpty()) {
            List<RDAttribute> attributes = new ArrayList<>();
            for (Long attributeId : attributeIds) {
                Optional<RDAttribute> attribute = rdAttributeService.findById(attributeId);
                attribute.ifPresent(attributes::add);
            }
            existingCategory.updateAttributes(attributes);
        }
        Set<Long> filterAttributeIds = categoryDto.getFilterIds();
        if (filterAttributeIds != null && !filterAttributeIds.isEmpty()) {
            List<RDFilterAttribute> filterAttributes = new ArrayList<>();
            for (Long filterId : filterAttributeIds) {
                Optional<RDFilterAttribute> filterAttribute = filterAttributeService.findById(filterId);
                filterAttribute.ifPresent(filterAttributes::add);
            }
            existingCategory.updateFilters(filterAttributes);
        }
        existingCategory.setBannerImage(fileService.save(categoryDto.getBannerImage()));
        existingCategory.setBackgroundImage(fileService.save(categoryDto.getBackgroundImage()));
        existingCategory.setThumbnailImage(fileService.save(categoryDto.getThumbnailImage()));
        if (existingCategory.getHierarchy() == null || !existingCategory.getDisplayName().equals(categoryDto.getDisplayName())) {
            setHierrachyUrl(existingCategory);
        }
        if (CommonUtils.isValidLong(parentId)) {
            if (!parentId.equals(existingCategory.getParentId())) {
                Optional<RDCategory> parentCategory = findById(parentId);
                parentCategory.ifPresent(rdCategory -> rdCategory.setLastChild(false));
            }
        }
        existingCategory.setLastChild(true);
        return categoryRepository.save(existingCategory);
    }

    public List<RDCategoryNavbarResponseDto> findAllCategoriesWithHierarchy() {
        List<RDCategoryNavbarResponseDto> cats = new ArrayList<>();
        List<RDCategory> rootCategories = categoryRepository.findAllByParentIdIsNull();

        if (rootCategories != null && !rootCategories.isEmpty()) {
            cats = dataConverter.convertToDtoList(rootCategories, RDCategoryNavbarResponseDto.class);
            if (cats != null) {
                for (RDCategoryNavbarResponseDto cat : cats) {
                    getCategoryChildren(cat);
                }
            }
        }
        return cats;
    }

    @Override
    public List<RDCategory> findAllParent() {
        return categoryRepository.findAllByParentIdIsNull();
    }

    @Override
    public List<RDCategory> findAllChildrenByParentId(Long parentId) {
        return categoryRepository.findAllChildrenByParentId(parentId);
    }

    @Override
    public List<Long> findAllCategoriesBySellers(List<Long> sellerIds) {
        return categoryRepository.findAllCategoriesBySellers(sellerIds);
    }

    @Override
    public Page<RDCategoryResponseDto> findAllCategoriesBySellers(List<Long> sellerIds, Integer pageNo, Integer size) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size, null);

        List<RDCategoryResponseDto> categoriesDto = new ArrayList<>();
        Page<Long> categoryIds = categoryRepository.findAllCategoriesBySellers(sellerIds, pageable);
        if (!categoryIds.isEmpty()) {
            List<RDCategory> categories = categoryRepository.findByIdIn(categoryIds.getContent());
            if (categories != null && !categories.isEmpty()) {
                return new PageImpl<>(dataConverter.convertToDtoList(categories, RDCategoryResponseDto.class), pageable, categoryIds.getTotalElements());
            }
        }
        return new PageImpl<>(categoriesDto, pageable, categoryIds.getTotalElements());
    }

    @Override
    public void updateHierarchy() {
        List<RDCategory> categories = categoryRepository.findAll();
        categories.forEach(category -> {
            setHierrachyUrl(category);
            categoryRepository.save(category);
        });
    }

    @Override
    public List<RDCategoryBasicDataDto> findAllByPartner(String partner) {
        List<Long> categoryIds = categoryRepository.findAllByPartner(partner);
        List<RDCategory> finalListOfCategories = addParentIds(categoryIds);
        List<RDCategoryBasicDataDto> categoriesDto = new ArrayList<>();
        finalListOfCategories.forEach(category -> {
            RDCategoryBasicDataDto categoryBasicDataDto = new RDCategoryBasicDataDto(category.getId(), category.getHierarchy(), category.getUrl());
            categoriesDto.add(categoryBasicDataDto);
        });
        categoriesDto.sort(Comparator.comparing(dto -> dto.getDisplayName()!=null ? dto.getDisplayName().toLowerCase():""));
        return categoriesDto;
    }

    private List<RDCategory> addParentIds(List<Long> categoryIds) {
        List<RDCategory> finalListOfCategories = new ArrayList<>();
        categoryIds.forEach(categoryId -> {

            Optional<RDCategory> category = findById(categoryId);
            if (category.isPresent()) {
                RDCategory categoryEntity = category.get();
                List<RDCategory> linkedList = new ArrayList<>();
                List<RDCategory> listOfCategories = getParentHierarchy(linkedList, categoryEntity);
                listOfCategories.forEach(category1 -> {
                    if(!finalListOfCategories.contains(category1)) {
                        finalListOfCategories.add(category1);
                    }
                });

            }
        });
        return finalListOfCategories;
    }

    private void getCategoryChildren(RDCategoryNavbarResponseDto cat) {
        List<RDCategory> children = categoryRepository.findAllByParentIdLimit(cat.getId(), 3);
        if (children != null && !children.isEmpty()) {
            cat.setChildren(dataConverter.convertToDtoList(children, RDCategoryNavbarResponseDto.class));
            for (RDCategoryNavbarResponseDto subChild : cat.getChildren()) {
                getCategoryChildren(subChild);
            }
        }
    }
}
