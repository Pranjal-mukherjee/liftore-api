package com.liftore.apis.repository;

import com.liftore.apis.dto.seller.RDSellerDetailsResponseDto;
import com.liftore.apis.entity.RDProductSeller;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RDProductSellerRepository extends JpaRepository<RDProductSeller,Long> {
    RDProductSeller findByProductIdAndSellerId(Long productId,Long sellerID);
    RDProductSeller findBySkuAndSellerId(String sku, Long sellerId);

    @Query("from RDProductSeller ps where ps.sku =:skuCode and ps.sellerId =:sellerId")
    List<RDProductSeller> findAllBySkuAndSellerId(String skuCode, Long sellerId);

    RDProductSeller findByProductIdAndVariantId(Long productId, Long variantId);

    @Query("select ps from RDProductSeller ps JOIN RDProductVariant pv on ps.variantId = pv.id where ps.sellerId =:sellerId and pv.title like CONCAT('%', :searchString, '%')")
    Page<RDProductSeller> findAllBySellerIdAndSearchString(Long sellerId,String searchString, Pageable pageable);

    @Query("SELECT productId FROM RDProductSeller WHERE productId IN(:productIds) ORDER BY price ASC")
    List<Long> sortProductIdsByPriceAsc(List<Long> productIds);
    @Query("select ps.price from RDProductSeller ps where ps.sellerId =:sellerId and ps.variantId =:variantId")
    Double findBySellerIdAndVariantId(Long sellerId, Long variantId);

    @Query("select sum(ps.quantity) from RDProductSeller ps where ps.productId =:productId")
    Long findByProductId(Long productId);
    @Query("select ps.quantity from RDProductSeller ps where ps.variantId =:variantId")
    Long findByVariantId(Long variantId);
}
