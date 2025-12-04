package com.liftore.apis.repository;

import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.entity.RDProductVariantSpecification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RDProductVariantSpecificationRepository extends JpaRepository<RDProductVariantSpecification,Long> {
    @Query(value = "SELECT ps.* from rdes_product_variant_specification ps where ps.variant_id =:variantId and ps.variant_key =:variantKey;",nativeQuery = true)
    Optional<RDProductVariantSpecification> findByVariantKeyAndVariantId(String variantKey, Long variantId);

    @Modifying
    @Query("delete from RDProductVariantSpecification pvs where pvs.productVariant.id =:variantId ")
    void deleteAllByProductVariant(Long variantId);
}
