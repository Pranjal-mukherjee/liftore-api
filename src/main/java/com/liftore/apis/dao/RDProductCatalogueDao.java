package com.liftore.apis.dao;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.product.RDProductBasicInfoDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.repository.RDPartnerProductRepository;
import com.liftore.apis.repository.RDProductRepository;
import com.liftore.apis.repository.RDProductSellerRepository;
import com.liftore.apis.repository.RDProductVariantRepository;
import com.liftore.apis.service.IRDProductService;
import jakarta.persistence.*;
import jakarta.servlet.http.HttpServletRequest;
import org.hibernate.collection.spi.PersistentBag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

import static com.liftore.apis.common.CommonUtils.parseToLongList;

@Repository
public class RDProductCatalogueDao {

    private Logger logger = LoggerFactory.getLogger(RDProductCatalogueDao.class);

    @PersistenceContext
    private EntityManager entityManager;
    private final RDProductRepository productRepository;
    private final DataConverter dataConverter;
    private final RDProductVariantRepository productVariantRepository;
    private final RDProductSellerRepository productSellerRepository;
    private final RDPartnerProductRepository partnerProductRepository;
    public RDProductCatalogueDao(RDProductRepository productRepository, DataConverter dataConverter, RDProductVariantRepository productVariantRepository, RDProductSellerRepository productSellerRepository, RDPartnerProductRepository partnerProductRepository) {
        this.productRepository = productRepository;
        this.dataConverter = dataConverter;
        this.productVariantRepository = productVariantRepository;
        this.productSellerRepository = productSellerRepository;
        this.partnerProductRepository = partnerProductRepository;
    }

    public Page<RDProductSeller> findAllProductSellerBySearch(Integer pageNo, Integer pageSize, String searchString, Long sellerId) {
        StringBuilder sql = new StringBuilder("select ps.* " +
                "from rdes_product_seller as ps JOIN" +
                " rdes_product_variant as pv" +
                " on ps.variant_id = pv.id where ps.seller_id =:sellerId");
        List<String> whereClauses = new ArrayList<>();
        if (searchString != null && !searchString.isEmpty()) {
            whereClauses.add("concat(pv.title,' ',ps.sku) like :searchString");
        }
        if (!whereClauses.isEmpty()) {
            sql.append(" AND ").append(String.join(" AND ", whereClauses));
        }
        logger.info("Constructed SQL query: {}", sql);
        Query query = entityManager.createNativeQuery(sql.toString(), RDProductSeller.class);
        query.setParameter("sellerId", sellerId);
        if (searchString != null && !searchString.isEmpty()) {
            query.setParameter("searchString", searchString);
        }

        // Handle pagination
        if (pageNo == null) {
            pageNo = 0;
        } else if (pageNo > 0) {
            pageNo = (pageNo - 1);
        }

        if (pageSize == null || pageSize == 0) {
            pageSize = 25;
        }

        int firstResult = pageNo * pageSize;
        query.setFirstResult(firstResult);
        query.setMaxResults(pageSize);
        logger.info("Pagination applied with firstResult: {}, maxResults: {}", firstResult, pageSize);

        // Fetch the result list
        List<RDProductSeller> results = query.getResultList();
        long totalCount = countTotalProductSellers(pageNo, pageSize, sellerId, searchString);
        Page<RDProductSeller> productSellers = new PageImpl<>(results, CommonUtils.getPageable(pageNo, pageSize), totalCount);
        logger.info("Returning paginated result with {} elements.", productSellers.getTotalElements());
        return productSellers;
    }

