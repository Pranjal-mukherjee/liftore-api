package com.liftore.apis.serviceimpl;

import com.liftore.apis.ai.service.IRDAIProductService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.category.RDCategoryResponseDto;
import com.liftore.apis.dto.partner.RDPartnerBasicDetailDto;
import com.liftore.apis.dto.partner.RDPartnerCreationProductRequestDto;
import com.liftore.apis.dto.partner.RDPartnerRequestDto;
import com.liftore.apis.dto.partner.RDPartnerResponseDto;
import com.liftore.apis.dto.partnerproduct.RDPartnerProductAISuggestionDto;
import com.liftore.apis.dto.product.RDPartnerCreationProductResponseDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.enums.RDConfigName;
import com.liftore.apis.enums.RDGender;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDPartnerRepository;
import com.liftore.apis.repository.RDProductSellerRepository;
import com.liftore.apis.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
public class RDPartnerService implements IRDPartnerService {
    private static final Logger logger = LoggerFactory.getLogger(RDPartnerService.class);
    private final RDPartnerRepository partnerRepository;
    private final DataConverter dataConverter;
    private final RDCategoryService categoryService;
    private final IRDProductService productService;
    private final IRDPartnerProductService partnerProductService;
    private final IRDPartnerProductVariantSellerService partnerProductVariantSellerService;
    private final IRDSellerService sellerService;
    private Double lowestPrice = null;
    private Double lowestMRP = null;
    private final PasswordEncoder passwordEncoder;
    private final IRDConfigService configService;
    private final IRDMenuBuilderService menuBuilderService;
    private final IRDProductListCustomizationService pageLayoutCustomizationService;
    private final RDProductSellerRepository pageSellerRepository;
    private final IRDAIProductService aiProductService;

    public RDPartnerService(RDPartnerRepository partnerRepository, DataConverter dataConverter,
                            RDCategoryService categoryService,
                            IRDProductService productService, IRDPartnerProductService partnerProductService, IRDPartnerProductVariantSellerService partnerProductVariantSellerService, IRDSellerService sellerService, PasswordEncoder passwordEncoder, IRDConfigService configService, IRDMenuBuilderService menuBuilderService, IRDProductListCustomizationService pageLayoutCustomizationService, RDProductSellerRepository pageSellerRepository, IRDAIProductService aiProductService) {
        this.partnerRepository = partnerRepository;
        this.dataConverter = dataConverter;
        this.categoryService = categoryService;
        this.productService = productService;
        this.partnerProductService = partnerProductService;
        this.partnerProductVariantSellerService = partnerProductVariantSellerService;
        this.sellerService = sellerService;
        this.passwordEncoder = passwordEncoder;
        this.configService = configService;
        this.menuBuilderService = menuBuilderService;
        this.pageLayoutCustomizationService = pageLayoutCustomizationService;
        this.pageSellerRepository = pageSellerRepository;
        this.aiProductService = aiProductService;
    }

    @Override
    public List<RDPartner> findAll() {
        return partnerRepository.findAll();
    }

    @Override
    public Optional<RDPartner> findById(Long id) {
        return partnerRepository.findById(id);
    }

    public static String getDomainName(String url) {
        try {
            if (!url.matches("^(https?://).*")) {
                url = "http://" + url;
            }
            URI uri = new URI(url);
            String host = uri.getHost();
            if (host != null) {
                return host;
            }
        } catch (URISyntaxException e) {
            logger.error("Exception in getDomainName ", e);
        }
        return null;
    }

    @Override
    public Page<RDPartner> findAll(Integer pageNo, Integer size, String searchString) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        if (CommonUtils.isValidString(searchString)) {
            String name = "%" + searchString + "%";
            return partnerRepository.findAllByNameIsLike(name, pageable);
        }

