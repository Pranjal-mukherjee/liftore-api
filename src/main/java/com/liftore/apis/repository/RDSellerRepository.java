package com.liftore.apis.repository;

import com.liftore.apis.dto.seller.RDSellerBasicDataDto;
import com.liftore.apis.entity.RDProductSeller;
import com.liftore.apis.entity.RDSeller;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RDSellerRepository extends JpaRepository<RDSeller, Long> {
    @Query("select new com.liftore.apis.dto.seller.RDSellerBasicDataDto(s.id,s.firstName,s.lastName) from RDSeller s")
    List<RDSellerBasicDataDto> findAllBasicInfo();

    Optional<RDSeller> findByEmail(String sellerEmail);

    List<RDSeller> findAllByIdIn(List<Long> sellerIds);

    @Query("from RDProductSeller ps where ps.sku =:skuCode and ps.sellerId = :sellerId")
    List<RDProductSeller> findAllBySkuAndSellerId(String skuCode, Long sellerId);

    Page<RDSeller> findAllByFirstNameIsLikeOrLastNameIsLike(String firstName, String lastName, Pageable pageable);
}
