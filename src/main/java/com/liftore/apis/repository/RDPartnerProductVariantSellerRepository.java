package com.liftore.apis.repository;

import com.liftore.apis.dto.filter.RDFilterAttributePropertyDto;
import com.liftore.apis.entity.RDPartnerProductVariantSeller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RDPartnerProductVariantSellerRepository extends JpaRepository<RDPartnerProductVariantSeller, Long> {
    @Query(value = "select ppvs.* from rdes_partner_product_variant_seller ppvs " +
            "JOIN rdes_product p on ppvs.product_id = p.id " +
            "JOIN rdes_partner_product pp on p.id = pp.product_id " +
            "where ppvs.partner =:partner and pp.partner =:partner and p.product_code =:productCode and p.visibility = true", nativeQuery = true)
    List<RDPartnerProductVariantSeller> findByProductCodeAndPartner(UUID productCode, String partner);

    @Query("SELECT DISTINCT ppvs FROM RDPartnerProductVariantSeller ppvs " +
            "WHERE ppvs.productId = :productId " +
            "AND ppvs.variantId = :productVariantId " +
            "AND ppvs.partner = :partner")
    RDPartnerProductVariantSeller findFirstByProductIdAndVariantIdAndPartner(Long productId, Long productVariantId, String partner);

    @Query(value = "select ppvs.* from rdes_partner_product_variant_seller ppvs " +
            "JOIN rdes_product p on ppvs.product_id = p.id " +
            "JOIN rdes_partner_product pp on p.id = pp.product_id " +
            "where ppvs.partner =:partner and pp.partner =:partner and p.visibility = true and ppvs.variant_id IN (:variantIds)", nativeQuery = true)
    List<RDPartnerProductVariantSeller> findAllByPartnerAndVariantIds(String partner, List<Long> variantIds);

    @Query(value = "SELECT uc.id, uc.quantity, ppvs.product_id, ppvs.variant_id, ppvs.price, p.product_code, p.return_available, p.exchange_available, ppvs.seller_price_amount , ppvs.seller_id " +
            "FROM rdes_partner_product_variant_seller ppvs " +
            "Join rdes_product p on ppvs.product_id=p.id " +
            "JOIN rdes_user_cart uc ON ppvs.product_id = uc.product_id " +
            "AND ppvs.variant_id = uc.variant_id AND ppvs.partner = uc.partner " +
            "WHERE uc.user_id = :userId AND ppvs.partner = :partner and uc.status ='IN_CART'",
            nativeQuery = true)
    List<Object[]> findAllUserCartProductByUserAndPartner(Long userId, String partner);

    RDPartnerProductVariantSeller findByProductIdAndVariantIdAndPartnerAndSellerId(Long productId, Long productVariantId, String partner, long sellerId);

    List<RDPartnerProductVariantSeller> findByProductIdAndPartner(Long productId, String partnerName);

    @Query(value = "SELECT new com.liftore.apis.dto.filter.RDFilterAttributePropertyDto( ppvs.attributeColorId, ppvs.attributeColorName,ppvs.attributeSizeId, ppvs.attributeSizeName, ppvs.price , ppvs.gender) " +
            "FROM RDPartnerProductVariantSeller ppvs where ppvs.partner= :partnerName and ppvs.originalCategoryId IN :originalCategoryIds" +
            " ORDER BY ppvs.price ")
    List<RDFilterAttributePropertyDto> findByCategoryIdInAndPartner(List<Long> originalCategoryIds, String partnerName);

    @Query(value = "SELECT new com.liftore.apis.dto.filter.RDFilterAttributePropertyDto( ppvs.attributeColorId, ppvs.attributeColorName,ppvs.attributeSizeId, ppvs.attributeSizeName, ppvs.price , ppvs.gender) " +
            "FROM RDPartnerProductVariantSeller ppvs where ppvs.partner= :partnerName and ppvs.searchKeyword like :searchingPattern" +
            " ORDER BY ppvs.price ")
    List<RDFilterAttributePropertyDto> findBySearchKeyAndPartner(String searchingPattern, String partnerName);

    @Query("SELECT ppvs FROM RDPartnerProductVariantSeller ppvs " +
            "WHERE ppvs.productId = :productId " +
            "AND ppvs.variantId = :variantId " +
            "AND ppvs.sellerId = :sellerId")
    Optional<RDPartnerProductVariantSeller> findByProductIdAndVariantIdAndSellerId(Long productId, Long variantId, Long sellerId);

    List<RDPartnerProductVariantSeller> findAllByProductIdAndVariantIdAndSellerId(long productId, Long variantId, Long sellerId);
    @Query(value = "SELECT new com.liftore.apis.dto.filter.RDFilterAttributePropertyDto( ppvs.attributeColorId, ppvs.attributeColorName,ppvs.attributeSizeId, ppvs.attributeSizeName, ppvs.price , ppvs.gender) " +
            "FROM RDPartnerProductVariantSeller ppvs where ppvs.partner= :partner and ppvs.productId = :productId" +
            " ORDER BY ppvs.price ")
    List<RDFilterAttributePropertyDto> findAllByProductIdAndPartner(Long productId, String partner);

    @Query("SELECT productId from RDPartnerProductVariantSeller where productId IN (:productIds) and partner =:partnerName")
    List<Long> sortProductIdsByPartnerAndPriceAsc(String partnerName, List<Long> productIds);
     @Query("SELECT variantId from RDPartnerProductVariantSeller where productId =:productId and attributeColorId in (:colorProps) and attributeSizeId in (:sizeProps) order by price")
    List<Long> findByProductIdAndAttributes(Long productId, List<Long> colorProps, List<Long> sizeProps);
    @Query("SELECT variantId from RDPartnerProductVariantSeller where productId =:productId  and attributeSizeId in (:sizeProps) order by price")
    List<Long> findByProductIdAndSizeAttributes(Long productId, List<Long> sizeProps);
    @Query("SELECT variantId from RDPartnerProductVariantSeller where productId =:productId and attributeColorId in (:colorProps) order by price")
    List<Long> findByProductIdAndColorAttributes(Long productId, List<Long> colorProps);
    @Modifying
    @Query("update RDPartnerProductVariantSeller ppvs set ppvs.originalCategoryId = :categoryId where ppvs.productId =:productId")
    void updateMainCategoryForProduct(Long productId, Long categoryId);

    List<RDPartnerProductVariantSeller> findAllByVariantId(Long variantId);

    @Modifying
    @Query("delete from RDPartnerProductVariantSeller ppvs where ppvs.variantId =:variantId")
    void deleteAllByVariantId(Long variantId);

    @Query(value = "SELECT new com.liftore.apis.dto.filter.RDFilterAttributePropertyDto( ppvs.attributeColorId, ppvs.attributeColorName,ppvs.attributeSizeId, ppvs.attributeSizeName, ppvs.price , ppvs.gender) " +
            "FROM RDPartnerProductVariantSeller ppvs where  ppvs.productId = :productId" +
            " ORDER BY ppvs.price ")
    List<RDFilterAttributePropertyDto> findAllByProductId(Long productId);
}