    private long countTotalProductSellers(Integer pageNo, Integer pageSize, Long sellerId, String searchString) {
        StringBuilder sql = new StringBuilder("select count(*) " +
                "from rdes_product_seller as ps JOIN" +
                " rdes_product_variant as pv" +
                " on ps.variant_id = pv.id where ps.seller_id =:sellerId");
        List<String> whereClauses = new ArrayList<>();
        if (searchString != null && !searchString.isEmpty()) {
            whereClauses.add("concat(pv.title,' ',ps.sku) like :searchString");
        }
        if (!whereClauses.isEmpty()) {
            sql.append(" AND ").append(String.join(" AND ", whereClauses));
        }
        logger.info("Constructed SQL query: {}", sql);
        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("sellerId", sellerId);
        if (searchString != null && !searchString.isEmpty()) {
            query.setParameter("searchString", searchString);
        }
        // Fetch the result list
        Number countResult = 0;  // Default value to avoid uninitialized issues
        try {
            countResult = (Number) query.getSingleResult();
        } catch (NoResultException e) {
            logger.warn("No result found for the query. Defaulting to 0.");
        }
        int totalCount = countResult != null ? countResult.intValue() : 0;
        logger.info("Query executed successfully. Retrieved {} products.", totalCount);
        return totalCount;
    }

    public Page<RDProductBasicInfoDto> findAllProductByCategoryAndFilter(
            HttpServletRequest request, Long categoryId, String partner,
            Integer pageNo, Integer pageSize, String sortBy) {

        // Log input parameters
        logger.info("Finding products with partner: {}, pageNo: {}, pageSize: {}, sortBy: {}",
                partner, pageNo, pageSize, sortBy);

        String colors = request.getParameter("color");
        String sizes = request.getParameter("size");
        String prices = request.getParameter("price_range");

        List<Long> colorIds = new ArrayList<>();
        List<Long> sizeIds = new ArrayList<>();
        List<String> whereClauses = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT \n" +
                        "        ppvs.product_id, \n" +
                        "        ppvs.variant_id, \n" +
                        "        ppvs.price,\n" +
                        "ps.quantity,\n" +
                        "        ROW_NUMBER() OVER (PARTITION BY ppvs.product_id ORDER BY ppvs.price, ppvs.variant_id) AS rn\n" +
                        "    FROM rdes_partner_product_variant_seller ppvs JOIN rdes_product_seller ps on ppvs.product_id = ps.product_id WHERE ppvs.product_id IN (\n" +
                        "                            select pp.product_id from rdes_partner_product pp JOIN rdes_product_category_mapping pc on\n" +
                        "   pp.product_id = pc.product_id where pc.category_id =:categoryId)\n" +
                        "                         and partner = :partner"
        );

        // Handle colors filter
        if (colors != null && !colors.isEmpty()) {
            colorIds.addAll(parseToLongList(colors));
            whereClauses.add("ppvs.attribute_color_id IN(:colorIds)");
            logger.debug("Color filter applied with values: {}", colors);
        }

        // Handle sizes filter
        if (sizes != null && !sizes.isEmpty()) {
            sizeIds.addAll(parseToLongList(sizes));
            whereClauses.add("ppvs.attribute_size_id IN(:sizeIds)");
            logger.debug("Size filter applied with values: {}", sizes);
        }

        // Handle price range filter
        if (prices != null && !prices.isEmpty()) {
            String[] priceArray = prices.split("_");
            if (priceArray.length == 2) {
                Integer minPrice = parseToInt(priceArray[0]);
                Integer maxPrice = parseToInt(priceArray[1]);
                if (minPrice != null && maxPrice != null) {
                    whereClauses.add("ppvs.price BETWEEN :minPrice AND :maxPrice");
                    logger.debug("Price filter applied with minPrice: {}, maxPrice: {}", minPrice, maxPrice);
                }
            }
        }

        // Add dynamic where clauses to the SQL query
        if (!whereClauses.isEmpty()) {
            sql.append(" AND ").append(String.join(" AND ", whereClauses));
        }
        String mainSql = "WITH RankedVariants AS ( " + sql.toString() + " ) SELECT product_id, variant_id, price, quantity\n" +
                "FROM RankedVariants\n" +
                "WHERE rn = 1";

//        // Handle sorting logic based on sortBy
//        Sort.Order order = CommonUtils.getSortingOrder(sortBy);
//        sql.append(" ORDER BY ").append(order.getProperty()).append(" ").append(order.getDirection());

