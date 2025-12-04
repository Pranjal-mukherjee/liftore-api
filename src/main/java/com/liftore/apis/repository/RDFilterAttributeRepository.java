package com.liftore.apis.repository;


import com.liftore.apis.entity.RDFilterAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RDFilterAttributeRepository extends JpaRepository<RDFilterAttribute, Long> {
    @Query(value = "SELECT * from rdes_filter_attribute where id IN " +
            "(SELECT cfa.filter_id FROM rdes_category_filter_attribute_mapping AS " +
            "cfa INNER JOIN rdes_category AS rc ON cfa.category_id = rc.id INNER JOIN " +
            "rdes_partner_category AS rpc ON  " +
            "rc.id = rpc.original_category_id INNER JOIN  " +
            "rdes_menu_builder AS rmb ON rmb.category_id = rpc.id where " +
            "rmb.url = :url AND rmb.partner = :partner)", nativeQuery = true)
    List<RDFilterAttribute> findAllFilterAttributeByUrl(String url, String partner);

    Optional<RDFilterAttribute> findByName(String upperCase);

    @Query(value = "SELECT rc.filters from RDCategory rc where rc.id IN " +
    "(SELECT rp.mainCategory.id FROM RDProduct rp INNER JOIN RDPartnerProductVariantSeller ppvs ON "
    + "rp.id = ppvs.productId WHERE ppvs.searchKeyword = :search AND ppvs.partner = :partnerName)")
    List<RDFilterAttribute> findBySearchKeyWordAndPartner(String search, String partnerName);
}
