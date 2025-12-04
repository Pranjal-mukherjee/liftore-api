package com.liftore.apis.serviceimpl;

import com.liftore.apis.ai.service.IRDAIProductService;
import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dao.RDProductCatalogueDao;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.category.RDCategoryBasicDataDto;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.partner.RDPartnerCreationProductRequestDto;
import com.liftore.apis.dto.partnerproduct.RDPartnerProductAISuggestionDto;
import com.liftore.apis.dto.product.*;
import com.liftore.apis.dto.seller.RDSellerBasicDataDto;
import com.liftore.apis.dto.seller.RDSellerResponseDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.enums.RDState;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.*;
import com.liftore.apis.service.*;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
public class RDProductService implements IRDProductService {
    private Logger logger = LoggerFactory.getLogger(RDProductService.class);
    private final RDProductRepository productRepository;
    private final RDCategoryService categoryService;
    private final IRDBrandService brandService;
    private final IRDFileService fileService;
    private final IRDAttributeService attributeService;
    private final IRDAttributePropertyService attributePropertyService;
    private final IRDProductVariantService productVariantService;
    private final IRDProductVariantAttributeService productVariantAttributeService;
    private final IRDSellerService sellerService;
    private final IRDProductSellerService productSellerService;
    private final DataConverter dataConverter;
    private final RDProductVariantSpecificationRepository productVariantSpecificationRepository;
    private final RDHeaderService headerService;
    private final RDProductVariantRepository productVariantRepository;
    private final RDPartnerProductVariantSellerRepository partnerProductVariantSellerRepository;
    private final RDProductVariantAttributeRepository productVariantAttributeRepository;
    private final RDProductCatalogueDao productCatalogueDao;
    private final RDPartnerProductRepository partnerProductRepository;
    private final IRDAIProductService aiProductService;
    public RDProductService(RDProductRepository productRepository, RDCategoryService categoryService,
                            IRDBrandService brandService, IRDFileService fileService, IRDAttributeService attributeService,
                            IRDAttributePropertyService attributePropertyService, IRDProductVariantService productVariantService,
                            IRDProductVariantAttributeService productVariantAttributeService, IRDSellerService sellerService,
                            IRDProductSellerService productSellerService, DataConverter dataConverter, RDProductVariantSpecificationRepository productVariantSpecificationRepository, RDHeaderService headerService, RDProductVariantRepository productVariantRepository, RDPartnerProductVariantSellerRepository partnerProductVariantSellerRepository, RDProductVariantAttributeRepository productVariantAttributeRepository, RDProductCatalogueDao productCatalogueDao, RDPartnerProductRepository partnerProductRepository, IRDAIProductService aiProductService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.brandService = brandService;
        this.fileService = fileService;
        this.attributeService = attributeService;
        this.attributePropertyService = attributePropertyService;
        this.productVariantService = productVariantService;
        this.productVariantAttributeService = productVariantAttributeService;
        this.sellerService = sellerService;
        this.productSellerService = productSellerService;
        this.dataConverter = dataConverter;
        this.productVariantSpecificationRepository = productVariantSpecificationRepository;
        this.headerService = headerService;
        this.productVariantRepository = productVariantRepository;
        this.partnerProductVariantSellerRepository = partnerProductVariantSellerRepository;
        this.productVariantAttributeRepository = productVariantAttributeRepository;
        this.productCatalogueDao = productCatalogueDao;
        this.partnerProductRepository = partnerProductRepository;
        this.aiProductService = aiProductService;
    }

