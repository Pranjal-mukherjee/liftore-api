package com.liftore.apis.repository;

import com.liftore.apis.entity.RDMenuBuilder;
import com.liftore.apis.enums.RDMenuType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RDMenuBuilderRepository extends JpaRepository<RDMenuBuilder, Long> {
    @Query("from RDMenuBuilder mb where mb.menuType= :menuType and mb.visibility = true and mb.partner = :partner")
    List<RDMenuBuilder> findAllByMenuTypeAndPartner(RDMenuType menuType, String partner);

    Optional<RDMenuBuilder> findByUrlAndMenuTypeAndPartner(String url, RDMenuType menuType, String partner);

    List<RDMenuBuilder> findAllByPartner(String partnerHeader);
    @Query("from RDMenuBuilder mb where mb.menuType= :menuType and mb.visibility = true and mb.partner = :partner and mb.parentId is NULL")
    List<RDMenuBuilder> findAllParentByMenuTypeAndPartner(RDMenuType menuType, String partner);

    Optional<RDMenuBuilder> findByIdAndPartner(Long id, String partner);

    List<RDMenuBuilder> findByParentIdAndPartner(Long id, String partner);

    List<RDMenuBuilder> findByCategoryIdAndPartner(Long categoryId, String partner);

    Optional<RDMenuBuilder> findFirstByUrlAndPartner(String url, String partner);

    RDMenuBuilder findByUrlAndPartner(String url, String partnerName);

    List<RDMenuBuilder> findAllByUrlAndPartner(String url, String partnerName);

    Optional<RDMenuBuilder> findByCategoryIdAndMenuTypeAndPartner(Long categoryId, RDMenuType menuType, String partner);

    List<RDMenuBuilder> findByParentIdAndPartnerAndMenuType(Long parentId, String partner, RDMenuType menuType);

    @Modifying
    @Query(value = "DELETE FROM rdes_menu_builder mb where mb.category_id IN(:existingCategoryIds) and mb.partner =:partnerName;", nativeQuery = true)
    void removeByOriginalCategories(List<Long> existingCategoryIds, String partnerName);
}