package com.liftore.apis.service;

import com.liftore.apis.dto.menubilder.RDMenuBuilderRequestDto;
import com.liftore.apis.dto.menubilder.RDMenuBuilderResponseDto;
import com.liftore.apis.entity.RDMenuBuilder;
import com.liftore.apis.enums.RDMenuType;
import org.json.JSONArray;

import java.util.List;
import java.util.Optional;

public interface IRDMenuBuilderService {
    Optional<RDMenuBuilder> findById(Long id);

    List<RDMenuBuilder> findAll();

    RDMenuBuilder save(RDMenuBuilderRequestDto menuDetails);
    RDMenuBuilder save(RDMenuBuilder menuBuilder);

    List<RDMenuBuilderResponseDto> findAllByMenuType(RDMenuType menuType);

    List<RDMenuBuilder> findAllMenuTypeByHierarchy(RDMenuType menuType);

    List<RDMenuBuilder> findAllByCategoryId(Long categoryId);

    RDMenuBuilder update(Long id, RDMenuBuilderRequestDto menuDetails);

    void delete(Long id);
    Optional<RDMenuBuilder> findByUrlAndMenuType(String url, RDMenuType menuType);

    RDMenuBuilder findByUrl(String url);

    RDMenuBuilder findByUrlAndPartner(String url, String partnerName);
    List<RDMenuBuilder> findAllByUrlAndPartner(String url, String partnerName);

    void createBulkMenuBuilder(JSONArray menuBuilderRequest);

    void removeByOriginalCategories(List<Long> existingCategoryIds, String partnerName);
}
