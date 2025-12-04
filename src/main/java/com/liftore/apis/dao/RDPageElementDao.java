package com.liftore.apis.dao;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDPageElement;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.enums.RDSection;
import com.liftore.apis.enums.RDTheme;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class RDPageElementDao {

    @PersistenceContext
    private EntityManager entityManager;

    public List<RDPageElement> findAllByFilter(Integer pageNo, Integer size, RDTheme theme, RDPage page,
                                               RDSection section, String partnerName) {


        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<RDPageElement> cq = cb.createQuery(RDPageElement.class);
        Root<RDPageElement> root = cq.from(RDPageElement.class);

        List<Predicate> predicates = new ArrayList<>();

        predicates.add(cb.equal(root.get("partner"), partnerName));

        if (theme != null) {
            predicates.add(cb.equal(root.get("theme"), theme));
        }

        if (page != null) {
            predicates.add(cb.equal(root.get("page"), page));
        }

        if (section != null) {
            predicates.add(cb.equal(root.get("section"), section));
        }

        cq.where(predicates.toArray(new Predicate[0]));

        TypedQuery<RDPageElement> query = entityManager.createQuery(cq);

        // Apply pagination
        if (pageNo != null && size != null) {
            int firstResult = pageNo !=0 ? (pageNo - 1) * size :0;
            query.setFirstResult(firstResult);
            query.setMaxResults(size);
        }

        return query.getResultList();
    }
}
