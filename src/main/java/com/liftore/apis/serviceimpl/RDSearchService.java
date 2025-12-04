package com.liftore.apis.serviceimpl;


import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.filter.RDFilterAttributePropertyDto;
import com.liftore.apis.dto.product.RDProductBasicInfoDto;
import com.liftore.apis.entity.RDProduct;
import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.enums.RDGender;
import com.liftore.apis.repository.RDPartnerProductVariantSellerRepository;
import com.liftore.apis.repository.RDProductRepository;
import com.liftore.apis.repository.RDProductSellerRepository;
import com.liftore.apis.repository.RDProductVariantRepository;
import com.liftore.apis.service.IRDSearchService;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletRequest;
import kotlin.Pair;
import org.hibernate.search.engine.search.predicate.dsl.BooleanPredicateClausesStep;
import org.hibernate.search.engine.search.predicate.dsl.SearchPredicateFactory;
import org.hibernate.search.engine.search.query.SearchResult;
import org.hibernate.search.mapper.orm.Search;
import org.hibernate.search.mapper.orm.session.SearchSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.liftore.apis.common.CommonUtils.getPageable;
import static com.liftore.apis.common.CommonUtils.parseToLongList;


@Service
public class RDSearchService implements IRDSearchService {
    private final DataConverter dataConverter;
    private RDIndexService indexService;
    @PersistenceContext
    private EntityManager entityManager;
    private RDPartnerProductVariantSellerRepository productVariantSellerRepository;
    private RDProductVariantRepository productVariantRepository;
    private RDProductSellerRepository productSellerRepository;
    private RDProductRepository productRepository;
    public RDSearchService(RDIndexService indexService, DataConverter dataConverter, RDPartnerProductVariantSellerRepository productVariantSellerRepository, RDProductVariantRepository productVariantRepository, RDProductSellerRepository productSellerRepository, RDProductRepository productRepository) {
        this.indexService = indexService;
        this.productRepository = productRepository;
        this.dataConverter = dataConverter;
        this.productVariantSellerRepository = productVariantSellerRepository;
        this.productVariantRepository = productVariantRepository;
        this.productSellerRepository = productSellerRepository;
    }

    @PostConstruct
    public void init() {
        indexService.reindexDatabase();
    }

    @Override
    public List<RDFilterAttributePropertyDto> searchFilters(String searchKey) {
        SearchSession searchSession = Search.session(entityManager);
        List<RDProduct> searchResults = searchSession.search(RDProduct.class).where(searchPredicate -> matchProducts(searchPredicate, searchKey)).fetchAllHits();
        List<RDFilterAttributePropertyDto> filterAttributes = new ArrayList<>();
        searchResults.forEach(product -> {
            List<RDFilterAttributePropertyDto> filterAttributeProperties = productVariantSellerRepository.findAllByProductId(product.getId());
            filterAttributes.addAll(filterAttributeProperties);
        });
        filterAttributes.sort(Comparator.comparing(RDFilterAttributePropertyDto::getPrice));
        return filterAttributes;
    }

