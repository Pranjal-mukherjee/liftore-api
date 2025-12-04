package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dto.filter.RDFilterAttributePropertyDto;
import com.liftore.apis.dto.filter.RDFilterDataResponseDto;
import com.liftore.apis.dto.filter.RDFilterValueDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.enums.RDGender;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.*;
import com.liftore.apis.service.IRDCategoryService;
import com.liftore.apis.service.IRDFilterAttributeService;
import com.liftore.apis.service.IRDSearchService;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RDFilterAttributeService implements IRDFilterAttributeService {
    private final RDFilterAttributeRepository filterAttributeRepository;
    private final RDHeaderService headerService;
    private final RDMenuBuilderRepository menuBuilderRepository;
    @Lazy
    private final IRDCategoryService categoryService;
    private final RDPartnerProductVariantSellerRepository partnerProductVariantSeller;
    private final IRDSearchService searchService;
    public RDFilterAttributeService(RDFilterAttributeRepository filterAttributeRepository, RDHeaderService headerService, RDMenuBuilderRepository menuBuilderRepository, @Lazy IRDCategoryService categoryService, RDPartnerProductVariantSellerRepository partnerProductVariantSeller, IRDSearchService searchService) {
        this.filterAttributeRepository = filterAttributeRepository;
        this.headerService = headerService;
        this.menuBuilderRepository = menuBuilderRepository;
        this.categoryService = categoryService;
        this.partnerProductVariantSeller = partnerProductVariantSeller;
        this.searchService = searchService;
    }

    @Override
    public List<RDFilterAttribute> findAll() {
        return filterAttributeRepository.findAll();
    }

    @Override
    public Optional<RDFilterAttribute> findById(Long id) {
        return filterAttributeRepository.findById(id);
    }

    @Override
    public List<RDFilterDataResponseDto> findAllByURL(String url, String search) {
        String partnerName = headerService.getPartner();
        if (CommonUtils.isValidString(url) && search == null) {
            Optional<RDMenuBuilder> menuBuilder = menuBuilderRepository.findFirstByUrlAndPartner(url, partnerName);
            if (menuBuilder.isPresent()) {
                Long originalCategoryId = menuBuilder.get().getCategoryId();
                List<RDCategory> categories = categoryService.findAllChildrenByParentId(originalCategoryId);
                List<Long> originalCategoryIds = new ArrayList<>();
                originalCategoryIds.add(originalCategoryId);
                if (categories != null && !categories.isEmpty()) {
                    categories.forEach(category -> {
                        originalCategoryIds.add(category.getId());
                    });
                }
                List<RDFilterAttributePropertyDto> attributePropertyMapping = partnerProductVariantSeller.findByCategoryIdInAndPartner(originalCategoryIds, partnerName);
                return findAllByCategoryIdAndPartner(attributePropertyMapping);

            }
        } else {
            if (!search.isEmpty()) {
                String searchingPattern = "%" + search + "%";
                List<RDFilterAttributePropertyDto> attributePropertyMapping = searchService.searchFilters(searchingPattern);
                return findAllByCategoryIdAndPartner(attributePropertyMapping);
            }

            throw new RDBaseException("Search Field is Empty", HttpStatus.BAD_REQUEST.value());
        }
        return List.of();
    }

    private List<RDFilterDataResponseDto> findAllByCategoryIdAndPartner(List<RDFilterAttributePropertyDto> attributeProperties) {
        if (attributeProperties != null && !attributeProperties.isEmpty()) {
            List<RDFilterDataResponseDto> filterDataResponseDtoList = new ArrayList<>();
            Map<Long, String> colorHashMap = new HashMap<>();
            Map<Long, String> sizeHashMap = new HashMap<>();
            Set<RDGender> genderSet = new HashSet<>();
            Integer minPrice = attributeProperties.getFirst().getPrice().intValue();
            Integer maxPrice = attributeProperties.getLast().getPrice().intValue();
            int colorFlag = 0;
            int sizeFlag = 0;
            for (RDFilterAttributePropertyDto filterAttributePropertyDto : attributeProperties) {
                if (filterAttributePropertyDto.getColorId() != null) {
                    colorHashMap.put(filterAttributePropertyDto.getColorId(), filterAttributePropertyDto.getColorName());
                    colorFlag = 1;
                }
                if (filterAttributePropertyDto.getSizeId() != null) {
                    sizeHashMap.put(filterAttributePropertyDto.getSizeId(), filterAttributePropertyDto.getSizeName());
                    sizeFlag = 1;
                }
                if (filterAttributePropertyDto.getGender() != null) {
                    genderSet.add(filterAttributePropertyDto.getGender());
                }
            }
            //Setting price range
            RDFilterDataResponseDto filterDataResponseDto = new RDFilterDataResponseDto();
            filterDataResponseDto.setType("PRICE_RANGE");
            filterDataResponseDto.setInputType("Range");
            filterDataResponseDto.setDisplayName("Price Range");
            List<RDFilterValueDto> filterValueDtoList = new ArrayList<>();
            RDFilterValueDto filterValueDto = new RDFilterValueDto();
            filterValueDto.setId(1L);
            filterValueDto.setName(minPrice.toString());
            filterValueDtoList.add(filterValueDto);
            filterValueDto = new RDFilterValueDto();
            filterValueDto.setId(2L);
            filterValueDto.setName(maxPrice.toString());
            filterValueDtoList.add(filterValueDto);
            filterDataResponseDto.setValues(filterValueDtoList);
            filterDataResponseDtoList.add(filterDataResponseDto);

            //price_range setting done

            //gender setting
            filterDataResponseDto = new RDFilterDataResponseDto();
            filterDataResponseDto.setType("GENDER");
            filterDataResponseDto.setInputType("Checkbox");
            filterDataResponseDto.setDisplayName("Gender");
            filterValueDtoList = new ArrayList<>();
            for (RDGender gender : genderSet) {
                filterValueDto = new RDFilterValueDto();
                filterValueDto.setId((long) gender.ordinal());
                filterValueDto.setName(gender.name());
                filterValueDtoList.add(filterValueDto);
            }
            filterDataResponseDto.setValues(filterValueDtoList);
            filterDataResponseDtoList.add(filterDataResponseDto);

            //gender end

            //color setting
            if (colorFlag == 1) {
                filterDataResponseDto = new RDFilterDataResponseDto();
                filterDataResponseDto.setType("COLOR");
                filterDataResponseDto.setInputType("Checkbox");
                filterDataResponseDto.setDisplayName("Color");
                List<RDFilterValueDto> filterValueDtoListOfColor = new ArrayList<>();
                colorHashMap.forEach((id, name) -> {
                    RDFilterValueDto filterValue = new RDFilterValueDto();
                    filterValue.setId(id);
                    filterValue.setName(name);
                    filterValueDtoListOfColor.add(filterValue);
                });
                filterDataResponseDto.setValues(filterValueDtoListOfColor);
                filterDataResponseDtoList.add(filterDataResponseDto);
            }
            //color setting end

            //size setting
            if (sizeFlag == 1) {
                filterDataResponseDto = new RDFilterDataResponseDto();
                filterDataResponseDto.setType("SIZE");
                filterDataResponseDto.setInputType("Checkbox");
                filterDataResponseDto.setDisplayName("Size");
                List<RDFilterValueDto> filterValueDtoListOfSize = new ArrayList<>();
                sizeHashMap.forEach((id, name) -> {
                    RDFilterValueDto filterValue = new RDFilterValueDto();
                    filterValue.setId(id);
                    filterValue.setName(name);
                    filterValueDtoListOfSize.add(filterValue);
                });
                filterDataResponseDto.setValues(filterValueDtoListOfSize);
                filterDataResponseDtoList.add(filterDataResponseDto);
            }
            //size setting end
            return filterDataResponseDtoList;
        }

        return List.of();
    }

    private List<RDFilterValueDto> addGender() {
        Map<Integer, String> genderMapList = new HashMap<>();
        genderMapList.put(1, "MALE");
        genderMapList.put(2, "FEMALE");
        genderMapList.put(3, "UNISEX");
        List<RDFilterValueDto> filterValueDtoList = new ArrayList<>();
        genderMapList.forEach((id, gender) -> {
            RDFilterValueDto filterValueDto = new RDFilterValueDto();
            filterValueDto.setId(id.longValue());
            filterValueDto.setName(gender);
            filterValueDtoList.add(filterValueDto);
        });
        return filterValueDtoList;
    }
}
