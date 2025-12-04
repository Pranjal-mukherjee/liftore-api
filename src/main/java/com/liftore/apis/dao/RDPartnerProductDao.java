package com.liftore.apis.dao;

import com.liftore.apis.entity.RDPartnerProduct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class RDPartnerProductDao {
    @PersistenceContext
    private EntityManager entityManager;

    public RDPartnerProductDao(EntityManager entityManager) {
        this.entityManager = entityManager;
    }
    public List<RDPartnerProduct> findAllByPartnerAndProductIds(String partnerName, List<Long> productIds) {
        if (productIds.isEmpty()) {
            return Collections.emptyList();
        }

        // Convert List<Long> to a comma-separated string
        String productIdsStr = productIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        StringBuilder sql = new StringBuilder("SELECT pp.* FROM rdes_partner_product pp " +
                "WHERE pp.partner = :partnerName " +
                "AND pp.product_id IN (" + productIdsStr + ") " +
                "ORDER BY FIELD(pp.product_id, " + productIdsStr + ")");

        Query query = entityManager.createNativeQuery(sql.toString(), RDPartnerProduct.class);
        query.setParameter("partnerName", partnerName);

        return query.getResultList();
    }
}

