package com.liftore.apis.repository;

import com.liftore.apis.dto.category.RDCategoryBasicDataDto;
import com.liftore.apis.entity.RDCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RDCategoryRepository extends JpaRepository<RDCategory, Long> {


    @Query("from RDCategory c where c.parentId is null and c.visibility =true order by c.sortingOrder asc")
    List<RDCategory> findAllByParentIdIsNull();

    @Query(nativeQuery = true, value = "select c.* from rdes_category c where c.visibility =true and c.parent_id = :parentId order by c.sorting_order asc limit 0, :limit")
    List<RDCategory> findAllByParentIdLimit(Long parentId, int limit);

    List<RDCategory> findAllByVisibility(boolean isVisible);

    @Query("select new com.liftore.apis.dto.category.RDCategoryBasicDataDto(c.id,c.hierarchy,c.url) from RDCategory c where c.visibility = true")
    List<RDCategoryBasicDataDto>  findAllBasicInfo();

    Optional<RDCategory> findByName(String name);

    Optional<RDCategory> findByUrl(String url);

    @Query("from RDCategory c where c.visibility =true and c.parentId = :parentId")
    List<RDCategory> findAllChildrenByParentId(Long parentId);

    @Query(nativeQuery = true,
            value = "select main_category from (select distinct(p.main_category) as main_category from rdes_product p " +
                    "join rdes_product_seller ps on p.id = ps.product_id " +
                    "where ps.seller_id in(:sellerIds)) as distinct_categories " +
                    "order by main_category " +
                    "limit :#{#pageable.pageSize} offset :#{#pageable.offset}",
            countQuery = "select count(distinct p.main_category) from rdes_product p " +
                    "join rdes_product_seller ps on p.id = ps.product_id " +
                    "where ps.seller_id in(:sellerIds)")
    Page<Long> findAllCategoriesBySellers(List<Long> sellerIds, Pageable pageable);

    @Query(nativeQuery = true,
            value = "select distinct p.main_category " +
                    "from rdes_product p " +
                    "join rdes_product_seller ps on p.id = ps.product_id " +
                    "where ps.seller_id in(:sellerIds) ")
    List<Long> findAllCategoriesBySellers(List<Long> sellerIds);

    List<RDCategory> findByIdIn(List<Long> categoryIds);

    Page<RDCategory> findAllByIsLastChild(boolean isLastChild, Pageable pageable);

    @Query(value = "select p.categoryIds from RDPartner p where p.partner=:partner" )
    List<Long> findAllByPartner(String partner);

}