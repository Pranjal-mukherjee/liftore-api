package com.liftore.apis.repository;

import com.liftore.apis.dto.category.RDCategoryBasicDataDto;
import com.liftore.apis.entity.RDPartnerProduct;
import com.liftore.apis.entity.RDUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RDPartnerProductRepository extends JpaRepository<RDPartnerProduct, Long> {

    Page<RDPartnerProduct> findByShowInTrendingTrueAndPartner(String partnerName, Pageable pageable);

    Page<RDPartnerProduct> findByShowInPopularTrueAndPartner(String partnerName, Pageable pageable);

    Page<RDPartnerProduct> findByShowInLatestTrueAndPartnerOrderByIdDesc(String partnerName, Pageable pageable);

    Page<RDPartnerProduct> findByPartner(String partnerName, Pageable pageable);

    Page<RDPartnerProduct> findByShowInRecommendedTrueAndPartner(String partnerName, Pageable pageable);

    @Query("select pp from RDPartnerProduct pp JOIN RDProduct p " +
            "on pp.productId = p.id JOIN p.categories pc where pp.partner = :partner " +
            "and pc.id =:categoryId")
    Page<RDPartnerProduct> findByCategoriesIdAndPartner(Long categoryId, String partner, Pageable pageable);

    RDPartnerProduct findByProductIdAndPartner(Long productId, String partner);

    @Query("Select uw.id,pp FROM RDPartnerProduct pp JOIN RDUserWishlist uw ON pp.productId = uw.productId WHERE uw.user = :user AND pp.partner = :partner and pp.visibility = true ORDER BY uw.id DESC")
    List<Object[]> findAllByUserWishlistMap(RDUser user, String partner, Pageable pageable);

    @Query("Select count(uw.id) FROM RDPartnerProduct pp JOIN RDUserWishlist uw ON pp.productId = uw.productId WHERE uw.user = :user AND pp.partner = :partner and pp.visibility = true ORDER BY uw.id DESC")
    Long countByUserWishlistMap(RDUser user, String partner);

    @Query("SELECT pp FROM RDPartnerProduct pp JOIN RDProduct p " +
            "ON pp.productId = p.id " +
            "WHERE pp.partner = :partner " +
            "AND p.mainCategory.id = :categoryId AND pp.visibility = true AND pp.productId <> :productId")
    Page<RDPartnerProduct> findByShowInRecommendedTrueAndPartnerAndCategoryIdExcludeProductId(String partner, Pageable pageable, Long categoryId, Long productId);

    List<RDPartnerProduct> findByProductId(Long productId);

    List<RDPartnerProduct> findAllByProductId(Long key);

    Page<RDPartnerProduct> findAllByPartner(String partnerName, Pageable pageable);

    @Query(value = "SELECT pp.productId from RDPartnerProduct pp where pp.partner = :partner")
    List<Long> findAllProductIdByPartner(String partner);

    long countByPartner(String partnerName);

    Page<RDPartnerProduct> findAllByPartnerOrderByLowestMRPAsc(String partnerName, Pageable pageable);
    Page<RDPartnerProduct> findAllByPartnerAndProductIdIn(String partner, List<Long> productIds, Pageable pageable);

}