        logger.info("Constructed SQL query: {}", mainSql);

        // Create a native query and set parameters
        Query query = entityManager.createNativeQuery(mainSql);
        query.setParameter("partner", partner);

        if (categoryId != null) {
            query.setParameter("categoryId", categoryId);
        }
        if (!colorIds.isEmpty()) {
            query.setParameter("colorIds", colorIds);
        }
        if (!sizeIds.isEmpty()) {
            query.setParameter("sizeIds", sizeIds);
        }
        if (prices != null && !prices.isEmpty()) {
            String[] priceArray = prices.split("_");
            query.setParameter("minPrice", parseToInt(priceArray[0]));
            query.setParameter("maxPrice", parseToInt(priceArray[1]));
        }

        // Handle pagination
        if (pageNo == null) {
            pageNo = 0;
        } else if (pageNo > 0) {
            pageNo = (pageNo - 1);
        }

        if (pageSize == null || pageSize == 0) {
            pageSize = 25;
        }

        int firstResult = pageNo * pageSize;
        query.setFirstResult(firstResult);
        query.setMaxResults(pageSize);
        logger.info("Pagination applied with firstResult: {}, maxResults: {}", firstResult, pageSize);

        // Fetch the result list
        List<Object[]> results = query.getResultList();

        logger.info("Query executed successfully. Retrieved {} products.", results.size());
        Map<Long, Object[]> resultFilter = new HashMap<>();
        results.forEach((object) -> {
            Long productId = (Long) object[0];
            Long variantId = (Long) object[1];
            Double price = (Double) object[2];
            Long quantity = (Long) object[3];
            Optional<RDProductVariant> productVariantEntity = productVariantRepository.findById(variantId);
            if (productVariantEntity.isPresent()) {
                RDProductVariant productVariant = productVariantEntity.get();
                if (!resultFilter.containsKey(productId)) {

                    Object[] row = new Object[4];
                    row[0] = variantId;
                    row[1] = price;
                    row[2] = productVariant.getMainImage();
                    row[3] = quantity;
                    resultFilter.put(productId, row);

                }
            }

        });
        List<RDProductBasicInfoDto> productBasicInfoDtos = new ArrayList<>();
        if (resultFilter != null && resultFilter.size() > 0) {
            resultFilter.forEach((productId, object) -> {
                Optional<RDProduct> productEntity = productRepository.findById(productId);
                if (productEntity.isPresent()) {
                    RDProduct product = productEntity.get();
                    String categoryName = product.getMainCategory().getDisplayName();
                    String brandName = product.getBrand() != null && !product.getBrand().isEmpty() ? product.getBrand().getFirst().getName() : "No Brand";
                    List<RDFile> files = new ArrayList<>((Collection<RDFile>) object[2]);

                    RDFileDto fileDto = dataConverter.convertToDto(files.getFirst(), RDFileDto.class);
                    Double price = (Double) object[1];
                    Long variantId = (Long) object[0];
                    RDProductVariant productVariant = productVariantRepository.findById(variantId).orElse(null);
                    if (productVariant != null) {
                        RDProductBasicInfoDto productBasicInfo = new RDProductBasicInfoDto(product.getId(), product.getProductCode(), product.getTitle(), fileDto, product.getOverallRating(), price, productVariant.getMrp(), categoryName, brandName);
                        productBasicInfo.setVariantId(variantId);
                        productBasicInfo.setQuantity((Long) object[3]);
                        productBasicInfoDtos.add(productBasicInfo);
                    }
                }


            });
        }
        long totalRecords = countProductByCategoryAndFilter(request, categoryId, partner, pageNo, pageSize, sortBy);
        // Return paginated result
        Page<RDProductBasicInfoDto> resultPage = new PageImpl<>(productBasicInfoDtos,
                CommonUtils.getPageable(pageNo, pageSize, null, sortBy, null), totalRecords);