        return partnerRepository.findAll(pageable);
    }

    @Cacheable(value = "partner")
    @Override
    public RDPartnerResponseDto findDtoById(Long id) {
        System.out.println("Fetching from db");
        Optional<RDPartner> optional = partnerRepository.findById(id);
        if (optional.isPresent()) {
            return dataConverter.convertToDto(optional.get(), RDPartnerResponseDto.class);
        }
        throw new RDBaseException("Partner not found", HttpStatus.NOT_FOUND.value());
    }

    @Override
    public RDPartner save(RDPartner entity) {
        return null;
    }

    @Transactional
    @Override
    public RDPartner save(RDPartnerRequestDto partnerDto) {
        String password = partnerDto.getPassword();
        if (!CommonUtils.isValidString(password)) {
            throw new RDBaseException("Password is mandatory", HttpStatus.BAD_REQUEST.value());
        }
        RDPartner partner = dataConverter.convertToEntity(partnerDto, RDPartner.class);
        if (partner == null) {
            throw new RDBaseException("Internal Server Error", HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
        RDPartner existingPartner = findByEmail(partnerDto.getEmail());
        if (existingPartner != null) {
            throw new RDBaseException("Partner with email " + partnerDto.getEmail() + " exist", HttpStatus.CONFLICT.value());
        }
        existingPartner = findByMobileNumber(partnerDto.getMobileNumber());
        if (existingPartner != null) {
            throw new RDBaseException("Partner with mobile " + partnerDto.getMobileNumber() + " exist", HttpStatus.CONFLICT.value());
        }
        existingPartner = findByPartner(partner.getPartner());
        String partnerName = partnerDto.getPartner().trim();
        if (existingPartner != null) {
            throw new RDBaseException("Partner with name " + partnerName + " exist", HttpStatus.CONFLICT.value());
        }
        //set seller for partner
        List<Long> sellerIds = partnerDto.getSellerIds();
        List<RDSeller> sellers = sellerService.findAllByIdIn(sellerIds);
        if (sellers == null || sellers.isEmpty()) {
            throw new RDBaseException("Sellers does not exist", HttpStatus.BAD_REQUEST.value());
        }
        String domain = partnerDto.getDomain();

        partner.setDomain(getDomainName(domain));
        if (partnerDto.getOtherDomains() != null) {
            List<String> restDomains = new ArrayList<>();
            for (String otherDomain : partnerDto.getOtherDomains()) {
                restDomains.add(getDomainName(otherDomain));
            }
            partner.setOtherDomains(restDomains);
        }
        partner.setSellerIds(sellerIds);
        List<Long> categoryIds = partnerDto.getCategoryIds();
        if (categoryIds != null) {
            partner.setCategoryIds(categoryIds);
        }
        List<Long> productIds = partnerDto.getProductIds();
        if (productIds != null) {
            partner.setProductIds(productIds);

            //store products for homepage

            saveHomePageProducts(partnerName, productIds);
        }
        partner.setPassword(passwordEncoder.encode(password));
        partner = partnerRepository.save(partner);

        //partner product mapping
        createPartnerProducts(partnerDto, partnerName, partnerDto.getProductIds());

        //create shop name config
        configService.createConfig(partnerName, RDConfigName.GET_SHOP_NAME, partnerDto.getName() + " Shop");
        return partner;
    }

    private void saveHomePageProducts(String partnerName, List<Long> productIds) {
        List<Long> productList = new ArrayList<>(pageSellerRepository.sortProductIdsByPriceAsc(productIds));
        saveHomePageProducts(productList, partnerName, "latest");

        saveHomePageProducts(productList, partnerName, "popular");

        saveHomePageProducts(productList, partnerName, "trending");
    }

    private void saveHomePageProducts(List<Long> productIds, String partnerName, String keyName) {

        int size = productIds.size();
        Collections.shuffle(productIds);

        int productVisibilityLimit = 25;
        if (size > productVisibilityLimit) {
            productIds = productIds.subList(0, productVisibilityLimit);
        }

        StringBuilder productIdBuilder = new StringBuilder();

        for (int i = 0; i < productIds.size(); i++) {
            Long productId = productIds.get(i);
            productIdBuilder.append(productId);
            if (i != (productIds.size() - 1)) {
                productIdBuilder.append(",");
            }
        }

        RDProductListCustomization pageLayoutCustomization = new RDProductListCustomization();
        pageLayoutCustomization.setPage(RDPage.HOMEPAGE);
        pageLayoutCustomization.setPartner(partnerName);
        pageLayoutCustomization.setKeyName(keyName);
        pageLayoutCustomization.setProductIds(productIdBuilder.toString());
        pageLayoutCustomizationService.save(pageLayoutCustomization);
    }

    @Override
    @Caching(
            put = { @CachePut(value = "partner", key = "#id") },
            evict = { @CacheEvict(value = "partner", key = "'domain:' + #partnerDto.domain") }
    )
    public RDPartnerResponseDto update(Long id, RDPartnerRequestDto partnerDto) {
        Optional<RDPartner> existingPartnerEntity = partnerRepository.findById(id);
        if (existingPartnerEntity.isEmpty()) {
            throw new RDBaseException("Partner with given id: " + id + " not found", HttpStatus.BAD_REQUEST.value());
        }

        RDPartner existingPartner = existingPartnerEntity.get();

        //verify email does not belongs
        String email = partnerDto.getEmail();
        RDPartner newPartner = findByEmail(email);
        if (newPartner != null && !existingPartner.getEmail().equals(email)) {
            throw new RDBaseException("Partner with email " + email + " exist", HttpStatus.CONFLICT.value());
        }
        String mobileNumber = partnerDto.getMobileNumber();
        newPartner = findByMobileNumber(mobileNumber);
        if (newPartner != null && !existingPartner.getMobileNumber().equals(mobileNumber)) {
            throw new RDBaseException("Partner with mobile " + mobileNumber + " exist", HttpStatus.CONFLICT.value());
        }

        //save partner data
        existingPartner.setName(partnerDto.getName());
        existingPartner.setEmail(email);
        existingPartner.setMobileNumber(mobileNumber);
        existingPartner.setDomain(getDomainName(partnerDto.getDomain()));
        if (partnerDto.getOtherDomains() != null) {
            List<String> restDomains = new ArrayList<>();
            for (String otherDomain : partnerDto.getOtherDomains()) {
                restDomains.add(getDomainName(otherDomain));
            }
            existingPartner.setOtherDomains(restDomains);
        }
        if (CommonUtils.isValidString(partnerDto.getPassword())) {
            existingPartner.setPassword(passwordEncoder.encode(partnerDto.getPassword()));
        }
        existingPartner = partnerRepository.save(existingPartner);

        String partnerName = partnerDto.getPartner();
        List<Long> sellerIds = partnerDto.getSellerIds();
        List<Long> categoryIds = partnerDto.getCategoryIds();

        List<Long> categoryIdsBySeller = categoryService.findAllCategoriesBySellers(sellerIds);
        if (categoryIdsBySeller != null && !categoryIdsBySeller.isEmpty()) {
            categoryIds.retainAll(categoryIdsBySeller);
        }
        //get productIds based on new sellers and categories
        List<Long> sellersCategoriesProductIds = productService.findAllProductsByCategoriesAndSellers(sellerIds, categoryIds);
        if (sellersCategoriesProductIds != null && !sellersCategoriesProductIds.isEmpty()) {
            //exclude productIds from new productsIds
            partnerDto.getProductIds().retainAll(sellersCategoriesProductIds);
        }

        //newProductIds
        List<Long> newProductIds = new ArrayList<>();
        newProductIds.addAll(partnerDto.getProductIds());

        //existing product ids
        List<Long> existingProductIds = new ArrayList<>();
        existingProductIds.addAll(existingPartner.getProductIds());

        existingPartner.setProductIds(partnerDto.getProductIds());
        existingPartner.getSellerIds().clear();
        existingPartner.setSellerIds(sellerIds);
        List<Long> existingCategoryIds = existingPartner.getCategoryIds().stream()
                .filter(catId -> !categoryIds.contains(catId))
                .collect(Collectors.toList());
        existingPartner.getCategoryIds().clear();
        existingPartner.setCategoryIds(categoryIds);
        existingPartner.setDomain(getDomainName(partnerDto.getDomain()));

        // partner product creation updation

        existingProductIds = removeExistingProductIds(existingProductIds, newProductIds);

        if (!newProductIds.isEmpty()) {
            createPartnerProducts(partnerDto, partnerName, newProductIds);
        }
        if (!existingProductIds.isEmpty()) {
            hideProductsFromPartner(existingProductIds, partnerName);
        }

        //remove removed categories from partner with menu builder
        if (!existingCategoryIds.isEmpty()) {
            //partnerCategoryService.removeByOriginalCategories(existingCategoryIds, partnerName);
            menuBuilderService.removeByOriginalCategories(existingCategoryIds, partnerName);
        }
        return dataConverter.convertToDto(existingPartner, RDPartnerResponseDto.class);
    }

    private List<Long> removeExistingProductIds(List<Long> existingProductIds, List<Long> newProductIds) {
        List<Long> tempExistingProductIds = new ArrayList<>();
        tempExistingProductIds.addAll(existingProductIds);
        existingProductIds.forEach(existingProductId -> {
            if (newProductIds.contains(existingProductId)) {
                newProductIds.remove(existingProductId);
                tempExistingProductIds.remove(existingProductId);
            }
        });

        return tempExistingProductIds;
    }

    @Override
    public void hideProductsFromPartner(List<Long> productIds, String partnerName) {
        if (productIds != null) {
            for (Long productId : productIds) {
                RDPartnerProduct partnerProduct = partnerProductService.findByProductIdAndPartner(productId, partnerName);
                if (partnerProduct != null) {
                    List<RDPartnerProductVariantSeller> partnerProductVariantSellers = partnerProductVariantSellerService.findByProductIdAndPartner(productId, partnerName);
                    if (partnerProductVariantSellers != null && !partnerProductVariantSellers.isEmpty()) {
                        for (RDPartnerProductVariantSeller partnerProductVariantSeller : partnerProductVariantSellers) {
                            partnerProductVariantSellerService.delete(partnerProductVariantSeller);
                        }
                    }
                    partnerProductService.delete(partnerProduct);
                    ExecutorService executorService = Executors.newSingleThreadExecutor();
                    try {
                        executorService.submit(() -> aiProductService.delete(partnerProduct.getId(), partnerName));
                    } finally {
                        executorService.shutdown();
                    }
                }
            }
        }
    }

    @Override
    public void createPartnerProducts(RDPartnerRequestDto partnerDto, String partnerName, List<Long> newProductIds) {
        //partner product mapping

        if (newProductIds != null && !newProductIds.isEmpty()) {
            List<RDPartnerProductAISuggestionDto> partnerProductAISuggestionDtos = new ArrayList<>();
            List<RDPartnerProductVariantSeller> partnerProductVariants = new ArrayList<>();
            for (Long productId : newProductIds) {
                Optional<RDProduct> productEntity = productService.findById(productId);
                if (productEntity.isPresent()) {
                    RDProduct product = productEntity.get();

                    if (product.getVariants() != null && !product.getVariants().isEmpty()) {

                        StringBuilder searchKeyword = new StringBuilder();
                        if (product.getBrand() != null && !product.getBrand().isEmpty()) {
                            searchKeyword.append(product.getBrand().getFirst().getName()).append(" ");
                        }

                        //append categories name in keyword
                        appendCategoriesName(product.getCategories(), searchKeyword);

                        RDPartnerProduct partnerProduct = partnerProductService.findByProductIdAndPartner(productId, partnerName);
                        if (partnerProduct == null) {
                            partnerProduct = new RDPartnerProduct();
                        }
                        partnerProduct.setPartner(partnerName);
                        partnerProduct.setProductId(productId);
                        partnerProduct.setShowInPopular(true);
                        partnerProduct.setShowInTrending(true);
                        partnerProduct.setShowInLatest(true);
                        partnerProduct.setShowInRecommended(true);
                        partnerProduct.setVisibility(true);
                        partnerProductService.save(partnerProduct);

                        RDPartnerProductAISuggestionDto ps = new RDPartnerProductAISuggestionDto(partnerProduct.getId(), product);
                        partnerProductAISuggestionDtos.add(ps);
                        Optional<RDCategory> categoryEntity = categoryService.findById(product.getMainCategory().getId());
                        if (categoryEntity.isEmpty()) {
                            continue;
                        }

                        List<RDCategory> partnerCategories = new ArrayList<>();
                        partnerCategories.add(categoryEntity.get());
                        partnerCategories = getParentCategoriesRecursively(categoryEntity.get(), partnerName, partnerCategories);

                        product.getVariants().forEach(productVariant -> {
                            List<String> productFeature = productVariant.getVariantFeatures();
                            System.out.println(productFeature);
                            productVariant.getSellers().forEach(sellerObj -> {
                                if (partnerDto.getSellerIds().contains(sellerObj.getSellerId())) {
                                    Double price = productVariant.getPrice();
                                    Double mrp = productVariant.getMrp();
                                    Double sellerPrice = sellerObj.getPrice();

                                    if (lowestPrice == null) {
                                        lowestPrice = CommonUtils.roundDecimals(price);
                                        lowestMRP = mrp;
                                    } else if (lowestPrice > price) {
                                        lowestPrice = CommonUtils.roundDecimals(price);
                                        lowestMRP = mrp;
                                    }

                                    Long attributeColorId = null;
                                    Long attributeSizeId = null;
                                    String attributeColorName = null;
                                    String attributeSizeName = null;
                                    StringBuilder attributeValue = null;
                                    searchKeyword.append(" ").append(product.getTitle());
                                    searchKeyword.append(" ").append(productVariant.getTitle());
                                    searchKeyword.append(" ").append(productVariant.getPrice());
                                    if (CommonUtils.isValidString(product.getProductTags())) {
                                        searchKeyword.append(" ").append(product.getProductTags());
                                    }

                                    if (productVariant.getProductVariantAttributes() != null && !productVariant.getProductVariantAttributes().isEmpty()) {
                                        for (RDProductVariantAttribute productVariantAttribute : productVariant.getProductVariantAttributes()) {
                                            if (productVariantAttribute.getAttributes() != null && !productVariantAttribute.getAttributes().isEmpty()) {
                                                String attributeNameTemp = productVariantAttribute.getAttributes().getFirst().getName();
                                                if (productVariantAttribute.getAttributeProperties() != null && !productVariantAttribute.getAttributeProperties().isEmpty()) {
                                                    if ("COLOR".equals(attributeNameTemp)) {
                                                        attributeColorId = productVariantAttribute.getAttributeProperties().getFirst().getId();
                                                        attributeColorName = productVariantAttribute.getAttributeProperties().getFirst().getName();
                                                        searchKeyword.append(" ").append(productVariantAttribute.getAttributeProperties().getFirst().getName());
                                                    } else if ("SIZE".equals(attributeNameTemp)) {
                                                        attributeSizeId = productVariantAttribute.getAttributeProperties().getFirst().getId();
                                                        attributeSizeName = productVariantAttribute.getAttributeProperties().getFirst().getName();

                                                        searchKeyword.append(" ").append(productVariantAttribute.getAttributeProperties().getFirst().getName());
                                                    }
                                                }
                                            }
                                            if (CommonUtils.isValidString(productVariantAttribute.getAttributeValue())) {
                                                if (attributeValue != null) {
                                                    attributeValue.append(",").append(productVariantAttribute.getAttributeValue());
                                                } else {
                                                    attributeValue = new StringBuilder(productVariantAttribute.getAttributeValue());
                                                }
                                                searchKeyword.append(" ").append(productVariantAttribute.getAttributeValue());
                                            }
                                        }
                                    }


                                    Long productVariantId = productVariant.getId();
                                    long sellerId = sellerObj.getSellerId();
                                    String attributeValueString = attributeValue != null ? attributeValue.toString() : null;
                                    boolean isGSTIncluded = true;
                                    Double discountPercentage = 0.0;
                                    Long quantity = sellerObj.getQuantity();
                                    if (quantity == null) quantity = 0l;
                                    String searchKeywordString = searchKeyword.toString();

                                    RDPartnerProductVariantSeller rdPartnerProductVariantSeller = partnerProductVariantSellerService.findByProductIdAndVariantIdAndPartner(productId, productVariantId, partnerName);

                                    if (rdPartnerProductVariantSeller == null) {
                                        rdPartnerProductVariantSeller = new RDPartnerProductVariantSeller();
                                        rdPartnerProductVariantSeller.setProductId(productId);
                                        rdPartnerProductVariantSeller.setVariantId(productVariantId);
                                    }

                                    RDGender gender = product.getGender();
                                    if (gender == null) {
                                        gender = RDGender.UNISEX;
                                    }

                                    searchKeyword.append(gender.getDisplayName());

                                    rdPartnerProductVariantSeller.setGender(gender);
                                    rdPartnerProductVariantSeller.setPrice(price);
                                    rdPartnerProductVariantSeller.setMrp(mrp);
                                    rdPartnerProductVariantSeller.setSellerPriceAmount(sellerPrice);
                                    rdPartnerProductVariantSeller.setGSTIncluded(isGSTIncluded);
                                    rdPartnerProductVariantSeller.setDiscountPercentage(discountPercentage);
                                    rdPartnerProductVariantSeller.setQuantity(quantity.intValue());
                                    rdPartnerProductVariantSeller.setSellerId(sellerId);
                                    rdPartnerProductVariantSeller.setPartner(partnerName);
                                    rdPartnerProductVariantSeller.setAttributeColorId(attributeColorId);
                                    rdPartnerProductVariantSeller.setAttributeSizeId(attributeSizeId);
                                    rdPartnerProductVariantSeller.setAttributeColorName(attributeColorName);
                                    rdPartnerProductVariantSeller.setAttributeSizeName(attributeSizeName);
                                    rdPartnerProductVariantSeller.setAttributeValue(attributeValueString);
                                    rdPartnerProductVariantSeller.setSearchKeyword(searchKeywordString);
                                    rdPartnerProductVariantSeller.setVisibility(true);
                                    rdPartnerProductVariantSeller.setOriginalCategoryId(categoryEntity.get().getId());
                                    partnerProductVariantSellerService.save(rdPartnerProductVariantSeller);
                                    partnerProductVariants.add(rdPartnerProductVariantSeller);
                                }
                            });
                        });

                        if (lowestPrice == null || lowestPrice == 0.0) {
                            partnerProductService.delete(partnerProduct);
                        } else {
                            partnerProduct.setLowestPrice(lowestPrice);
                            partnerProduct.setLowestMRP(lowestMRP);
                            partnerProductService.save(partnerProduct);
                        }
                        lowestPrice = null;
                        lowestMRP = null;
                    }
                }
            }
            partnerProductVariantSellerService.saveAll(partnerProductVariants);

            //sending products details to ai server
            ExecutorService executorService = Executors.newSingleThreadExecutor();
            try {
                executorService.submit(() -> partnerProductAISuggestionDtos.forEach(productAISuggestion -> aiProductService.save(productAISuggestion, partnerName)));
            } finally {
                executorService.shutdown();
            }
        }
    }

    private void appendCategoriesName(List<RDCategory> categories, StringBuilder searchKeyword) {
        categories.forEach(category -> {
            searchKeyword.append(" ").append(category.getDisplayName());
        });
    }

    public List<RDCategory> getParentCategoriesRecursively(RDCategory category, String partnerName, List<RDCategory> parentCategories) {
        System.out.println(category.getId() + " name " + category.getDisplayName() + " and " + partnerName);
        // Find the parent category
        if (category.getParentId() != null) {
            Optional<RDCategory> parent = categoryService.findById(category.getParentId());


            // Recursively add parent categories
            if (parent.isPresent()) {
                parentCategories.add(parent.get());
                getParentCategoriesRecursively(parent.get(), partnerName, parentCategories);  // Recursive call for the next parent
            }
        }
        return parentCategories;
    }

    @Override
    public RDPartner findByMobileNumber(String mobileNumber) {
        return partnerRepository.findByMobileNumber(mobileNumber);
    }

    @Override
    public RDPartner findByEmail(String email) {
        return partnerRepository.findByEmail(email);
    }

    @Override
    public RDPartner findByPartner(String partnerName) {
        return partnerRepository.findByPartner(partnerName);
    }

    @Override
    public Page<RDCategoryResponseDto> findAllCategoriesBySellers(List<Long> sellerIds, Integer pageNo, Integer size) {
        return categoryService.findAllCategoriesBySellers(sellerIds, pageNo, size);
    }

    @Override
    public Page<RDPartnerCreationProductResponseDto> findAllProductsByCategoriesAndSellers(RDPartnerCreationProductRequestDto productRequestDto, Integer pageNo, Integer size) {
        return productService.findAllProductsByCategoriesAndSellers(productRequestDto, pageNo, size);
    }

    @Override
    @Cacheable(value = "partner", key = "'domain:'+ #domain")
    public RDPartnerBasicDetailDto findByDomain(String domain) {
        System.out.println("Domain From DB");
        String domainName = getDomainName(domain);
        List<String> otherDomains = List.of(domainName);
        Optional<RDPartner> partnerOptional = partnerRepository.findByDomainOrOtherDomains(domainName, otherDomains);
        if(partnerOptional.isPresent()) {
            RDPartner partner = partnerOptional.get();
            return dataConverter.convertToDto(partner, RDPartnerBasicDetailDto.class);
        }
        throw new RDBaseException("Partner Not Found",HttpStatus.NOT_FOUND.value());
    }

    @Override
    public void deleteById(Long id) {
        Optional<RDPartner> partner = findById(id);
        if (partner.isEmpty()) {
            throw new RDBaseException("User not found", HttpStatus.BAD_REQUEST.value());
        }
        partnerRepository.delete(partner.get());
    }
}