package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDPartnerProductVariantSeller;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.repository.RDPartnerProductVariantSellerRepository;
import com.liftore.apis.service.IRDPartnerProductVariantSellerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RDPartnerProductVariantSellerService implements IRDPartnerProductVariantSellerService {
    private final RDPartnerProductVariantSellerRepository partnerProductVariantSellerRepository;
    private final RDHeaderService headerService;

    public RDPartnerProductVariantSellerService(RDPartnerProductVariantSellerRepository partnerProductVariantSellerRepository, RDHeaderService headerService) {
        this.partnerProductVariantSellerRepository = partnerProductVariantSellerRepository;
        this.headerService = headerService;
    }


    @Override
    public List<RDPartnerProductVariantSeller> saveAll(List<RDPartnerProductVariantSeller> productVariantSellers) {
        return partnerProductVariantSellerRepository.saveAll(productVariantSellers);
    }

    @Override
    public RDPartnerProductVariantSeller findByProductIdAndVariantIdAndPartner(Long productId, Long productVariantId, String partner) {
        return partnerProductVariantSellerRepository.findFirstByProductIdAndVariantIdAndPartner(productId, productVariantId, partner);
    }

    @Override
    public List<RDPartnerProductVariantSeller> findAllByPartnerAndVariantIds(String partner, List<Long> variantIds) {
        if (variantIds != null && !variantIds.isEmpty()) {
            return partnerProductVariantSellerRepository.findAllByPartnerAndVariantIds(headerService.getPartner(), variantIds);
        }
        return List.of();
    }

    @Override
    public List<Object[]> findAllUserCartProductByUserAndPartner(RDUser user, String partner) {
        if (user != null && CommonUtils.isValidString(partner)) {
            return partnerProductVariantSellerRepository.findAllUserCartProductByUserAndPartner(user.getId(), partner);
        }
        return List.of();
    }

    @Override
    public RDPartnerProductVariantSeller save(RDPartnerProductVariantSeller rdPartnerProductVariantSeller) {
        return partnerProductVariantSellerRepository.save(rdPartnerProductVariantSeller);
    }

    @Override
    public RDPartnerProductVariantSeller findByProductIdAndVariantIdAndPartnerAndSellerId(Long productId, Long productVariantId, String partner, long sellerId) {
        return partnerProductVariantSellerRepository.findByProductIdAndVariantIdAndPartnerAndSellerId(productId, productVariantId, partner, sellerId);
    }

    @Override
    public List<RDPartnerProductVariantSeller> findByProductIdAndPartner(Long productId, String partnerName) {
        return partnerProductVariantSellerRepository.findByProductIdAndPartner(productId, partnerName);
    }

    @Override
    public void delete(RDPartnerProductVariantSeller partnerProductVariantSeller) {
        partnerProductVariantSellerRepository.delete(partnerProductVariantSeller);
    }

    @Override
    public List<Long> sortProductIdsByPartnerAndPriceAsc(String partnerName, List<Long> productIds) {
        return partnerProductVariantSellerRepository.sortProductIdsByPartnerAndPriceAsc(partnerName, productIds);
    }
}