        logger.info("Returning paginated result with {} elements.", resultPage.getTotalElements());
        return resultPage;
    }
    public int countProductByCategoryAndFilter(
            HttpServletRequest request, Long categoryId, String partner,
            Integer pageNo, Integer pageSize, String sortBy) {

        // Log input parameters
        logger.info("Finding products with partner: {}, pageNo: {}, pageSize: {}, sortBy: {}",
                partner,  pageNo, pageSize, sortBy);

        String colors = request.getParameter("color");
        String sizes = request.getParameter("size");
        String prices = request.getParameter("price_range");

        List<Long> colorIds = new ArrayList<>();
        List<Long> sizeIds = new ArrayList<>();
        List<String> whereClauses = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(DISTINCT product_id) " +
                        "FROM rdes_partner_product_variant_seller " +
                        "WHERE product_id IN (" +
                        "                            select pp.product_id from rdes_partner_product pp JOIN rdes_product_category_mapping pc on\n" +
                        "   pp.product_id = pc.product_id where pc.category_id =:categoryId\n" +
                        "                         and partner = :partner)"
        );


        // Handle colors filter
        if (colors != null && !colors.isEmpty()) {
            colorIds.addAll(parseToLongList(colors));
            whereClauses.add("attribute_color_id IN(:colorIds)");
            logger.debug("Color filter applied with values: {}", colors);
        }

        // Handle sizes filter
        if (sizes != null && !sizes.isEmpty()) {
            sizeIds.addAll(parseToLongList(sizes));
            whereClauses.add("attribute_size_id IN(:sizeIds)");
            logger.debug("Size filter applied with values: {}", sizes);
        }

        // Handle price range filter
        if (prices != null && !prices.isEmpty()) {
            String[] priceArray = prices.split("_");
            if (priceArray.length == 2) {
                Integer minPrice = parseToInt(priceArray[0]);
                Integer maxPrice = parseToInt(priceArray[1]);
                if (minPrice != null && maxPrice != null) {
                    whereClauses.add("price BETWEEN :minPrice AND :maxPrice");
                    logger.debug("Price filter applied with minPrice: {}, maxPrice: {}", minPrice, maxPrice);
                }
            }
        }

        // Add dynamic where clauses to the SQL query
        if (!whereClauses.isEmpty()) {
            sql.append(" AND ").append(String.join(" AND ", whereClauses));
        }