    @Override
    public Page<RDProductBasicInfoDto> searchProducts(HttpServletRequest request) {
        String searchText = request.getParameter("searchString");
        String colors = request.getParameter("color");
        String sizes = request.getParameter("size");
        String prices = request.getParameter("price_range");
        String gender = request.getParameter("gender");
        Integer pageNo = CommonUtils.getInteger(request.getParameter("pageNo"));
        Integer pageSize = CommonUtils.getInteger(request.getParameter("pageSize"));
        String sortBy = request.getParameter("sortBy");
        if (pageNo == null || pageNo < 0) pageNo = 0;
        if (pageNo > 0) pageNo = pageNo - 1;
        if (pageSize == null || pageSize <= 0) pageSize = 25;
        List<Long> colorProps = new ArrayList<>();
        List<Long> sizeProps = new ArrayList<>();
        List<Long> genderList = new ArrayList<>();
        List<RDGender> genderValues = new ArrayList<>();
        if (colors != null && !colors.isEmpty()) {
            colorProps.addAll(parseToLongList(colors));
        }
        if (sizes != null && !sizes.isEmpty()) {
            sizeProps.addAll(parseToLongList(sizes));
        }
        if (gender != null && !gender.isEmpty()) {
            genderList.addAll(parseToLongList(gender));
        }
        SearchSession searchSession = Search.session(entityManager);
        SearchResult<RDProduct> result = searchSession.search(RDProduct.class)
                .where(searchPredicate -> {
                    BooleanPredicateClausesStep<?> boolQuery = matchProducts(searchPredicate, searchText);

                    if (!colorProps.isEmpty()) {
                        boolQuery.filter(searchPredicate.terms()
                                .field("variants.productVariantAttributes.attributeProperties.id").matchingAny(colorProps));
                    }
                    if (!sizeProps.isEmpty()) {
                        boolQuery.filter(searchPredicate.terms().field("variants.productVariantAttributes.attributeProperties.id").matchingAny(sizeProps));
                    }
                    if (!genderList.isEmpty()) {
                        genderList.forEach(genderOrdinal -> {
                            RDGender genderValue = RDGender.values()[genderOrdinal.intValue()];
                            genderValues.add(genderValue);
                        });
                        boolQuery.filter(searchPredicate.terms().field("gender").matchingAny(genderValues));
                    }
                    if (prices != null && !prices.isEmpty()) {
                        Double[] priceArray = Arrays.stream(prices.split("_")).map(Double::parseDouble).toArray(Double[]::new);
                        Double minPrice = priceArray[0];
                        Double maxPrice = priceArray[1];
                        boolQuery.filter(searchPredicate.range().field("variants.price").between(minPrice, maxPrice));
                    }
                    boolQuery.must(boolQuery);

                    return boolQuery;
                }).
                fetch(pageSize * pageNo, pageSize);
        List<RDProductBasicInfoDto> productBasicInfoDtos = new ArrayList<>();
        List<RDProduct> products = result.hits().stream().filter(RDBaseEntity::isVisibility).toList();
        long totalHits = result.total().hitCount();
        products.forEach(product -> {
            Long quantity = productSellerRepository.findByProductId(product.getId());
            RDProductVariant productVariant = null;
            if(colorProps.isEmpty() && sizeProps.isEmpty()){
                productVariant = product.getVariants().getFirst();
            }
            else if(!colorProps.isEmpty() && sizeProps.isEmpty()){
                List<Long> productVariantIds = productVariantSellerRepository.findByProductIdAndColorAttributes(product.getId(),colorProps);
                if(productVariantIds != null && !productVariantIds.isEmpty()){
                    Optional<RDProductVariant> productVariantEntity = productVariantRepository.findById(productVariantIds.getFirst());
                    if(productVariantEntity.isPresent()) {
                        productVariant = productVariantEntity.get();
                    }
                }

            }
            else if(colorProps.isEmpty() && !sizeProps.isEmpty()){
                List<Long> productVariantIds = productVariantSellerRepository.findByProductIdAndSizeAttributes(product.getId(),sizeProps);
                Optional<RDProductVariant> productVariantEntity = productVariantRepository.findById(productVariantIds.getFirst());
                if(productVariantEntity.isPresent()) {
                    productVariant = productVariantEntity.get();
                }
            }
            else{

                    List<Long> productVariantIds = productVariantSellerRepository.findByProductIdAndAttributes(product.getId(),colorProps,sizeProps);
                    Optional<RDProductVariant> productVariantEntity = productVariantRepository.findById(productVariantIds.getFirst());
                    if(productVariantEntity.isPresent()) {
                        productVariant = productVariantEntity.get();
                    }

            }
                RDProductBasicInfoDto productBasicInfoDto = new RDProductBasicInfoDto();
                productBasicInfoDto.setId(product.getId());
                productBasicInfoDto.setTitle(product.getTitle());
                productBasicInfoDto.setProductCode(product.getProductCode());
                productBasicInfoDto.setMainImage(dataConverter.convertToDto(productVariant.getMainImage().getFirst(), RDFileDto.class));
                productBasicInfoDto.setMrp(productVariant.getMrp());
                productBasicInfoDto.setPrice(productVariant.getPrice());
                productBasicInfoDto.setExchangeAvailable(product.isExchangeAvailable());
                productBasicInfoDto.setReturnAvailable(product.isReturnAvailable());
                productBasicInfoDto.setQuantity(quantity);
                productBasicInfoDto.setVariantId(productVariant.getId());
                productBasicInfoDtos.add(productBasicInfoDto);



        });
        return new PageImpl<>(productBasicInfoDtos, getPageable(pageNo, pageSize, null, sortBy, null), totalHits);

    }

    private BooleanPredicateClausesStep<?> matchProducts(SearchPredicateFactory searchPredicate, String searchText) {
        BooleanPredicateClausesStep<?> mustQuery = searchPredicate.bool();
        BooleanPredicateClausesStep<?> boolQuery = searchPredicate.bool();
        List<Long> productIds = productRepository.findAllProductIds();
        Map<String, Pair<Float, Integer>> fuzzyPriority = Map.of("title", new Pair<>(11.0f, 1),
                "brand.name", new Pair<>(5.0f, 1)
                , "categories.displayName", new Pair<>(9.0f, 0));

        Map<String, Float> autoPriority = Map.of(
                "categories.displayName", 8.0f, "brand.name", 3.0f);

        // Fuzzy Search with Boosting
        fuzzyPriority.forEach((field, priority) -> {
            if (field.equals("variants.price") && searchText.matches("\\d+")) {
                mustQuery.should(searchPredicate.match()
                        .field(field)
                        .matching(Double.parseDouble(searchText)) // Convert only for numeric fields
                        .boost(priority.getFirst()));
            } else if (!field.equals("variants.price")) {
                mustQuery.should(searchPredicate.match()
                        .field(field)
                        .matching(searchText) // Use string as is for non-numeric fields
                        .fuzzy(priority.getSecond())
                        .boost(priority.getFirst()));
            }
        });

        // Autocomplete Matching
        autoPriority.forEach((field, priority) -> {
            mustQuery.should(searchPredicate.wildcard()
                    .field(field)
                    .matching(searchText + "*")
                    .boost(priority));
        });
        boolQuery.must(mustQuery);
        if (!productIds.isEmpty()) {
            boolQuery.filter(searchPredicate.terms()
                    .field("id")
                    .matchingAny(productIds));
        }
        return boolQuery;
    }
}