    @Override
    public RDProduct save(RDProductRequestDto productDto) {
        // Check if productDto or its variants are null
        if (productDto == null || productDto.getProductVariants() == null) {
            throw new RDBaseException("Variants data is missing", HttpStatus.BAD_REQUEST.value());
        }

        RDProduct product = new RDProduct();
        product.setTitle(productDto.getTitle());
        product.setDescription(productDto.getDescription());
        product.setProductCode(UUID.randomUUID());
        product.setExchangeAvailable(productDto.isExchangeAvailable());
        product.setReturnAvailable(productDto.isReturnAvailable());
        product.setProductTags(productDto.getProductTags());
        product.setOtherInformation(productDto.getOtherInformation());
        product.setRefurbished(productDto.isRefurbished());
        product.setRefurbishedInformation(productDto.getRefurbishedInformation());
        product.setGst(productDto.getGst());
        product.setGender(productDto.getGender());
        product.setReturnCondition(productDto.getReturnCondition());
        product.setExchangeCondition(productDto.getExchangeCondition());
        //saving product details info


        // Validate categoryId
        if (productDto.getCategoryId() == null) {
            throw new RDBaseException("Product Category is missing", HttpStatus.BAD_GATEWAY.value());
        }

        // Find the category by its ID
        Optional<RDCategory> category = categoryService.findById(productDto.getCategoryId());
        if (category.isEmpty()) {
            throw new RDBaseException("Product Category is missing", HttpStatus.BAD_GATEWAY.value());
        }

        product.setMainCategory(category.get());
        List<RDCategory> linkedCategories = new ArrayList<>();
        linkedCategories = categoryService.getParentHierarchy(linkedCategories, category.get());
        // Find the brand by its ID

        Optional<RDBrand> brand = CommonUtils.isValidLong(productDto.getBrandId()) ? brandService.findById(productDto.getBrandId()) : Optional.empty();
        // Set exchange and return availability
        brand.ifPresent(rdBrand -> product.setBrand(CommonUtils.saveUpdateList(product.getBrand(), rdBrand)));
        product.setExchangeAvailable(productDto.isExchangeAvailable());
        product.setReturnAvailable(productDto.isReturnAvailable());
        RDState state = RDState.DRAFT; // Default state

        String stateString = productDto.getState();
        if (CommonUtils.isValidString(stateString)) {
            try {
                state = RDState.valueOf(stateString.toUpperCase());
            } catch (IllegalArgumentException e) {
                state = RDState.DRAFT;
            }
        }
        product.setState(state);

        // Save the product entity
        RDProduct finalProduct = productRepository.save(product);
        // Map and save each product category
        //linkedCategories.forEach(cat -> cat.setProduct(products));
        product.setCategories(linkedCategories);
        AtomicReference<RDFile> tempVariantMainImage = new AtomicReference<>();
        // Map and save each product variant
        List<RDProductVariant> variants = productDto.getProductVariants().stream()
                .filter(variantDto -> CommonUtils.isValidString(variantDto.getTitle()))
                .map(variantDto -> {
                    // Create a new RDProductVariant entity
                    RDProductVariant variant = new RDProductVariant();

                    variant.setPackageLength(variantDto.getPackageLength());
                    variant.setPackageHeight(variantDto.getPackageHeight());
                    variant.setPackageBreadth(variantDto.getPackageBreadth());
                    variant.setProduct(finalProduct);
                    variant.setTitle(variantDto.getTitle());
                    variant.setDescription(variantDto.getDescription());
                    variant.setPrice(variantDto.getPrice());
                    variant.setAgeGroup(variantDto.getAgeGroup());
                    variant.setMrp(variantDto.getMrp());
                    variant.setShippingWeight(variantDto.getShippingWeight());
                    variant.setSellerPrice(variantDto.getSellerPrice());
                    if (variantDto.getDiscountPercentage() != null) {
                        variant.setDiscountPercentage(variantDto.getDiscountPercentage());
                    }

                    variant.setSmallDescription(variantDto.getSmallDescription());
                    // Save main image if present
                    if (CommonUtils.isValidString(variantDto.getMainImage())) {
                        variant.setMainImage(fileService.checkAndUpdateFileList(variant.getMainImage(), variantDto.getMainImage()));
                        if (variant.getMainImage().size() == 1) {
                            tempVariantMainImage.set(variant.getMainImage().get(0));
                        }
                    } else {
                        variant.setMainImage(null);
                    }

                    // Save other images if present
                    if (CommonUtils.isValidString(variantDto.getProductImages())) {
                        variant.setProductImages(fileService.checkAndUpdateFileList(variant.getProductImages(), variantDto.getProductImages()));
                    } else {
                        variant.setProductImages(null);
                    }

                    productVariantService.save(variant);
//                    if(variantDto.getProductDetails() != null) {
//                        RDProductVariantDetails productDetails = new RDProductVariantDetails();
//                        RDProductDetailsRequestDto productDetailsRequestDto = variantDto.getProductDetails();
//                        productDetails.setVariantId(variant.getId());
//                        productDetails.setMaterial(productDetailsRequestDto.getMaterial());
//                        productDetails.setProductWeight(productDetailsRequestDto.getProductWeight());
//                        productDetails.setWarranty(productDetailsRequestDto.getWarranty());
//                        productDetails.setShippingTime(productDetailsRequestDto.getShippingTime());
//
//                        productDetailsService.save(productDetails);
//                    }

                    if (variantDto.getProductVariantAttributes() != null) {
                        // Set attributes and their properties for the variant
                        List<RDProductVariantAttribute> productVariantAttributes = variantDto.getProductVariantAttributes()
                                .stream().
                                filter(productAttributeDto -> CommonUtils.isValidLong(productAttributeDto.getAttributeId()))
                                .map(productAttributeDto -> {
                                    RDProductVariantAttribute productVariantAttribute = new RDProductVariantAttribute();
                                    Optional<RDAttribute> attribute = attributeService.findById(productAttributeDto.getAttributeId());
                                    List<RDAttribute> attributes = new ArrayList<>();
                                    if (attribute.isPresent()) {
                                        attributes.add(attribute.get());
                                        productVariantAttribute.setAttributes(attributes);
                                    }
                                    Long propertyId = productAttributeDto.getAttributePropertyId();
                                    if (CommonUtils.isValidLong(propertyId)) {
                                        Optional<RDAttributeProperty> attributeProperty = attributePropertyService.findById(propertyId);
                                        List<RDAttributeProperty> attributeProperties = new ArrayList<>();
                                        if (attributeProperty.isPresent()) {
                                            attributeProperties.add(attributeProperty.get());
                                            productVariantAttribute.setAttributeProperties(attributeProperties);
                                        }
                                    }

                                    productVariantAttribute.setProductVariant(variant);
                                    productVariantAttribute.setAttributeValue(productAttributeDto.getAttributeValue());
                                    productVariantAttributeService.save(productVariantAttribute);
                                    return productVariantAttribute;
                                }).collect(Collectors.toList());

                        variant.setProductVariantAttributes(productVariantAttributes);

                        //product variant attributes setting ended

                        //seller setting started for variatn
                        Set<Long> sellerIds = variantDto.getSellers();
                        List<RDProductSeller> productSellers = new ArrayList<>();

                        if (sellerIds != null && !sellerIds.isEmpty()) {
                            logger.info("Total sellers " + sellerIds);
                            for (long sellerId : sellerIds) {
                                RDSeller seller = sellerService.findById(sellerId);
                                if (seller != null) {
                                    logger.info("Sellers exist");
                                    RDProductSeller productSeller = new RDProductSeller();
                                    productSeller.setProductId(finalProduct.getId());
                                    productSeller.setSellerId(seller.getId());
                                    productSeller.setPrice(variantDto.getPrice());
                                    productSeller.setVariantId(variant.getId());
                                    productSeller.setQuantity(variantDto.getQuantity());
                                    productSeller = productSellerService.save(productSeller);
                                    productSellers.add(productSeller);
                                    logger.debug(productSellers.toString());
                                }
                            }
                        }
                        if (productSellers != null && productSellers.isEmpty()) {
                            productSellers = null;
                        }
                        variant.setSellers(productSellers);
                        //seller setting end

                        //variant specification listing
                        List<RDProductVariantSpecification> productVariantSpecifications = variantDto.getVariantSpecifications()
                                .stream().map(
                                        variantSpecification -> {
                                            RDProductVariantSpecification productVariantSpecification = new RDProductVariantSpecification();
                                            productVariantSpecification.setVariantKey(variantSpecification.getVariantKey());
                                            productVariantSpecification.setVariantValue(variantSpecification.getVariantValue());
                                            productVariantSpecification.setProductVariant(variant);
                                            return productVariantSpecification;
                                        }
                                ).collect(Collectors.toList());
                        variant.setVariantSpecifications(productVariantSpecifications);
                        //end

                        // variant feature
                        variant.setVariantFeatures(variantDto.getVariantFeatures());

                        //end
                        productVariantService.save(variant);

                    }
                    return variant;
                }).collect(Collectors.toList());

        // Associate the variants with the product
        product.setVariants(variants);
        RDFile mainImage = fileService.save(productDto.getMainImage());
        if (mainImage == null) {
            mainImage = tempVariantMainImage.get();
        }
        product.setMainImage(mainImage);
        // Save the product with its variants
        productRepository.save(product);
        return product;
    }