//        // Handle sorting logic based on sortBy
//        Sort.Order order = CommonUtils.getSortingOrder(sortBy);
//        sql.append(" ORDER BY ").append(order.getProperty()).append(" ").append(order.getDirection());

        logger.info("Constructed SQL query: {}", sql.toString());

        // Create a native query and set parameters
        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("partner", partner);

        if (categoryId != null) {
            query.setParameter("categoryId", categoryId);
        }
        if (!colorIds.isEmpty()) {
            query.setParameter("colorIds", colorIds);
        }
        if (!sizeIds.isEmpty()) {
            query.setParameter("sizeIds", sizeIds);
        }
        if (prices != null && !prices.isEmpty()) {
            String[] priceArray = prices.split("_");
            query.setParameter("minPrice", parseToInt(priceArray[0]));
            query.setParameter("maxPrice", parseToInt(priceArray[1]));
        }

        // Fetch the result list
        Number countResult = 0;  // Default value to avoid uninitialized issues
        try {
            countResult = (Number) query.getSingleResult();
        } catch (NoResultException e) {
            logger.warn("No result found for the query. Defaulting to 0.");
        }
        int totalCount = countResult != null ? countResult.intValue() : 0;
        logger.info("Query executed successfully. Retrieved {} products.", totalCount);
        return totalCount;
    }
    private Integer parseToInt(String value) {
        try {
            if (CommonUtils.isValidString(value)) {
                value = value.trim();
                return Integer.parseInt(value);
            }
            return null;
        } catch (NumberFormatException e) {
            return null;
        }
    }


    public Page<RDProduct> findAllProductsForAdmin(Integer pageNo, Integer size, String searchString, List<Long> sellerIds) {
        Query query = getQuery(searchString, sellerIds, false);
        // Handle pagination
        setPagination(pageNo, size, query);
        // Fetch the result list
        List<RDProduct> results = query.getResultList();
        Long totalCount = countTotalProductsForAdmin(searchString, sellerIds);
        return new PageImpl<>(results, CommonUtils.getPageable(pageNo, size), totalCount);
    }

    private void setPagination(Integer pageNo, Integer size, Query query) {
        if (pageNo == null) {
            pageNo = 0;
        } else if (pageNo > 0) {
            pageNo = (pageNo - 1);
        }

        if (size == null || size == 0) {
            size = 25;
        }

        int firstResult = pageNo * size;
        query.setFirstResult(firstResult);
        query.setMaxResults(size);
        logger.info("Pagination applied with firstResult: {}, maxResults: {}", firstResult, size);
    }

    private Query getQuery(String searchString, List<Long> sellerIds, boolean isCount) {
        StringBuilder sql = new StringBuilder();
        if (isCount) {
            sql.append("SELECT COUNT(DISTINCT pr.id) " +
                    "FROM rdes_product pr " +
                    "JOIN rdes_product_seller ps ON pr.id = ps.product_id");
        } else {
            sql.append("SELECT DISTINCT pr.* " +
                    "FROM rdes_product pr " +
                    "JOIN rdes_product_seller ps ON pr.id = ps.product_id");
        }

        List<String> whereClauses = new ArrayList<>();
        if (CommonUtils.isValidString(searchString)) {
            whereClauses.add("pr.title like :searchString");
        }
        if (sellerIds != null && !sellerIds.isEmpty()) {
            whereClauses.add("ps.seller_id in (:sellerIds)");
        }
        if (!whereClauses.isEmpty()) {
            sql.append(" where ").append(String.join(" AND ", whereClauses));
        }
        logger.info("Constructed SQL query: {}", sql);
        Query query;
        if (isCount) {
            query = entityManager.createNativeQuery(sql.toString()); // No entity mapping
        } else {
            query = entityManager.createNativeQuery(sql.toString(), RDProduct.class); // Map to entity only if selecting full rows
        }

        if (CommonUtils.isValidString(searchString)) {
            query.setParameter("searchString", searchString);
        }
        if (sellerIds != null && !sellerIds.isEmpty()) {
            query.setParameter("sellerIds", sellerIds);
        }
        return query;
    }

    private Long countTotalProductsForAdmin(String searchString, List<Long> sellerIds) {
        Query query = getQuery(searchString, sellerIds, true);
        Number totalCount = (Number) query.getSingleResult();
        return totalCount == null ? 0 : totalCount.longValue();
    }

    public Page<RDProductBasicInfoDto> findAllProductBySearchAndFilter(HttpServletRequest request, String partner) {
        String colors = request.getParameter("color");
        String sizes = request.getParameter("size");
        String prices = request.getParameter("price_range");
        Integer pageNo = CommonUtils.getInteger(request.getParameter("pageNo"));
        Integer pageSize = CommonUtils.getInteger(request.getParameter("pageSize"));
        String sortBy = request.getParameter("sortBy");
        String searchString = request.getParameter("searchString");

        List<Long> colorIds = new ArrayList<>();
        List<Long> sizeIds = new ArrayList<>();
        List<String> whereClauses = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT DISTINCT vs.product_id FROM rdes_partner_product_variant_seller vs " +
                        "join rdes_partner_product pp on vs.product_id = pp.product_id and vs.partner = pp.partner " +
                        "where vs.partner =:partner and pp.partner =:partner "
        );

        //search
        if (CommonUtils.isValidString(searchString)) {
            whereClauses.add("vs.search_keyword like :searchString");
        }
        // Handle colors filter
        if (colors != null && !colors.isEmpty()) {
            colorIds.addAll(parseToLongList(colors));
            whereClauses.add("vs.attribute_color_id IN(:colorIds)");
            logger.debug("Color filter applied with values: {}", colors);
        }

        // Handle sizes filter
        if (sizes != null && !sizes.isEmpty()) {
            sizeIds.addAll(parseToLongList(sizes));
            whereClauses.add("vs.attribute_size_id IN(:sizeIds)");
            logger.debug("Size filter applied with values: {}", sizes);
        }

        // Handle price range filter
        if (prices != null && !prices.isEmpty()) {
            String[] priceArray = prices.split("_");
            if (priceArray.length == 2) {
                Integer minPrice = parseToInt(priceArray[0]);
                Integer maxPrice = parseToInt(priceArray[1]);
                if (minPrice != null && maxPrice != null) {
                    whereClauses.add("vs.price BETWEEN :minPrice AND :maxPrice");
                    logger.debug("Price filter applied with minPrice: {}, maxPrice: {}", minPrice, maxPrice);
                }
            }
        }

        // Add dynamic where clauses to the SQL query
        if (!whereClauses.isEmpty()) {
            sql.append(" AND ").append(String.join(" AND ", whereClauses));
        }

