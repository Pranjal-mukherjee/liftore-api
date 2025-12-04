package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.category.RDCategoryBasicDataDto;
import com.liftore.apis.dto.menubilder.RDMenuBuilderRequestDto;
import com.liftore.apis.dto.menubilder.RDMenuBuilderResponseDto;
import com.liftore.apis.entity.RDCategory;
import com.liftore.apis.entity.RDMenuBuilder;
import com.liftore.apis.enums.RDMenuType;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDMenuBuilderRepository;
import com.liftore.apis.service.IRDCategoryService;
import com.liftore.apis.service.IRDFileService;
import com.liftore.apis.service.IRDMenuBuilderService;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.actuate.metrics.data.DefaultRepositoryTagsProvider;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RDMenuBuilderService implements IRDMenuBuilderService {

    private final RDMenuBuilderRepository menuBuilderRepository;
    private final IRDFileService fileService;
    private final DataConverter dataConverter;
    private final RDHeaderService headerService;
    private final IRDCategoryService categoryService;
    private final RedisTemplate<String,List<RDMenuBuilderResponseDto>> redisTemplateObject;

    public RDMenuBuilderService(RDMenuBuilderRepository menuBuilderRepository, IRDFileService fileService, DataConverter dataConverter, RDHeaderService headerService, IRDCategoryService categoryService, RedisTemplate<String,List<RDMenuBuilderResponseDto>> redisTemplate, DefaultRepositoryTagsProvider defaultRepositoryTagsProvider) {
        this.menuBuilderRepository = menuBuilderRepository;
        this.fileService = fileService;
        this.dataConverter = dataConverter;
        this.headerService = headerService;
        this.categoryService = categoryService;
        this.redisTemplateObject = redisTemplate;
    }

    @Override
    public Optional<RDMenuBuilder> findById(Long id) {
        return menuBuilderRepository.findById(id);
    }

    @Override
    public List<RDMenuBuilder> findAll() {
        return menuBuilderRepository.findAllByPartner(headerService.getPartner());
    }

    @Override
    public RDMenuBuilder save(RDMenuBuilderRequestDto menuBuilderRequest) {
        String partnerName = headerService.getPartner();
        RDMenuBuilder menuBuilder = dataConverter.convertToEntity(menuBuilderRequest, RDMenuBuilder.class);
        Optional<RDCategory> category = categoryService.findById(menuBuilderRequest.getCategoryId());
        if (CommonUtils.isValidString(menuBuilderRequest.getIconMediaName())) {
            menuBuilder.setIconMediaName(fileService.save(menuBuilderRequest.getIconMediaName()));
        } else {
            category.ifPresent(rdCategory -> menuBuilder.setIconMediaName(rdCategory.getThumbnailImage()));
        }
        menuBuilder.setPartner(partnerName);
        RDMenuBuilder menuBuilderSaved =  menuBuilderRepository.save(menuBuilder);
        //redis save process
        String redisKey = menuBuilderSaved.getMenuType().name() +"::" +  menuBuilderSaved.getPartner();
        List<RDMenuBuilderResponseDto> menuBuilderResponseDtos = redisTemplateObject.opsForValue().get(redisKey);
        RDMenuBuilderResponseDto menuBuilderResponseDto = changeCategoryAndParentForMenuBuilder(menuBuilderRequest, menuBuilderSaved, category);
        if(menuBuilderResponseDtos == null) {
            System.out.println("save first menubuilder res with key: " + redisKey);
            menuBuilderResponseDtos = findAllByMenuType(menuBuilderRequest.getMenuType());
            redisTemplateObject.opsForValue().set(redisKey,menuBuilderResponseDtos);
        }
        else{
            System.out.println("update/save menubuilder res with key: " + redisKey);
            menuBuilderResponseDtos.add(menuBuilderResponseDto);
            redisTemplateObject.opsForValue().set(redisKey,menuBuilderResponseDtos);
        }
        return menuBuilder;
    }

    private RDMenuBuilderResponseDto changeCategoryAndParentForMenuBuilder(RDMenuBuilderRequestDto menuBuilderRequest, RDMenuBuilder menuBuilderSaved, Optional<RDCategory> category) {
        RDMenuBuilderResponseDto menuBuilderResponseDto = dataConverter.convertToDto(menuBuilderSaved, RDMenuBuilderResponseDto.class);
        category.ifPresent(rdCategory -> menuBuilderResponseDto.setCategory(dataConverter.convertToDto(rdCategory,RDCategoryBasicDataDto.class)));
        if(menuBuilderRequest.getParentId() != null) {
            Optional<RDMenuBuilder> parentMenu = menuBuilderRepository.findById(menuBuilderRequest.getParentId());
            if(parentMenu.isPresent()) {
                menuBuilderResponseDto.setParentMenuBuilder(dataConverter.convertToDto(parentMenu,RDMenuBuilderResponseDto.class));
            }
        }
        return menuBuilderResponseDto;
    }

    @Override
    public RDMenuBuilder save(RDMenuBuilder menuBuilder) {
        String partnerName = headerService.getPartner();
        if (findByUrlAndMenuType(menuBuilder.getUrl(), menuBuilder.getMenuType()).isPresent()) {
            throw new RDBaseException("Url '" + menuBuilder.getUrl() + "' already linked", HttpStatus.CONFLICT.value());
        }
        menuBuilder.setPartner(partnerName);
        return menuBuilderRepository.save(menuBuilder);
    }

    @Override
    public List<RDMenuBuilderResponseDto> findAllByMenuType(RDMenuType menuType) {
        String partner = headerService.getPartner();
        String redisKey = menuType.name() + "::" + partner;
        List<RDMenuBuilder> menuBuilders;
        List<RDMenuBuilderResponseDto> menuBuildersDto = redisTemplateObject.opsForValue().get(redisKey);
        if(menuBuildersDto != null){
           return menuBuildersDto;
        }
        else {
            System.out.println("Fetch menubuilder from db");
            menuBuilders = menuBuilderRepository.findAllByMenuTypeAndPartner(menuType, partner);

            List<RDMenuBuilderResponseDto> menuBuilderResponse = new ArrayList<>();
            if (menuBuilders != null) {
                menuBuilders.forEach(menuBuilder -> {
                    RDMenuBuilderResponseDto menuBuilderResponseDto = dataConverter.convertToDto(menuBuilder, RDMenuBuilderResponseDto.class);
                    if (menuBuilder.getCategoryId() != null) {
                        Optional<RDCategory> category = categoryService.findById(menuBuilder.getCategoryId());
                        if (category.isPresent()) {
                            RDCategoryBasicDataDto basicDataDto = dataConverter.convertToDto(category, RDCategoryBasicDataDto.class);
                            menuBuilderResponseDto.setCategory(basicDataDto);
                        }
                    }
                    if (menuBuilder.getParentId() != null) {
                        Optional<RDMenuBuilder> parentMenuBuilder = findById(menuBuilder.getParentId());
                        if (parentMenuBuilder.isPresent()) {
                            RDMenuBuilderResponseDto parentMenuBuilderResponse = dataConverter.convertToDto(parentMenuBuilder, RDMenuBuilderResponseDto.class);
                            menuBuilderResponseDto.setParentMenuBuilder(parentMenuBuilderResponse);
                        }
                    }

                    menuBuilderResponse.add(menuBuilderResponseDto);
                });
            }
            return menuBuilderResponse;
        }
    }


    @Override
    public List<RDMenuBuilder> findAllMenuTypeByHierarchy(RDMenuType menuType) {
        List<RDMenuBuilder> menuTypes = menuBuilderRepository.findAllParentByMenuTypeAndPartner(menuType, headerService.getPartner());
        return menuTypes.stream().map(this::childrenMenuBuilder).collect(Collectors.toList());
    }

    @Override
    public List<RDMenuBuilder> findAllByCategoryId(Long categoryId) {
        return menuBuilderRepository.findByCategoryIdAndPartner(categoryId, headerService.getPartner());
    }

    @Override
    public RDMenuBuilder update(Long id, RDMenuBuilderRequestDto menuDetails) {
        RDMenuBuilder menuBuilder = menuBuilderRepository.findByIdAndPartner(id, headerService.getPartner()).orElseThrow(() -> new RDBaseException("Menu not found", HttpStatus.NOT_FOUND.value()));
        Optional<RDMenuBuilder> existingData = findByUrlAndMenuType(menuDetails.getUrl(), menuDetails.getMenuType());
        if (existingData.isPresent() && !existingData.get().getUrl().equals(menuBuilder.getUrl())) {
            throw new RDBaseException("Url '" + menuDetails.getUrl() + "' already linked", HttpStatus.CONFLICT.value());
        }
        menuBuilder.setDisplayName(menuDetails.getDisplayName());
        menuBuilder.setMenuType(menuDetails.getMenuType());
        menuBuilder.setCategoryId(menuDetails.getCategoryId());
        menuBuilder.setUrl(menuDetails.getUrl());
        menuBuilder.setOrderIndex(menuDetails.getOrderIndex());
        menuBuilder.setVisibility(menuBuilder.isVisibility());
        menuBuilder.setIconMediaName(fileService.save(menuDetails.getIconMediaName()));
        menuBuilder.setParentId(menuDetails.getParentId());
        menuBuilder =  menuBuilderRepository.save(menuBuilder);
        String redisKey = menuBuilder.getMenuType().name() + "::" + menuBuilder.getPartner();
        List<RDMenuBuilderResponseDto> menuBuilderResponseDtos = redisTemplateObject.opsForValue().get(redisKey);
        Optional<RDCategory> category = categoryService.findById(menuDetails.getCategoryId());
        RDMenuBuilderResponseDto menuBuilderResponseDto = changeCategoryAndParentForMenuBuilder(menuDetails,menuBuilder,category);

        if (menuBuilderResponseDtos != null) {
            List<RDMenuBuilderResponseDto> updatedList = menuBuilderResponseDtos.stream()
                    .map(item -> item.getId().equals(menuBuilderResponseDto.getId()) ? menuBuilderResponseDto : item)
                    .collect(Collectors.toList());
            redisTemplateObject.opsForValue().set(redisKey,updatedList);
        }
        else{
            menuBuilderResponseDtos = findAllByMenuType(menuDetails.getMenuType());
            List<RDMenuBuilderResponseDto> updatedList = menuBuilderResponseDtos.stream()
                    .map(item -> item.getId().equals(menuBuilderResponseDto.getId()) ? menuBuilderResponseDto : item)
                    .collect(Collectors.toList());
            redisTemplateObject.opsForValue().set(redisKey,updatedList);
        }
        return menuBuilder;
    }

    @Override
    public void delete(Long id) {
        Optional<RDMenuBuilder> menuBuilder = findById(id);
        if (menuBuilder.isPresent()) {
            RDMenuBuilder menuBuilderEntity = menuBuilder.get();
            String redisKey = menuBuilderEntity.getMenuType().name() + "::" + menuBuilderEntity.getPartner();
            redisTemplateObject.delete(redisKey);
        }
        menuBuilderRepository.deleteById(id);
    }

    @Override
    public Optional<RDMenuBuilder> findByUrlAndMenuType(String url, RDMenuType menuType) {
        return menuBuilderRepository.findByUrlAndMenuTypeAndPartner(url, menuType, headerService.getPartner());
    }

    @Override
    public RDMenuBuilder findByUrl(String url) {
        Optional<RDMenuBuilder> menuBuilderEntity = menuBuilderRepository.findFirstByUrlAndPartner(url, headerService.getPartner());
        if (menuBuilderEntity.isPresent()) menuBuilderEntity.get();
        return null;
    }

    @Override
    public RDMenuBuilder findByUrlAndPartner(String url, String partnerName) {
        return menuBuilderRepository.findByUrlAndPartner(url, partnerName);
    }

    @Override
    public List<RDMenuBuilder> findAllByUrlAndPartner(String url, String partnerName) {
        return menuBuilderRepository.findAllByUrlAndPartner(url, partnerName);
    }

    @Override
    public void createBulkMenuBuilder(JSONArray menuBuilderRequest) {
        if (menuBuilderRequest == null || menuBuilderRequest.isEmpty()) {
            throw new RDBaseException("MenuBuilder request is empty", HttpStatus.BAD_REQUEST.value());
        }

        String partnerName = headerService.getPartner();
        for (int i = 0; i < menuBuilderRequest.length(); i++) {
            JSONObject menuBuilderJson = menuBuilderRequest.getJSONObject(i);
            String menuTypeString = menuBuilderJson.optString("menuType", null);
            if (CommonUtils.isValidString(menuTypeString)) {
                RDMenuType menuType = RDMenuType.valueOf(menuTypeString);
                JSONArray values = menuBuilderJson.optJSONArray("values", null);
                List<RDMenuBuilder> existingMenuBuilders = menuBuilderRepository.findAllByMenuTypeAndPartner(menuType, partnerName);
                if (existingMenuBuilders == null) {
                    existingMenuBuilders = new ArrayList<>();
                }
                if (values != null && !values.isEmpty()) {
                    for (int j = 0; j < values.length(); j++) {
                        JSONObject menuData = values.optJSONObject(j);
                        long categoryId = menuData.optLong("categoryId");
                        boolean isIncludeParent = menuData.optBoolean("includeParent", false);

                        Optional<RDCategory> categoryEntity = categoryService.findById(categoryId);
                        if (categoryEntity.isEmpty()) {
                            continue;
                        }
                        RDCategory category = categoryEntity.get();
                        RDMenuBuilder menuBuilder = createMenuBuilder(menuType, partnerName, category, i + 1);

                        existingMenuBuilders.remove(menuBuilder);

                        if (isIncludeParent && CommonUtils.isValidLong(category.getParentId())) {
                            Optional<RDCategory> parentPartnerCategoryEntity = categoryService.findById(category.getParentId());
                            if (parentPartnerCategoryEntity.isPresent()) {
                                createParentMenuBuilder(parentPartnerCategoryEntity.get(), menuType, partnerName, menuBuilder, existingMenuBuilders);
                            }
                        }
                    }
                }
                if (!existingMenuBuilders.isEmpty()) {
                    for (RDMenuBuilder menuBuilder : existingMenuBuilders) {
                        if (menuBuilder.getParentId() != null) {
                            menuBuilderRepository.delete(menuBuilder);
                        }
                    }

                    for (RDMenuBuilder menuBuilder : existingMenuBuilders) {
                        List<RDMenuBuilder> menuBuilders = menuBuilderRepository.findByParentIdAndPartnerAndMenuType(menuBuilder.getId(), partnerName, menuType);
                        if (menuBuilders == null || menuBuilders.isEmpty()) {
                            menuBuilderRepository.delete(menuBuilder);
                        }
                    }
                }
            }
        }
    }

    @Transactional
    @Override
    public void removeByOriginalCategories(List<Long> existingCategoryIds, String partnerName) {
        menuBuilderRepository.removeByOriginalCategories(existingCategoryIds, partnerName);
    }

    private RDMenuBuilder createMenuBuilder(RDMenuType menuType, String partnerName, RDCategory category,
                                            int sortingOrder) {
        Long categoryId = category.getId();
        Optional<RDMenuBuilder> menuBuilderEntity = menuBuilderRepository.findByCategoryIdAndMenuTypeAndPartner(categoryId, menuType, partnerName);
        if (menuBuilderEntity.isEmpty()) {
            RDMenuBuilder menuBuilder = new RDMenuBuilder();
            menuBuilder.setMenuType(menuType);
            menuBuilder.setPartner(partnerName);
            menuBuilder.setDisplayName(category.getDisplayName());
            menuBuilder.setOrderIndex(sortingOrder);
            menuBuilder.setUrl(category.getUrl());
            menuBuilder.setCategoryId(categoryId);
            menuBuilder.setVisibility(true);
            menuBuilder.setIconMediaName(category.getThumbnailImage());
            return menuBuilderRepository.save(menuBuilder);
        }
        return menuBuilderEntity.get();
    }

    private void createParentMenuBuilder(RDCategory category, RDMenuType menuType, String partnerName, RDMenuBuilder menuBuilder, List<RDMenuBuilder> existingMenuBuilders) {
        Optional<RDMenuBuilder> menuBuilderEntity = menuBuilderRepository.findByCategoryIdAndMenuTypeAndPartner(category.getId(), menuType, partnerName);
        if (menuBuilderEntity.isEmpty()) {
            RDMenuBuilder parentMenuBuilder = createMenuBuilder(menuType, partnerName, category, 1);
            menuBuilder.setParentId(parentMenuBuilder.getId());
            menuBuilderRepository.save(menuBuilder);
            existingMenuBuilders.remove(parentMenuBuilder);
        } else {
            menuBuilder.setParentId(menuBuilderEntity.get().getId());
            menuBuilderRepository.save(menuBuilder);
        }

        Long parentCategoryId = category.getParentId();
        if (CommonUtils.isValidLong(parentCategoryId)) {
            Optional<RDCategory> parentCategoryEntity = categoryService.findById(parentCategoryId);
            if (parentCategoryEntity.isPresent() && CommonUtils.isValidLong(parentCategoryEntity.get().getParentId())) {
                createParentMenuBuilder(parentCategoryEntity.get(), menuType, partnerName, menuBuilder, existingMenuBuilders);
            }
        }
    }

    private RDMenuBuilder childrenMenuBuilder(RDMenuBuilder menuBuilder) {
        List<RDMenuBuilder> childMenus = menuBuilderRepository.findByParentIdAndPartner(menuBuilder.getId(), headerService.getPartner());
        if (childMenus != null && !childMenus.isEmpty()) {
            List<RDMenuBuilder> children = new ArrayList<>();
            for (RDMenuBuilder child : childMenus) {
                children.add(child);
                childrenMenuBuilder(child);
            }
            menuBuilder.setChildren(children);
        }
        return menuBuilder;
    }
}