    @Override
    public RDProduct save(RDProduct product) {
        return productRepository.save(product);
    }

    @Override
    public Optional<RDProduct> findById(long id) {
        return productRepository.findById(id);
    }

    @Override
    public List<Long> productsByCategory(long categoryId) {
        return productRepository.findByCategory(categoryId);
    }

    @Override
    public List<RDProductCategoryDto> findAllProductCategories() {
        return productRepository.findAllProductCategories();
    }

    @Override
    public RDProduct findByProductCode(UUID productCode) {
        return productRepository.findByProductCode(productCode);
    }

    @Override
    public Page<RDProduct> findAll(Integer pageNo, Integer size, String searchString, List<Long> sellerIds) {
        String search = null;
        if (CommonUtils.isValidString(searchString)) {
            search = "%" + searchString + "%";
        }
        return productCatalogueDao.findAllProductsForAdmin(pageNo, size, search, sellerIds);
    }

    @Override
    public List<Long> findAllProductsByCategoriesAndSellers(List<Long> sellerIds, List<Long> categoryIds) {
        return productRepository.findAllProductsByCategoriesAndSellers(sellerIds, categoryIds);
    }


    @Override
    public Page<RDPartnerCreationProductResponseDto> findAllProductsByCategoriesAndSellers(RDPartnerCreationProductRequestDto productRequestDto, Integer pageNo, Integer size) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        Page<Object[]> productObjects = productRepository.findAllProductsByCategoriesAndSellersNative(productRequestDto.getSellerIds(), productRequestDto.getCategoryIds(), pageable);
        List<RDPartnerCreationProductResponseDto> productByCategoryAndSellerList = new ArrayList<>();
        if (productObjects != null) {
            for (Object[] productObject : productObjects) {
                Long productId = (Long) productObject[0];
                Long sellerId = (Long) productObject[1];

                Optional<RDProduct> productEntity = productRepository.findById(productId);
                if (productEntity.isPresent()) {
                    RDSeller seller = sellerService.findById(sellerId);
                    if (seller == null) continue;
                    RDPartnerCreationProductResponseDto productResponseDto = new RDPartnerCreationProductResponseDto();
                    RDProduct product = productEntity.get();
                    productResponseDto.setProductId(productId);
                    productResponseDto.setTitle(product.getTitle());
                    productResponseDto.setSeller(dataConverter.convertToDto(seller, RDSellerResponseDto.class));
                    productResponseDto.setSmallDescription(product.getSmallDescription());
                    productResponseDto.setCategory(dataConverter.convertToDto(product.getMainCategory(), RDCategoryBasicDataDto.class));
                    productResponseDto.setMainImage(dataConverter.convertToDto(product.getMainImage(), RDFileDto.class));
                    productByCategoryAndSellerList.add(productResponseDto);
                }
            }
            return new PageImpl<>(productByCategoryAndSellerList, pageable, productObjects.getTotalElements());
        }
        return new PageImpl<>(productByCategoryAndSellerList, pageable, 0);
    }

    @Override
    @Transactional
    @Caching(
            put = { @CachePut(value = "products", key = "#id") },
            evict = {@CacheEvict(value = "products", allEntries = true),
                    @CacheEvict(value = "partner", allEntries = true),
                    @CacheEvict(value = "partnerDetails", allEntries = true) }
    )
    public RDProductResponseDto update(Long id, RDProductRequestDto productDto) {
        // Check if productDto or its variants are null
        if (productDto == null || productDto.getProductVariants() == null || !CommonUtils.isValidLong(id)) {
            throw new RDBaseException("Invalid data for id: " + id, HttpStatus.BAD_REQUEST.value());
        }

        // Create a new RDProduct entity if does not exist and set its basic attributes
        Optional<RDProduct> existingProduct = productRepository.findById(id);
        if (existingProduct.isEmpty()) {
            throw new RDBaseException("Bad Request. Product does not exits with given id: " + id, HttpStatus.NOT_FOUND.value());
        }
        //common section
        RDProduct product = existingProduct.get();
        product.setTitle(productDto.getTitle());
        product.setDescription(productDto.getDescription());
        product.setExchangeAvailable(productDto.isExchangeAvailable());
        product.setReturnAvailable(productDto.isReturnAvailable());
        product.setProductTags(productDto.getProductTags());
        product.setOtherInformation(productDto.getOtherInformation());
        product.setRefurbished(productDto.isRefurbished());
        product.setRefurbishedInformation(productDto.getRefurbishedInformation());
        product.setGst(productDto.getGst());
        product.setSmallDescription(productDto.getSmallDescription());
        product.setReturnCondition(productDto.getReturnCondition());
        product.setExchangeCondition(productDto.getExchangeCondition());
        List<Long> productVariantIds = new ArrayList<>(product.getVariants().stream().map(variant -> {
            return variant.getId();
        }).toList());
        if (RDState.DRAFT.equals(product.getState())) {
            if ("LIVE".equals(productDto.getState())) {
                product.setState(RDState.LIVE);
            }
        }
        // Find the brand by its ID
        Optional<RDBrand> brand = CommonUtils.isValidLong(productDto.getBrandId()) ? brandService.findById(productDto.getBrandId()) : Optional.empty();
        RDFile mainImage = fileService.save(productDto.getMainImage());
        if (mainImage != null) {
            product.setMainImage(mainImage);
        }

        // Set exchange and return availability
        brand.ifPresent(rdBrand -> product.setBrand(CommonUtils.saveUpdateList(product.getBrand(), rdBrand)));
        List<RDProductVariant> variants = productDto.getProductVariants().stream()
                .filter(variantDto -> CommonUtils.isValidString(variantDto.getTitle()))
                .map(variantDto -> {
                    // Create a new RDProductVariant entity
                    Long variantId = variantDto.getVariantId();
                    boolean isNewVariant = false;

                    Optional<RDProductVariant> existingVariant = CommonUtils.isValidLong(variantDto.getVariantId()) ? productVariantService.findById(variantId) : Optional.empty();

                    RDProductVariant variant = null;
                    if (existingVariant.isPresent()) {
                        variant = existingVariant.get();
                    } else {
                        isNewVariant = true;
                        variant = new RDProductVariant();
                    }
                    variant.setDiscountPercentage(variantDto.getDiscountPercentage());
                    // Save main image if present
                    String variableMainImage = variantDto.getMainImage();
                    if (CommonUtils.isValidString(variableMainImage)) {
                        variant.setMainImage(fileService.checkAndUpdateFileList(variant.getMainImage(), variableMainImage));
                    } else {
                        if (variant.getMainImage() != null) {
                            variant.getMainImage().clear();
                        }
                    }
                    productVariantService.save(variant);
                    if (isNewVariant) {
                        productVariantIds.add(variant.getId());
                        variantDto.setVariantId(variant.getId());
                    }

                    // Save other images if present
                    if (CommonUtils.isValidString(variantDto.getProductImages())) {
                        variant.setProductImages(fileService.checkAndUpdateFileList(variant.getProductImages(), variantDto.getProductImages()));
                    } else {
                        if (variant.getProductImages() != null) {
                            variant.getProductImages().clear();
                        }
                    }

                    productVariantService.save(variant);
                    List<RDProductVariantSpecification> existingVariantSpecification = variant.getVariantSpecifications();

// Convert the updated list to a map for easy lookup
                    RDProductVariant finalVariant = variant;
                    Map<String, RDProductVariantSpecification> updatedSpecificationsMap = variantDto.getVariantSpecifications().stream()
                            .filter(variantSpec -> variantSpec.getVariantKey() != null && variantSpec.getVariantValue() != null)
                            .map(variantSpec -> {
                                RDProductVariantSpecification specification = productVariantSpecificationRepository
                                        .findByVariantKeyAndVariantId(variantSpec.getVariantKey(), variantId)
                                        .orElse(new RDProductVariantSpecification()); // Create new if not exists

                                specification.setVariantKey(variantSpec.getVariantKey());
                                specification.setVariantValue(variantSpec.getVariantValue());
                                specification.setProductVariant(finalVariant);
                                return specification;
                            })
                            .collect(Collectors.toMap(RDProductVariantSpecification::getVariantKey, spec -> spec, (existing, replacement) -> replacement));

// Find specifications to remove (existing but not in updated)
                    if (existingVariantSpecification != null) {

                        List<RDProductVariantSpecification> specsToRemove = existingVariantSpecification.stream()
                                .filter(existingSpec -> !updatedSpecificationsMap.containsKey(existingSpec.getVariantKey()))
                                .collect(Collectors.toList());

// Remove outdated specifications
                        if (!specsToRemove.isEmpty()) {
                            productVariantSpecificationRepository.deleteAll(specsToRemove);
                        }
                    }
                    // Save the updated list of specifications
                    List<RDProductVariantSpecification> productVariantSpecifications = new ArrayList<>(updatedSpecificationsMap.values());
                    productVariantSpecificationRepository.saveAll(productVariantSpecifications);
                    variant.setVariantSpecifications(productVariantSpecifications);
                    productVariantService.save(variant);

                    return variant;
                }).collect(Collectors.toList());


        product.setVariants(variants);
        productRepository.save(product);
        // if (RDState.DRAFT.equals(product.getState())) {
        return dataConverter.convertToDto(updateLive(product, productDto, productVariantIds),RDProductResponseDto.class);
//        } else {
//            return updateDraft(product);
//        }
    }