//        // Handle sorting logic based on sortBy
//        Sort.Order order = CommonUtils.getSortingOrder(sortBy);
//        sql.append(" ORDER BY ").append(order.getProperty()).append(" ").append(order.getDirection());

        logger.info("Constructed SQL query: {}", sql.toString());

        // Create a native query and set parameters
        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("partner", partner);

        if (CommonUtils.isValidString(searchString)) {
            query.setParameter("searchString", "%" + searchString + "%");
        }

        if (!colorIds.isEmpty()) {
            query.setParameter("colorIds", colorIds);
        }
        if (!sizeIds.isEmpty()) {
            query.setParameter("sizeIds", sizeIds);
        }
        if (prices != null && !prices.isEmpty()) {
            String[] priceArray = prices.split("_");
            query.setParameter("minPrice", parseToInt(priceArray[0]));
            query.setParameter("maxPrice", parseToInt(priceArray[1]));
        }

        // Handle pagination
        if (pageNo == null) {
            pageNo = 0;
        } else if (pageNo > 0) {
            pageNo = (pageNo - 1);
        }

        if (pageSize == null || pageSize == 0) {
            pageSize = 25;
        }

        int firstResult = pageNo * pageSize;
        query.setFirstResult(firstResult);
        query.setMaxResults(pageSize);
        logger.info("Pagination applied with firstResult: {}, maxResults: {}", firstResult, pageSize);

        // Fetch the result list
        List<Long> resultList = query.getResultList();
        logger.info("Query executed successfully. Retrieved {} products.", resultList.size());

        List<RDProductBasicInfoDto> productBasicInfoDtos = new ArrayList<>();
        if (resultList != null) {
            for (var id : resultList) {
                Optional<RDProduct> productEntity = productRepository.findById(id);
                if (productEntity.isPresent()) {
                    RDPartnerProduct partnerProduct = partnerProductRepository.findByProductIdAndPartner(id, partner);
                    if (partnerProduct == null) continue;

                    RDProduct product = productEntity.get();
                    Long quantity = productSellerRepository.findByProductId(product.getId());
                    RDFileDto fileDto = null;
                    if (product.getMainImage() != null) {
                        fileDto = dataConverter.convertToDto(product.getMainImage(), RDFileDto.class);
                    }

                    String categoryName = product.getMainCategory().getDisplayName();
                    String brandName = product.getBrand() != null && !product.getBrand().isEmpty() ? product.getBrand().getFirst().getName() : "No Brand";

                    RDProductBasicInfoDto productBasicInfo = new RDProductBasicInfoDto(product.getId(), product.getProductCode(), product.getTitle(), fileDto, partnerProduct.getOverallRating(), partnerProduct.getLowestPrice(), partnerProduct.getLowestMRP(), categoryName, brandName);
                    productBasicInfo.setQuantity(quantity);
                    productBasicInfoDtos.add(productBasicInfo);
                }
            }
        }
        long totalRecords = countProductBySearchAndFilter(request, partner);
        // Return paginated result
        Page<RDProductBasicInfoDto> resultPage = new PageImpl<>(productBasicInfoDtos,
                CommonUtils.getPageable(pageNo, pageSize, null, sortBy, null), totalRecords);

        logger.info("Returning paginated result with {} elements.", resultPage.getTotalElements());
        return resultPage;
    }
    public int countProductBySearchAndFilter(HttpServletRequest request, String partner) {
        String colors = request.getParameter("color");
        String sizes = request.getParameter("size");
        String prices = request.getParameter("price_range");
        String searchString = request.getParameter("searchString");

        List<Long> colorIds = new ArrayList<>();
        List<Long> sizeIds = new ArrayList<>();
        List<String> whereClauses = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT count(DISTINCT vs.product_id) FROM rdes_partner_product_variant_seller vs " +
                        "join rdes_partner_product pp on vs.product_id = pp.product_id and vs.partner = pp.partner " +
                        "where vs.partner =:partner and pp.partner =:partner "
        );

        //search
        if (CommonUtils.isValidString(searchString)) {
            whereClauses.add("vs.search_keyword like :searchString");
        }
        // Handle colors filter
        if (colors != null && !colors.isEmpty()) {
            colorIds.addAll(parseToLongList(colors));
            whereClauses.add("vs.attribute_color_id IN(:colorIds)");
            logger.debug("Color filter applied with values: {}", colors);
        }

        // Handle sizes filter
        if (sizes != null && !sizes.isEmpty()) {
            sizeIds.addAll(parseToLongList(sizes));
            whereClauses.add("vs.attribute_size_id IN(:sizeIds)");
            logger.debug("Size filter applied with values: {}", sizes);
        }

        // Handle price range filter
        if (prices != null && !prices.isEmpty()) {
            String[] priceArray = prices.split("_");
            if (priceArray.length == 2) {
                Integer minPrice = parseToInt(priceArray[0]);
                Integer maxPrice = parseToInt(priceArray[1]);
                if (minPrice != null && maxPrice != null) {
                    whereClauses.add("vs.price BETWEEN :minPrice AND :maxPrice");
                    logger.debug("Price filter applied with minPrice: {}, maxPrice: {}", minPrice, maxPrice);
                }
            }
        }

        // Add dynamic where clauses to the SQL query
        if (!whereClauses.isEmpty()) {
            sql.append(" AND ").append(String.join(" AND ", whereClauses));
        }

