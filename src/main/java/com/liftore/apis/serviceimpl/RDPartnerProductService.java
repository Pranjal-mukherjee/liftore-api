package com.liftore.apis.serviceimpl;

import com.liftore.apis.ai.service.IRDAIProductService;
import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dao.RDPartnerProductDao;
import com.liftore.apis.dao.RDProductCatalogueDao;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.category.RDCategoryInformationDto;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.partner.RDPartnerRequestDto;
import com.liftore.apis.dto.partnerproduct.RDPartnerProductAISuggestionDto;
import com.liftore.apis.dto.partnerproduct.RDPartnerProductBulkImportDto;
import com.liftore.apis.dto.partnerproduct.RDPartnerProductRequestDto;
import com.liftore.apis.dto.product.RDMenuBuilderProductDto;
import com.liftore.apis.dto.product.RDProductBasicInfoDto;
import com.liftore.apis.dto.product.RDProductDetailDto;
import com.liftore.apis.dto.product.RDProductSellerResponseDto;
import com.liftore.apis.dto.seller.RDSellerBasicDataDto;
import com.liftore.apis.dto.variant.RDProductVariantResponseDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.enums.RDImportType;
import com.liftore.apis.enums.RDPage;
import com.liftore.apis.enums.RDProductListType;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.*;
import com.liftore.apis.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.jetbrains.annotations.Nullable;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RDPartnerProductService implements IRDPartnerProductService {
    private final RDPartnerProductRepository partnerProductRepository;
    private final IRDPartnerService partnerService;
    private final IRDProductService productService;
    private final DataConverter dataConverter;
    private final IRDCategoryService categoryService;
    private final RDHeaderService headerService;
    private final IRDProductVariantService productVariantService;
    private final RDPartnerProductVariantSellerRepository partnerProductVariantSellerRepository;
    private final IRDMenuBuilderService menuBuilderService;
    private final RDProductCatalogueDao productCatalogueDao;
    private final IRDSellerService sellerService;
    private final IRDProductListCustomizationService pageLayoutCustomizationService;
    private final RDPartnerProductDao partnerProductDao;
    private final IRDAIProductService aiProductService;
    private final RDCategoryRepository categoryRepository;
    private final RedisTemplate<String,String> redisTemplate;
    public RDPartnerProductService(RDPartnerProductRepository partnerProductRepository, @Lazy IRDPartnerService partnerService,
                                   IRDProductService productService, DataConverter dataConverter,
                                   IRDCategoryService categoryService, RDHeaderService headerService, IRDProductVariantService productVariantService,
                                   RDPartnerProductVariantSellerRepository partnerProductVariantSellerRepository, IRDMenuBuilderService menuBuilderService,
                                   RDProductCatalogueDao productCatalogueDao, IRDSellerService sellerService, IRDProductListCustomizationService pageLayoutCustomizationService, RDPartnerProductDao partnerProductDao, RDProductSellerRepository productSellerRepository,
                                   IRDAIProductService aiProductService, RDPartnerRepository partnerRepository, RDCategoryRepository categoryRepository, RedisTemplate<String, String> redisTemplate) {
        this.partnerProductRepository = partnerProductRepository;
        this.partnerService = partnerService;
        this.productService = productService;
        this.dataConverter = dataConverter;
        this.categoryService = categoryService;
        this.headerService = headerService;
        this.productVariantService = productVariantService;
        this.partnerProductVariantSellerRepository = partnerProductVariantSellerRepository;
        this.menuBuilderService = menuBuilderService;
        this.productCatalogueDao = productCatalogueDao;
        this.sellerService = sellerService;
        this.pageLayoutCustomizationService = pageLayoutCustomizationService;
        this.partnerProductDao = partnerProductDao;
        this.aiProductService = aiProductService;
        this.categoryRepository = categoryRepository;
        this.redisTemplate = redisTemplate;
    }


    @Override
    public Page<RDProductBasicInfoDto> findAllByPopular(Integer pageNo, Integer size) {
        Page<RDPartnerProduct> partnerProducts = findAllBySpecification(pageNo, size, RDProductListType.POPULAR);
        return getRdProductBasicInfoDtoPage(pageNo, size, partnerProducts);
    }

    @Override
    public Page<RDProductBasicInfoDto> findAllByLatest(Integer pageNo, Integer size) {
        Page<RDPartnerProduct> partnerProducts = findAllBySpecification(pageNo, size, RDProductListType.LATEST);
        return getRdProductBasicInfoDtoPage(pageNo, size, partnerProducts);
    }

    @Override
    public Page<RDProductBasicInfoDto> findAllByTrending(Integer pageNo, Integer size) {
        Page<RDPartnerProduct> partnerProducts = findAllBySpecification(pageNo, size, RDProductListType.TRENDING);
        return getRdProductBasicInfoDtoPage(pageNo, size, partnerProducts);
    }

    @Override
    public Page<RDProductBasicInfoDto> findAllByRecommended(Long categoryId, Integer pageNo, Integer size, Long productId) {
        Page<RDPartnerProduct> partnerProducts = findAllBySpecification(pageNo, size, RDProductListType.RECOMMENDED, categoryId, productId);
        return getRdProductBasicInfoDtoPage(pageNo, size, partnerProducts);
    }

    @Override
    public RDMenuBuilderProductDto findAllByCategory(HttpServletRequest request) {
        String url = request.getParameter("url");
        String partnerName = headerService.getPartner();
        Integer pageNo = CommonUtils.getInteger(request.getParameter("pageNo"));
        Integer pageSize = CommonUtils.getInteger(request.getParameter("pageSize"));
        List<RDMenuBuilder> menuBuilders = menuBuilderService.findAllByUrlAndPartner(url, partnerName);
        if (menuBuilders == null || menuBuilders.isEmpty()) {
            throw new RDBaseException("Category not found", HttpStatus.NOT_FOUND.value());
        }
        RDMenuBuilder menuBuilder = menuBuilders.getFirst();
        Long categoryId = menuBuilder.getCategoryId();
        Boolean isFilter = CommonUtils.getBoolean(request.getParameter("isFilter"));
        String sortBy = request.getParameter("sortBy");

        RDMenuBuilderProductDto menuBuilderProductDto = new RDMenuBuilderProductDto();

        Optional<RDCategory> category = categoryService.findById(categoryId);
        if (category.isPresent()) {
            RDCategoryInformationDto categoryInformationDto = dataConverter.convertToDto(category.get(), RDCategoryInformationDto.class);
            menuBuilderProductDto.setCategoryBasicData(categoryInformationDto);
        }
        if (isFilter == null || !isFilter) {
            Pageable pageable = CommonUtils.getPageable(pageNo, pageSize, 25, sortBy, null);
            Page<RDPartnerProduct> partnerProducts = partnerProductRepository.findByCategoriesIdAndPartner(categoryId, partnerName, pageable);
            menuBuilderProductDto.setProductBasicInfos(getRdProductBasicInfoDtoPage(pageNo, pageSize, partnerProducts));
        } else {
            menuBuilderProductDto.setProductBasicInfos(productCatalogueDao.findAllProductByCategoryAndFilter(request, categoryId, partnerName, pageNo, pageSize, sortBy));
        }
        return menuBuilderProductDto;
    }



    @Override
    public void delete(RDPartnerProduct partnerProduct) {
        partnerProductRepository.delete(partnerProduct);
    }

    @Override
    public List<RDProductBasicInfoDto> findAllByKeyNameAndPage(String keyName, RDPage page) {
        String partnerName = headerService.getPartner();
        String redisKey = keyName + "::" + partnerName;
        String productIds = redisTemplate.opsForValue().get(redisKey);
        if(productIds == null) {
            System.out.println("Fetching key products from db");
            Optional<RDProductListCustomization> pageLayoutCustomization = pageLayoutCustomizationService.findAllByKeyNameAndPageAndPartner(keyName, page, partnerName);
            if (pageLayoutCustomization.isPresent()) {
                return getProductBasicInfoDtos(partnerName,pageLayoutCustomization.get().getProductIds());
            }
        }
        else{
           return getProductBasicInfoDtos(partnerName,productIds);
        }


        return List.of();
    }

    @Nullable
    private List<RDProductBasicInfoDto> getProductBasicInfoDtos(String partnerName, String productIds) {
        if (CommonUtils.isValidString(productIds)) {
            List<Long> productIdList = CommonUtils.convertCommaSeparatedToLongList(productIds);
            if (!productIdList.isEmpty()) {
                List<RDProductBasicInfoDto> productBasicInfoDtos = new ArrayList<>();
                for (int i = 0; i < productIdList.size(); i++) {
                    Long productId = productIdList.get(i);
                    RDPartnerProduct partnerProduct = partnerProductRepository.findByProductIdAndPartner(productId, partnerName);
                    Optional<RDProduct> productEntity = productService.findById(productId);
                    if (productEntity.isPresent() && partnerProduct != null) {
                        RDProductBasicInfoDto productBasicInfoDto = getProductDetails(partnerProduct, productEntity);
                        productBasicInfoDtos.add(productBasicInfoDto);
                    }
                }
                return productBasicInfoDtos;
            }
        }
        return null;
    }

    @Override
    public Page<RDProductBasicInfoDto> findAll(Integer pageNo, Integer size) {
        String partnerName = headerService.getPartner();
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        Page<RDPartnerProduct> partnerProducts = partnerProductRepository.findAllByPartner(partnerName, pageable);
        if (partnerProducts.getTotalElements() != 0) {
            List<RDProductBasicInfoDto> productBasicInfoDtos = new ArrayList<>();
            for (int i = 0; i < partnerProducts.getContent().size(); i++) {
                RDPartnerProduct partnerProduct = partnerProducts.getContent().get(i);
                Long productId = partnerProduct.getProductId();
                Optional<RDProduct> productEntity = productService.findById(productId);
                if (productEntity.isPresent()) {
                    RDProductBasicInfoDto productBasicInfoDto = getProductDetails(partnerProduct, productEntity);
                    productBasicInfoDtos.add(productBasicInfoDto);
                }
            }
            return new PageImpl<RDProductBasicInfoDto>(productBasicInfoDtos, CommonUtils.getPageable(pageNo, size), partnerProducts.getTotalElements());
        }
        return new PageImpl<>(List.of(), CommonUtils.getPageable(pageNo, size), 0);
    }

    @Override
    public List<RDProductBasicInfoDto> findAllProductsByIds(String productIds) {
        String partnerName = headerService.getPartner();
        List<RDPartnerProduct> partnerProducts = partnerProductDao.findAllByPartnerAndProductIds(partnerName, CommonUtils.convertCommaSeparatedToLongList(productIds));
        if (partnerProducts != null && !partnerProducts.isEmpty()) {
            List<RDProductBasicInfoDto> productBasicInfoDtos = new ArrayList<>();
            for (RDPartnerProduct partnerProduct : partnerProducts) {
                Long productId = partnerProduct.getProductId();
                Optional<RDProduct> productEntity = productService.findById(productId);
                if (productEntity.isPresent()) {
                    RDProductBasicInfoDto productBasicInfoDto = getProductDetails(partnerProduct, productEntity);
                    productBasicInfoDtos.add(productBasicInfoDto);

                }
            }
            return productBasicInfoDtos;
        }
        return List.of();
    }

    @Override
    public Page<RDProductBasicInfoDto> findAllByAd(Integer size, String sortDirection) {
        String partnerName = headerService.getPartner();
        long totalRecords = partnerProductRepository.countByPartner(partnerName);
        if (size == null || size < 1) {
            size = 25;
        }
        // Calculate total pages
        int totalPages = (int) Math.ceil((double) totalRecords / size);

        // Generate a random page number less than total pages
        int randomPage = (totalPages > 1) ? new Random().nextInt(totalPages) : 0;

        // Create pageable object with sorting by lowestMRP
        // Set sort direction based on user input
        Sort sort = sortDirection.equalsIgnoreCase("desc") ?
                Sort.by("lowestMRP").descending() :
                Sort.by("lowestMRP").ascending();
        Pageable pageable = PageRequest.of(randomPage, size, sort);

        // Fetch paginated results
        Page<RDPartnerProduct> partnerProducts = partnerProductRepository.findAllByPartnerOrderByLowestMRPAsc(partnerName, pageable);
        return getRdProductBasicInfoDtoPage(randomPage, size, partnerProducts);
    }

    @Override
    public void exportBulkPartnerProducts() {
        List<RDPartnerProduct> partnerProducts = partnerProductRepository.findAll();
        partnerProducts.forEach(partnerProduct -> {
            Optional<RDProduct> productEntity = productService.findById(partnerProduct.getProductId());
            if (productEntity.isPresent()) {
                RDProduct product = productEntity.get();
                RDPartnerProductAISuggestionDto partnerProductAISuggestionDto = new RDPartnerProductAISuggestionDto();
                partnerProductAISuggestionDto.setProduct(product);
                partnerProductAISuggestionDto.setPartnerProductId(partnerProduct.getId());
                aiProductService.save(partnerProductAISuggestionDto, partnerProduct.getPartner());
            }
        });
    }

    @Override
    public void saveBulkPartnerProducts(RDPartnerProductBulkImportDto partnerProducts) {
        switch (partnerProducts.getType()) {
            case RDImportType.ADD:
                addProductsToPartner(partnerProducts);
                break;
            case RDImportType.REMOVE:
                removeProductsToPartner(partnerProducts);
                break;
            default:
                break;
        }
    }

    private void removeProductsToPartner(RDPartnerProductBulkImportDto partnerProducts) {
        List<Long> partners = partnerProducts.getPartners();
        List<Long> products = partnerProducts.getProducts();
        if(partners != null && !partners.isEmpty() && products != null && !products.isEmpty()){
            partners.forEach(partner -> {
                Optional<RDPartner> partnerEntity = partnerService.findById(partner);
                if (partnerEntity.isPresent()) {
                    RDPartner partnerObj = partnerEntity.get();
                    String partnerName = partnerObj.getPartner();
                    partnerService.hideProductsFromPartner(products, partnerName);
                }
            });
        }
        else{
            throw new RDBaseException("Partner or product list is empty",HttpStatus.NO_CONTENT.value());
        }

    }

    private void addProductsToPartner(RDPartnerProductBulkImportDto partnerProducts) {
        List<Long> partners = partnerProducts.getPartners();
        List<Long> products = partnerProducts.getProducts();
        if(partners != null && !partners.isEmpty() && products != null && !products.isEmpty()) {
            partners.forEach(partner -> {
                Optional<RDPartner> partnerEntity = partnerService.findById(partner);
                if (partnerEntity.isPresent()) {
                    RDPartner partnerObj = partnerEntity.get();
                    RDPartnerRequestDto partnerRequestDto = dataConverter.convertToDto(partnerObj, RDPartnerRequestDto.class);
                    partnerService.createPartnerProducts(partnerRequestDto,partnerObj.getPartner(),products);
                }
            });
        }
        else{
            throw new RDBaseException("Partner or product list is empty",HttpStatus.NO_CONTENT.value());
        }

    }

    @Override
    public RDProductBasicInfoDto getProductDetails(RDPartnerProduct partnerProduct, Optional<RDProduct> productEntity) {
        RDProduct product = productEntity.get();
        RDFileDto fileDto = null;
        List<RDProductVariant> variants = product.getVariants();
        long overallQuantity = 0;
        Double finalLowestPrice = Double.MAX_VALUE;

        for (RDProductVariant variant : variants) {
            Long quantity = variant.getSellers().getFirst().getQuantity();
            Double price = variant.getPrice();
            overallQuantity += quantity;
            if (quantity > 0) {
                finalLowestPrice = Math.min(finalLowestPrice, price);
            }
        }
        if (finalLowestPrice == Double.MAX_VALUE) {
            finalLowestPrice = partnerProduct.getLowestPrice();
        }
        Long variantId = null;
        for (RDProductVariant variant : variants) {
            if (variant.getPrice() == finalLowestPrice) {
                variantId = variant.getId();
                fileDto = dataConverter.convertToDto(variant.getMainImage().getFirst(), RDFileDto.class);
                break;
            }

        }
        String categoryName = product.getMainCategory().getDisplayName();
        String brandName = product.getBrand() != null && !product.getBrand().isEmpty() ? product.getBrand().getFirst().getName() : "No Brand";
        RDProductBasicInfoDto productBasicInfo = new RDProductBasicInfoDto(product.getId(), product.getProductCode(), product.getTitle(), fileDto, product.getOverallRating(), finalLowestPrice, partnerProduct.getLowestMRP(), categoryName, brandName);
        productBasicInfo.setQuantity(overallQuantity);
        productBasicInfo.setVariantId(variantId);
        return productBasicInfo;
    }

    public PageImpl<RDProductBasicInfoDto> getRdProductBasicInfoDtoPage(Integer pageNo, Integer size, Page<RDPartnerProduct> partnerProducts) {

        if (partnerProducts != null && !partnerProducts.isEmpty() && !partnerProducts.getContent().isEmpty()) {
            List<RDProductBasicInfoDto> productBasicInfoDtos = new ArrayList<>();
            partnerProducts.forEach(partnerProduct -> {
                Optional<RDProduct> product = productService.findById(partnerProduct.getProductId());
                if (product.isPresent()) {
                    RDProductBasicInfoDto productBasicInfoDto = getProductDetails(partnerProduct, product);
                    productBasicInfoDtos.add(productBasicInfoDto);
                }
            });
            return new PageImpl<RDProductBasicInfoDto>(productBasicInfoDtos, CommonUtils.getPageable(pageNo, size), productBasicInfoDtos.size());
        }
        return new PageImpl<>(List.of(), CommonUtils.getPageable(pageNo, size), 0);
    }


    public Page<RDPartnerProduct> findAllBySpecification(Integer pageNo, Integer size, RDProductListType listType) {
        return findAllBySpecification(pageNo, size, listType, null);
    }

    public Page<RDPartnerProduct> findAllBySpecification(Integer pageNo, Integer size, RDProductListType listType, Long categoryId) {
        return findAllBySpecification(pageNo, size, listType, categoryId, null);
    }

    public Page<RDPartnerProduct> findAllBySpecification(Integer pageNo, Integer size, RDProductListType listType, Long categoryId, Long productId) {
        Page<RDPartnerProduct> partnerProducts = null;
        String partnerName = headerService.getPartner();
        Pageable pageable = CommonUtils.getPageable(pageNo, size);

        switch (listType) {
            case POPULAR:
                partnerProducts = partnerProductRepository.findByShowInPopularTrueAndPartner(partnerName, pageable);
                break;
            case LATEST:
                partnerProducts = partnerProductRepository.findByShowInLatestTrueAndPartnerOrderByIdDesc(partnerName, pageable);
                break;
            case TRENDING:
                partnerProducts = partnerProductRepository.findByShowInTrendingTrueAndPartner(partnerName, pageable);
                break;
            case RECOMMENDED:
                if (CommonUtils.isValidLong(productId) && CommonUtils.isValidLong(categoryId)) {
                    List<Long> productIds = aiProductService.getSuggestedProductIds(productId, partnerName);
                    if (!productIds.isEmpty()) {
                        partnerProducts = partnerProductRepository.findAllByPartnerAndProductIdIn(partnerName, productIds, pageable);
                    } else {
                        partnerProducts = partnerProductRepository.findByShowInRecommendedTrueAndPartnerAndCategoryIdExcludeProductId(partnerName, pageable, categoryId, productId);
                    }
                }

                if (partnerProducts == null || partnerProducts.isEmpty()) {
                    partnerProducts = partnerProductRepository.findByShowInRecommendedTrueAndPartner(partnerName, pageable);
                }
                break;
            default:
                partnerProducts = partnerProductRepository.findByPartner(partnerName, pageable);
        }
        return partnerProducts;
    }

    @Override
    @Cacheable(value = "products",key = "'productCode:'+#productCode")
    public RDProductDetailDto findByProductCodeAndPartner(UUID productCode) {
        System.out.println("Product Code from db");
        List<RDPartnerProductVariantSeller> partnerProductVariantSellers = partnerProductVariantSellerRepository.findByProductCodeAndPartner(productCode, headerService.getPartner());
        if (partnerProductVariantSellers != null && !partnerProductVariantSellers.isEmpty()) {
            Optional<RDProduct> productEntity = productService.findById(partnerProductVariantSellers.getFirst().getProductId());
            if (productEntity.isPresent()) {
                RDProduct product = productEntity.get();
                RDPartnerProduct partnerProduct = partnerProductRepository.findByProductIdAndPartner(product.getId(), headerService.getPartner());
                if (partnerProduct == null) {
                    throw new RDBaseException("Product does not belong to shop", HttpStatus.NOT_FOUND.value());
                }
                List<RDProductVariantResponseDto> variants = new ArrayList<>();
                partnerProductVariantSellers.forEach(ppsv -> {
                    Optional<RDProductVariant> variantEntity = productVariantService.findById(ppsv.getVariantId());
                    if (variantEntity.isPresent()) {
                        RDProductVariant variant = variantEntity.get();
                        RDProductVariantResponseDto variantResponseDto = dataConverter.convertToDto(variant, RDProductVariantResponseDto.class);
                        variantResponseDto.setPrice(ppsv.getPrice());
                        RDProductSellerResponseDto variantSeller = variantResponseDto.getSellers().getFirst();
                        variantSeller.setPrice(0);
                        Long sellerId = variantSeller.getSellerId();
                        RDSeller seller = sellerService.findById(sellerId);
                        if (seller != null) {
                            RDSellerBasicDataDto sellerDetail = new RDSellerBasicDataDto(seller.getId(), seller.getFirstName(), seller.getLastName());
                            variantSeller.setSeller(sellerDetail);
                        }
                        variants.add(variantResponseDto);
                    }
                });

                RDProductDetailDto productDetailDto = dataConverter.convertToDto(product, RDProductDetailDto.class);
                productDetailDto.setOverallRating(product.getOverallRating());
                productDetailDto.setVariants(variants);
                return productDetailDto;
            }
        }
        throw new RDBaseException("Product not found", HttpStatus.NOT_FOUND.value());
    }

    @Override
    public RDPartnerProduct save(RDPartnerProductRequestDto partnerProductDto) {
        RDPartnerProduct partnerProduct = dataConverter.convertToEntity(partnerProductDto, RDPartnerProduct.class);
        if (partnerProduct == null) {
            throw new RDBaseException("Something went wrong", HttpStatus.INTERNAL_SERVER_ERROR.value());
        }

        Optional<RDPartner> partner = partnerService.findById(partnerProductDto.getPartnerId());
        if (partner.isEmpty()) {
            throw new RDBaseException("Partner not found", HttpStatus.NOT_FOUND.value());
        }

        Optional<RDProduct> product = productService.findById(partnerProductDto.getProductId());
        if (product.isEmpty()) {
            throw new RDBaseException("Product not found", HttpStatus.NOT_FOUND.value());
        }

        partnerProduct.setPartner(headerService.getPartner());
        partnerProduct.setProductId(partnerProductDto.getProductId());
        return partnerProductRepository.save(partnerProduct);
    }

    @Override
    public RDPartnerProduct save(RDPartnerProduct partnerProduct) {
        return partnerProductRepository.save(partnerProduct);
    }

//    @Override
//    public void savePartnerProductByCategories(RDPartnerCategoryProductRequestDto catDto) {
//        Optional<RDPartner> partner = partnerService.findById(catDto.getPartnerId());
//        partner.orElseThrow();
//        catDto.getCategoryIds().forEach(cat -> {
//            Optional<RDCategory> category = categoryService.findById(cat);
//            if (category.isPresent()) {
//                if (CommonUtils.isValidLong(partnerCategoryId)) {
//                    if (partnerCategory.isPresent()) {
//                        List<Long> productsByCategory = productService.productsByCategory(partnerCategoryId);
//                        if (productsByCategory != null && productsByCategory.isEmpty()) {
//                            List<RDPartnerCategory> partnerCategories = new ArrayList<>();
//                            List<RDPartnerCategory> partnerCategoriesHierarchy = partnerCategoryService.getParentHierarchy(partnerCategories, partnerCategory.get());
//                            productsByCategory.forEach(productId -> {
//                                RDPartnerProduct partnerProduct = new RDPartnerProduct();
//                                partnerProduct.setCategories(partnerCategoriesHierarchy);
//                                partnerProduct.setPartner(headerService.getPartner());
//                                partnerProduct.setProductId(productId);
//                                save(partnerProduct);
//                            });
//                        }
//                    }
//                }
//            }
//        });
//    }

    @Override
    public RDPartnerProduct findByProductIdAndPartner(Long productId, String partner) {
        return partnerProductRepository.findByProductIdAndPartner(productId, partner);
    }
    @Override
    public Page<RDProductBasicInfoDto> findAllBySearch(HttpServletRequest request) {
        String partner = headerService.getPartner();
        return productCatalogueDao.findAllProductBySearchAndFilter(request, partner);
    }
}