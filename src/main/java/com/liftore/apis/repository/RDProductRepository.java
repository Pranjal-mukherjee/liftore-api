package com.liftore.apis.repository;

import com.liftore.apis.dto.product.RDGoogleProductVariantFeedDto;
import com.liftore.apis.dto.product.RDProductCategoryDto;
import com.liftore.apis.entity.RDProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface RDProductRepository extends JpaRepository<RDProduct, Long> {
    @Query(nativeQuery = true, value = "select distinct(p.id) from rdes_product p join rdes_product_category_mapping pcm on p.id=pcm.product_id where pcm.category_id= :categoryId")
    List<Long> findByCategory(long categoryId);

    @Query("SELECT new com.liftore.apis.dto.product.RDProductCategoryDto(p.id, p.mainCategory.id) " +
            "FROM RDProduct p where p.visibility = true")
    List<RDProductCategoryDto> findAllProductCategories();

    RDProduct findByProductCode(UUID productCode);

    @Query(value = "SELECT p.id, vsm.seller_id " +
            "FROM rdes_product p " +
            "JOIN rdes_product_variant pv ON p.id = pv.product_id " +
            "JOIN rdes_product_seller vsm ON pv.id = vsm.variant_id " +
            "WHERE vsm.seller_id IN (:sellerIds) " +
            "AND p.main_category IN (:categoryIds) " +
            "AND p.visibility = true " +
            "GROUP BY p.id, vsm.seller_id",
            countQuery = "SELECT COUNT(*) " +
                    "FROM (SELECT p.id, vsm.seller_id " +
                    "FROM rdes_product p " +
                    "JOIN rdes_product_variant pv ON p.id = pv.product_id " +
                    "JOIN rdes_product_seller vsm ON pv.id = vsm.variant_id " +
                    "WHERE vsm.seller_id IN (:sellerIds) " +
                    "AND p.main_category IN (:categoryIds) " +
                    "AND p.visibility = true " +
                    "GROUP BY p.id, vsm.seller_id) AS grouped_result",
            nativeQuery = true)
    Page<Object[]> findAllProductsByCategoriesAndSellersNative(@Param("sellerIds") List<Long> sellerIds,
                                                               @Param("categoryIds") List<Long> categoryIds,
                                                               Pageable pageable);

    @Query(value = "SELECT p.id " +
            "FROM rdes_product p " +
            "JOIN rdes_product_variant pv ON p.id = pv.product_id " +
            "JOIN rdes_product_seller vsm ON pv.id = vsm.variant_id " +
            "WHERE vsm.seller_id IN (:sellerIds) " +
            "AND p.main_category IN (:categoryIds) AND p.visibility = true " +
            "GROUP BY p.id",
            nativeQuery = true)
    List<Long> findAllProductsByCategoriesAndSellers(List<Long> sellerIds, List<Long> categoryIds);

    Page<RDProduct> findAllByVisibility(boolean visibility, Pageable pageable);


    @Query("SELECT new com.liftore.apis.dto.product.RDGoogleProductVariantFeedDto (pv,pvs.partner) FROM RDProductVariant pv JOIN RDPartnerProductVariantSeller pvs on pv.id=pvs.variantId")
    List<RDGoogleProductVariantFeedDto> findAllPartnersProducts();

    @Query("select p from RDProduct p JOIN RDPartnerProduct pp on p.id = pp.productId where pp.partner = :partner and p.id = :productId")
    RDProduct findByIdAndPartner(Long productId, String partner);
    @Query("select p.id from RDProduct p")
    List<Long> findAllProductIds();
}