//        // Handle sorting logic based on sortBy
//        Sort.Order order = CommonUtils.getSortingOrder(sortBy);
//        sql.append(" ORDER BY ").append(order.getProperty()).append(" ").append(order.getDirection());

        logger.info("Constructed SQL query: {}", sql.toString());

        // Create a native query and set parameters
        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("partner", partner);

        if (CommonUtils.isValidString(searchString)) {
            query.setParameter("searchString", "%" + searchString + "%");
        }

        if (!colorIds.isEmpty()) {
            query.setParameter("colorIds", colorIds);
        }
        if (!sizeIds.isEmpty()) {
            query.setParameter("sizeIds", sizeIds);
        }
        if (prices != null && !prices.isEmpty()) {
            String[] priceArray = prices.split("_");
            query.setParameter("minPrice", parseToInt(priceArray[0]));
            query.setParameter("maxPrice", parseToInt(priceArray[1]));
        }

        // Fetch the result list
        Number countResult = 0;  // Default value to avoid uninitialized issues
        try {
            countResult = (Number) query.getSingleResult();
        } catch (NoResultException e) {
            logger.warn("No result found for the query. Defaulting to 0.");
        }
        int totalCount = countResult != null ? countResult.intValue() : 0;
        logger.info("Query executed successfully. Retrieved {} products.", totalCount);
        return totalCount;
    }
}
