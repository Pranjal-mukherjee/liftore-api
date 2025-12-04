package com.liftore.apis.dao;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.entity.RDSeller;
import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.dashboard.dashboarddata.dto.RDSellerDataListDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Repository
public class RDSellerDao {
    private static Logger logger = LoggerFactory.getLogger(RDSellerDao.class);

    @PersistenceContext
    private EntityManager entityManager;

    public Page<RDSellerDataListDto> findSellerOrdersByFilter(HttpServletRequest request, RDSeller seller, List<RDProductStatus> allOrdersStatus) {
        try {
            // Extract query parameters
            Integer pageNo = CommonUtils.getInteger(request.getParameter("pageNo"));
            Integer size = CommonUtils.getInteger(request.getParameter("size"));
            String fromDateString = request.getParameter("fromDate");
            String toDateString = request.getParameter("toDate");
            String search = request.getParameter("search");
            Pageable pageable = CommonUtils.getPageable(pageNo, size, 25, "id", "desc");
            pageNo = pageable.getPageNumber();
            size = pageable.getPageSize();
            // Base query
            StringBuilder queryString = new StringBuilder("SELECT new com.liftore.apis.dashboard.dashboarddata.dto.RDSellerDataListDto(" +
                    "si.orderShipment.order.orderId, " +
                    "si.orderShipment.shipmentId, " +
                    "si.orderShipment.order.shipTo, " +
                    "si.orderShipment.order.shipmentState, " +
                    "si.quantity, " +
                    "si.orderShipment.order.createdAt, " +
                    "si.price, " +
                    "si.totalPrice, " +
                    "si.shipmentItemStatus, " +
                    "pv," +
                    "ps.sku) " +
                    "FROM RDOrderShipmentItem si LEFT JOIN RDProductVariant pv on si.variantId=pv.id JOIN RDProductSeller ps on pv.id = ps.variantId WHERE 1=1 AND si.orderShipment.seller = :seller AND si.shipmentItemStatus IN (:allOrdersStatus) ");

            // Dynamically append filters
            applyFilter(fromDateString, queryString, toDateString, search);

            // Create the main query
            TypedQuery<RDSellerDataListDto> query = entityManager.createQuery(queryString.toString(), RDSellerDataListDto.class);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            setParams(seller, allOrdersStatus, query, fromDateString, formatter, toDateString, search);

            // Apply pagination
            query.setFirstResult(pageNo * size);
            query.setMaxResults(size);

            // Fetch results
            List<RDSellerDataListDto> results = query.getResultList();

            // Total count query (with the same filters as the main query)
            StringBuilder countQueryString = new StringBuilder("SELECT count(si) FROM RDOrderShipmentItem si " +
                    "WHERE 1=1 AND si.orderShipment.seller = :seller AND si.shipmentItemStatus IN (:allOrdersStatus) ");

            // Dynamically append filters to the count query
            applyFilter(fromDateString, countQueryString, toDateString, search);

            // Create the count query
            TypedQuery<Long> countQuery = entityManager.createQuery(countQueryString.toString(), Long.class);
            setCountParams(seller, allOrdersStatus, countQuery, fromDateString, formatter, toDateString, search);

            // Get the total count
            Long total = countQuery.getSingleResult();

            // Return as Page
            return new PageImpl<>(results, pageable, total);

        } catch (Exception e) {
            logger.error("Error fetching seller orders: ", e);
            return Page.empty();
        }
    }

    private static void setCountParams(RDSeller seller, List<RDProductStatus> allOrdersStatus, TypedQuery<Long> countQuery, String fromDateString, DateTimeFormatter formatter, String toDateString, String search) {
        countQuery.setParameter("seller", seller);
        countQuery.setParameter("allOrdersStatus", allOrdersStatus);
        if (fromDateString != null && !fromDateString.isEmpty()) {
            LocalDate fromDate = LocalDate.parse(fromDateString, formatter);
            Instant fromDateStart = fromDate.atStartOfDay(ZoneOffset.UTC).toInstant();
            countQuery.setParameter("fromDate", fromDateStart);
        }

        if (toDateString != null && !toDateString.isEmpty()) {
            LocalDate toDate = LocalDate.parse(toDateString, formatter);
            Instant toDateEnd = toDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
            countQuery.setParameter("toDate", toDateEnd);
        }
        if (search != null && !search.isEmpty()) {
            countQuery.setParameter("search", "%" + search + "%");
        }
    }

    private static void setParams(RDSeller seller, List<RDProductStatus> allOrdersStatus, TypedQuery<RDSellerDataListDto> query, String fromDateString, DateTimeFormatter formatter, String toDateString, String search) {
        query.setParameter("seller", seller);
        query.setParameter("allOrdersStatus", allOrdersStatus);
        if (fromDateString != null && !fromDateString.isEmpty()) {
            LocalDate fromDate = LocalDate.parse(fromDateString, formatter);
            Instant fromDateStart = fromDate.atStartOfDay(ZoneOffset.UTC).toInstant();
            query.setParameter("fromDate", fromDateStart);
        }

        if (toDateString != null && !toDateString.isEmpty()) {
            LocalDate toDate = LocalDate.parse(toDateString, formatter);
            Instant toDateEnd = toDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
            query.setParameter("toDate", toDateEnd);
        }
        if (search != null && !search.isEmpty()) {
            query.setParameter("search", "%" + search + "%");
        }
    }

    private static void applyFilter(String fromDateString, StringBuilder countQueryString, String toDateString, String search) {
        if (fromDateString != null && !fromDateString.isEmpty()) {
            countQueryString.append(" AND si.orderShipment.order.createdAt >= :fromDate");
        }
        if (toDateString != null && !toDateString.isEmpty()) {
            countQueryString.append(" AND si.orderShipment.order.createdAt <= :toDate");
        }
        if (search != null && !search.isEmpty()) {
            countQueryString.append(" AND (si.orderShipment.order.shipTo LIKE :search OR " +
                    "si.orderShipment.shipmentId LIKE :search OR si.orderShipment.order.orderId LIKE :search)");
        }
    }
}