//
//    @Transactional
//    protected RDProduct updateDraft(RDProduct product) {
//        product.getVariants().forEach(variant -> {
//            variant.setVisibility(false);
//            variant.getProductVariantAttributes().forEach(productVariantAttribute -> {
//                productVariantAttribute.setVisibility(false);
//                productVariantAttributeService.save(productVariantAttribute);
//            });
//            productVariantService.save(variant);
//        });
//        product.getMainCategory().setVisibility(false);
//        product.getCategories().forEach(category -> {
//            category.setVisibility(false);
//            categoryService.save(category);
//        });
//        productRepository.save(product);
//        return product;
//    }

    @Transactional
    protected RDProduct updateLive(RDProduct product, RDProductRequestDto productDto, List<Long> productVariantIds) {
        // Validate categoryId
        if (productDto.getCategoryId() == null) {
            throw new RDBaseException("Product Category is missing", HttpStatus.BAD_GATEWAY.value());
        }
        RDProduct finalProduct;
        // if category changes then update it
        if (!Objects.equals(product.getMainCategory().getId(), productDto.getCategoryId())) {
            Optional<RDCategory> category = categoryService.findById(productDto.getCategoryId());
            if (category.isEmpty()) {
                throw new RDBaseException("Product Category is missing", HttpStatus.BAD_GATEWAY.value());
            }
            //update new original category inside partnerproductvariantseller

            partnerProductVariantSellerRepository.updateMainCategoryForProduct(product.getId(), productDto.getCategoryId());


            if (product.getMainCategory() != null && !product.getMainCategory().getId().equals(category.get().getId())) {
                product.setMainCategory(category.get());
                List<RDCategory> linkedCategories = new ArrayList<>();
                linkedCategories = categoryService.getParentHierarchy(linkedCategories, category.get());
                // Map and save each product category
                //linkedCategories.forEach(cat -> cat.setProduct(products));
                if (product.getCategories() != null) {
                    product.getCategories().clear();
                }
                product.setCategories(linkedCategories);
            }
            // Save the product entity
            finalProduct = productRepository.save(product);
        } else {
            finalProduct = product;
        }

        //update product Details
        List<RDProductVariant> variants = updateProductVariants(product, productDto, productVariantIds, finalProduct);

        // Associate the variants with the product
        product.setVariants(variants);
        // Save the product with its variants
        productRepository.save(product);
        return product;
    }


    @NotNull
    private List<RDProductVariant> updateProductVariants(RDProduct product, RDProductRequestDto productDto, List<Long> productVariantIds, RDProduct finalProduct) {

        List<RDPartnerProductVariantSeller> partnerProductVariantSellers = new ArrayList<>();

        StringBuilder tempSearchKeyword = new StringBuilder();

        if (product.getBrand() != null && !product.getBrand().isEmpty()) {
            tempSearchKeyword.append(product.getBrand().getFirst().getName()).append(" ");
        }

        //append categories name in keyword
        product.getCategories().forEach(category -> {
            tempSearchKeyword.append(" ").append(category.getDisplayName());
        });

        List<RDProductVariant> variants = productDto.getProductVariants().stream()
                .filter(variantDto -> CommonUtils.isValidString(variantDto.getTitle()))
                .map(variantDto -> {

                    StringBuilder searchKeyword = new StringBuilder();

                    searchKeyword = tempSearchKeyword;

                    // Create a new RDProductVariant entity
                    Long variantId = variantDto.getVariantId();

                    RDPartnerProductVariantSeller partnerProductVariantSeller = new RDPartnerProductVariantSeller();
                    productVariantIds.remove(variantId);
                    Optional<RDProductVariant> existingVariant = CommonUtils.isValidLong(variantDto.getVariantId()) ? productVariantService.findById(variantId) : Optional.empty();

                    RDProductVariant variant = existingVariant.orElseGet(RDProductVariant::new);
                    variant.setProduct(finalProduct);
                    if (!Objects.equals(variant.getTitle(), variantDto.getTitle())) {
                        variant.setTitle(variantDto.getTitle());
                    }
                    if (!Objects.equals(variant.getDescription(), variantDto.getDescription())) {
                        variant.setDescription(variantDto.getDescription());
                    }

                    if (!Objects.equals(variant.getPrice(), variantDto.getPrice())) {
                        variant.setPrice(variantDto.getPrice());
                    }

                    if (!Objects.equals(variant.getDiscountPercentage(), variantDto.getDiscountPercentage())) {
                        variant.setDiscountPercentage(variantDto.getDiscountPercentage());
                    }

                    if (!Objects.equals(variant.getSmallDescription(), variantDto.getSmallDescription())) {
                        variant.setSmallDescription(variantDto.getSmallDescription());
                    }

                    if (!Objects.equals(variant.getAgeGroup(), variantDto.getAgeGroup())) {
                        variant.setAgeGroup(variantDto.getAgeGroup());
                    }

                    if (!Objects.equals(variant.getMrp(), variantDto.getMrp())) {
                        variant.setMrp(variantDto.getMrp());
                    }

                    if (!Objects.equals(variant.getShippingWeight(), variantDto.getShippingWeight())) {
                        variant.setShippingWeight(variantDto.getShippingWeight());
                    }

                    if (!Objects.equals(variant.getPackageLength(), variantDto.getPackageLength())) {
                        variant.setPackageLength(variantDto.getPackageLength());
                    }

                    if (!Objects.equals(variant.getPackageHeight(), variantDto.getPackageHeight())) {
                        variant.setPackageHeight(variantDto.getPackageHeight());
                    }

                    if (!Objects.equals(variant.getPackageBreadth(), variantDto.getPackageBreadth())) {
                        variant.setPackageBreadth(variantDto.getPackageBreadth());
                    }

                    if (!Objects.equals(variant.getSellerPrice(), variantDto.getSellerPrice())) {
                        variant.setSellerPrice(variantDto.getSellerPrice());
                    }

                    partnerProductVariantSeller.setPrice(variantDto.getPrice());
                    partnerProductVariantSeller.setMrp(variantDto.getMrp());
                    partnerProductVariantSeller.setSellerPriceAmount(variantDto.getSellerPrice());
                    partnerProductVariantSeller.setQuantity(variantDto.getQuantity());

                    productVariantService.save(variant);
                    // Save other images if present
                    if (CommonUtils.isValidString(variantDto.getProductImages())) {
                        variant.setProductImages(fileService.checkAndUpdateFileList(variant.getProductImages(), variantDto.getProductImages()));
                    } else {
                        if (variant.getProductImages() != null) {
                            variant.getProductImages().clear();
                        }
                    }

                    productVariantService.save(variant);

                    searchKeyword.append(" ").append(product.getTitle());
                    searchKeyword.append(" ").append(variant.getTitle());
                    searchKeyword.append(" ").append(variant.getPrice());
                    if (CommonUtils.isValidString(product.getProductTags())) {
                        searchKeyword.append(" ").append(product.getProductTags());
                    }

                    if (variantDto.getProductVariantAttributes() != null) {
                        StringBuilder finalSearchKeyword = searchKeyword;
                        List<RDProductVariantAttribute> productVariantAttributes = variantDto.getProductVariantAttributes()
                                .stream().
                                filter(productAttributeDto ->
                                        CommonUtils.isValidLong(productAttributeDto.getAttributeId()))
                                .map(productAttributeDto -> {
                                    RDProductVariantAttribute productVariantAttribute = getProductVariantAttribute(productAttributeDto.getAttributeId(), variant.getProductVariantAttributes());
                                    if (productVariantAttribute == null) {
                                        productVariantAttribute = new RDProductVariantAttribute();
                                    }
                                    Optional<RDAttribute> attribute = attributeService
                                            .findById(productAttributeDto.getAttributeId());
                                    List<RDAttribute> attributes = new ArrayList<>();
                                    if (attribute.isPresent()) {
                                        attributes.add(attribute.get());
                                        productVariantAttribute.setAttributes(attributes);
                                    }
                                    Long propertyId = productAttributeDto.getAttributePropertyId();
                                    if (CommonUtils.isValidLong(propertyId)) {
                                        Optional<RDAttributeProperty> attributeProperty = attributePropertyService.findById(propertyId);
                                        List<RDAttributeProperty> attributeProperties = new ArrayList<>();
                                        if (attributeProperty.isPresent()) {
                                            RDAttributeProperty attributePropertyAttribute = attributeProperty.get();
                                            if (productAttributeDto.getAttributeId() == 1) {
                                                partnerProductVariantSeller.setAttributeColorId(attributePropertyAttribute.getId());
                                                partnerProductVariantSeller.setAttributeColorName(attributePropertyAttribute.getName());
                                                finalSearchKeyword.append(" ").append(attributePropertyAttribute.getName());
                                            } else if (productAttributeDto.getAttributeId() == 2) {
                                                partnerProductVariantSeller.setAttributeSizeId(attributePropertyAttribute.getId());
                                                partnerProductVariantSeller.setAttributeSizeName(attributePropertyAttribute.getName());
                                                finalSearchKeyword.append(" ").append(attributePropertyAttribute.getName());
                                            }
                                            attributeProperties.add(attributePropertyAttribute);
                                            productVariantAttribute.setAttributeProperties(attributeProperties);
                                        }
                                    } else {
                                        if (CommonUtils.isValidString(productVariantAttribute.getAttributeValue())) {
                                            finalSearchKeyword.append(" ").append(productVariantAttribute.getAttributeValue());
                                        }
                                    }

                                    productVariantAttribute.setProductVariant(variant);
                                    productVariantAttribute.setAttributeValue(productAttributeDto.getAttributeValue());
                                    partnerProductVariantSeller.setAttributeValue(productAttributeDto.getAttributeValue());
                                    productVariantAttributeService.save(productVariantAttribute);
                                    return productVariantAttribute;
                                }).collect(Collectors.toList());

                        variant.setProductVariantAttributes(productVariantAttributes);
                        productVariantService.save(variant);
                        Set<Long> sellerIds = variantDto.getSellers();


                        if (sellerIds != null && !sellerIds.isEmpty()) {
                            List<RDProductSeller> productSellers = new ArrayList<>();
                            logger.info("Total sellers " + sellerIds);
                            for (long sellerId : sellerIds) {
                                RDSeller seller = sellerService.findById(sellerId);
                                if (seller != null) {
                                    logger.info("Sellers exist");
                                    RDProductSeller productSeller = new RDProductSeller();
                                    productSeller.setProductId(finalProduct.getId());
                                    productSeller.setSellerId(seller.getId());
                                    productSeller.setPrice(variantDto.getPrice());
                                    productSeller.setVariantId(variant.getId());
                                    productSeller.setQuantity(variantDto.getQuantity());
                                    partnerProductVariantSeller.setQuantity(variantDto.getQuantity());
                                    productSeller = productSellerService.save(productSeller);
                                    productSellers.add(productSeller);
                                    logger.debug(productSellers.toString());

                                    partnerProductVariantSeller.setSellerId(sellerId);
                                }
                            }
                            if (productSellers != null && productSellers.isEmpty()) {
                                productSellers = null;
                            }
                            variant.setSellers(productSellers);
                        }
                        if (variant.getVariantFeatures() != null && !variant.getVariantFeatures().isEmpty()) {
                            variant.getVariantFeatures().clear();
                        }
                        // variant feature
                        variant.setVariantFeatures(variantDto.getVariantFeatures());
                        //end
                        productVariantService.save(variant);
                        partnerProductVariantSeller.setVariantId(variant.getId());
                        partnerProductVariantSeller.setProductId(finalProduct.getId());

                        partnerProductVariantSeller.setSearchKeyword(searchKeyword.toString());
                        partnerProductVariantSeller.setOriginalCategoryId(product.getMainCategory().getId());
                        partnerProductVariantSeller.setGender(product.getGender());
                        partnerProductVariantSellers.add(partnerProductVariantSeller);

                    } else {
                        variant.getProductVariantAttributes().clear();
                    }
                    return variant;
                }).collect(Collectors.toList());


        //save all partnerproductvariantseller for this variant
        savePartnerProductVariantSellersList(product, partnerProductVariantSellers);

        if (!productVariantIds.isEmpty()) {
            productVariantIds.forEach(productVariantId -> {
                Optional<RDProductVariant> variant = productVariantRepository.findById(productVariantId);
                if (variant.isPresent()) {
                    RDProductVariant productVariant = variant.get();
                    productVariant.setVisibility(false);
                    partnerProductVariantSellerRepository.deleteAllByVariantId(productVariant.getId());
                    productVariantService.save(productVariant);
                }
            });
        }
        return variants;
    }

    private RDProductVariantAttribute getProductVariantAttribute(long attributeId, List<RDProductVariantAttribute> productVariantAttributes) {
        if (productVariantAttributes == null || productVariantAttributes.isEmpty()) {
            productVariantAttributes = new ArrayList<>();
            return null;
        }
        return productVariantAttributes.stream()
                .filter(variantAttribute -> attributeId == variantAttribute.getAttributes().getFirst().getId())
                .findFirst() // Get the first match
                .orElse(null); // Return null if no match is found
    }


    private void savePartnerProductVariantSellersList(RDProduct product, List<RDPartnerProductVariantSeller> partnerProductVariantSellers) {
        List<RDPartnerProduct> partnerProducts = partnerProductRepository.findAllByProductId(product.getId());

        if (partnerProducts != null && !partnerProducts.isEmpty()) {
            for (RDPartnerProductVariantSeller productSeller : partnerProductVariantSellers) {
                for (RDPartnerProduct partnerProduct : partnerProducts) {
                    RDPartnerProductVariantSeller existingVariantSeller =
                            partnerProductVariantSellerRepository.findByProductIdAndVariantIdAndPartnerAndSellerId(
                                    productSeller.getProductId(),
                                    productSeller.getVariantId(),
                                    partnerProduct.getPartner(),
                                    productSeller.getSellerId());

                    if (existingVariantSeller == null) {
                        // Clone new object for fresh insert
                        RDPartnerProductVariantSeller newSeller = cloneForInsert(productSeller);
                        newSeller.setPartner(partnerProduct.getPartner());
                        partnerProductVariantSellerRepository.save(newSeller);
                    } else {
                        copyNonIdentityFields(productSeller, existingVariantSeller);
                        partnerProductVariantSellerRepository.save(existingVariantSeller);
                    }
                }
            }
        }
    }

    private RDPartnerProductVariantSeller cloneForInsert(RDPartnerProductVariantSeller original) {
        RDPartnerProductVariantSeller copy = new RDPartnerProductVariantSeller();
        copy.setProductId(original.getProductId());
        copy.setVariantId(original.getVariantId());
        copy.setPrice(original.getPrice());
        copy.setMrp(original.getMrp());
        copy.setSellerPriceAmount(original.getSellerPriceAmount());
        copy.setGSTIncluded(original.isGSTIncluded());
        copy.setDiscountPercentage(original.getDiscountPercentage());
        copy.setQuantity(original.getQuantity());
        copy.setSellerId(original.getSellerId());
        copy.setAttributeColorId(original.getAttributeColorId());
        copy.setAttributeSizeId(original.getAttributeSizeId());
        copy.setAttributeValue(original.getAttributeValue());
        copy.setAttributeColorName(original.getAttributeColorName());
        copy.setAttributeSizeName(original.getAttributeSizeName());
        copy.setOriginalCategoryId(original.getOriginalCategoryId());
        copy.setSearchKeyword(original.getSearchKeyword());
        copy.setGender(original.getGender());
        return copy;
    }

    private void copyNonIdentityFields(RDPartnerProductVariantSeller source, RDPartnerProductVariantSeller target) {
        target.setProductId(source.getProductId());
        target.setVariantId(source.getVariantId());
        target.setPrice(source.getPrice());
        target.setMrp(source.getMrp());
        target.setSellerPriceAmount(source.getSellerPriceAmount());
        target.setGSTIncluded(source.isGSTIncluded());
        target.setDiscountPercentage(source.getDiscountPercentage());
        target.setQuantity(source.getQuantity());
        target.setSellerId(source.getSellerId());
        target.setAttributeColorId(source.getAttributeColorId());
        target.setAttributeSizeId(source.getAttributeSizeId());
        target.setAttributeColorName(source.getAttributeColorName());
        target.setAttributeSizeName(source.getAttributeSizeName());
        target.setAttributeValue(source.getAttributeValue());
        target.setOriginalCategoryId(source.getOriginalCategoryId());
        target.setSearchKeyword(source.getSearchKeyword());
        target.setGender(source.getGender());
    }

    @Override
    public List<RDProductVariant> getProductVariantsForReturnAndExchangeProcess(Long productId) {
        RDProduct product = productRepository.findByIdAndPartner(productId, headerService.getPartner());
        return product.getVariants();
    }

    @Override
    @Cacheable(value = "products")
    public RDProductResponseDto findProductDtoById(Long id) {
        System.out.println("Fetching products from db");
        Optional<RDProduct> productOptional = findById(id);
        if (productOptional.isPresent()) {
            RDProduct product = productOptional.get();
            if (product.getVariants() == null || product.getVariants().isEmpty()) {
                return dataConverter.convertToDto(product, RDProductResponseDto.class);
            }
            RDSeller seller = sellerService.findById(product.getVariants().getFirst().getSellers().getFirst().getSellerId());
            if (seller != null) {
                RDProductResponseDto productResponseDto = dataConverter.convertToDto(product, RDProductResponseDto.class);
                RDSellerBasicDataDto sellerDetail = new RDSellerBasicDataDto(seller.getId(), seller.getFirstName(), seller.getLastName());
                productResponseDto.getVariants().forEach(variant -> {
                    variant.getSellers().forEach(variantSeller -> {
                        variantSeller.setSeller(sellerDetail);
                    });
                });
                return productResponseDto;

            }
        }
        throw new RDBaseException("Product Or Seller Not Found",HttpStatus.NOT_FOUND.value());
    }

    @Override
    public void updateCategoryProductMapping() {
        List<RDProduct> products = productRepository.findAll();
        products.forEach(product -> {
            List<RDCategory> presentCategories = product.getCategories();
            RDCategory mainCategory = product.getMainCategory();
            List<RDCategory> allCategories = categoryService.getParentHierarchy(new ArrayList<>(), mainCategory);

            if (allCategories != null && !allCategories.isEmpty()) {
                if (presentCategories != null && !presentCategories.isEmpty()) {
                    allCategories.forEach(productCategory -> {
                        if (!presentCategories.contains(productCategory)) {
                            presentCategories.add(productCategory);
                        }

                    });
                    product.setCategories(presentCategories);
                } else {
                    product.setCategories(allCategories);
                }
            }

            productRepository.save(product);
        });
    }

    @Override
    public void addBulkPartnerProducts() {
        List<RDPartnerProduct> partnerProducts = partnerProductRepository.findAll();
        partnerProducts.forEach(partnerProduct -> {
            RDPartnerProductAISuggestionDto partnerProductAISuggestionDto = new RDPartnerProductAISuggestionDto();
            Long productId = partnerProduct.getProductId();
            Optional<RDProduct> productOptional = productRepository.findById(productId);
            if (productOptional.isPresent()) {
                RDProduct product = productOptional.get();
                partnerProductAISuggestionDto.setProduct(product);
                partnerProductAISuggestionDto.setPartnerProductId(partnerProduct.getId());
                aiProductService.save(partnerProductAISuggestionDto,partnerProduct.getPartner());

            }
        });
    }
}