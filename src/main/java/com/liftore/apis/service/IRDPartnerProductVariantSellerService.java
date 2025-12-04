package com.liftore.apis.service;

import com.liftore.apis.entity.RDPartnerProductVariantSeller;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.entity.RDUserCart;

import java.util.List;

public interface IRDPartnerProductVariantSellerService {

    List<RDPartnerProductVariantSeller> saveAll(List<RDPartnerProductVariantSeller> productVariantSellers);

    RDPartnerProductVariantSeller findByProductIdAndVariantIdAndPartner(Long productId, Long productVariantId, String partner);

    List<RDPartnerProductVariantSeller> findAllByPartnerAndVariantIds(String partner, List<Long> variantIds);

    List<Object[]> findAllUserCartProductByUserAndPartner(RDUser user, String partner);

    RDPartnerProductVariantSeller save(RDPartnerProductVariantSeller rdPartnerProductVariantSeller);

    RDPartnerProductVariantSeller findByProductIdAndVariantIdAndPartnerAndSellerId(Long id, Long id1, String partner, long sellerId);

    List<RDPartnerProductVariantSeller> findByProductIdAndPartner(Long productId, String partnerName);

    void delete(RDPartnerProductVariantSeller partnerProductVariantSeller);

    List<Long> sortProductIdsByPartnerAndPriceAsc(String partnerName, List<Long> productIds);
}