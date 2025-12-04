package com.liftore.apis.dataimport;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dto.rating.RDRatingRequestDto;
import com.liftore.apis.dto.review.RDReviewRequestDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.enums.RDGender;
import com.liftore.apis.enums.RDMenuType;
import com.liftore.apis.enums.RDState;
import com.liftore.apis.repository.*;
import com.liftore.apis.service.*;
import com.liftore.apis.serviceimpl.RDCategoryService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RDDataImportService {
    private Logger logger = LoggerFactory.getLogger(RDDataImportService.class);
    @Value("${file.read.path}")
    private String readFilePath;

    private final RDSellerRepository sellerRepository;
    private final RDCategoryRepository categoryRepository;
    private final RDAttributeRepository attributeRepository;
    private final IRDFileService fileService;
    private final IRDMenuBuilderService menuBuilderService;
    private final RDProductRepository productRepository;
    private final RDCategoryService categoryService;
    private final IRDProductVariantService productVariantService;
    private final IRDSellerService sellerService;
    private final IRDProductSellerService productSellerService;
    private final RDBrandRepository brandRepository;
    private final RDAttributePropertyRepository attributePropertyRepository;
    private final RDFilterAttributeRepository filterAttributeRepository;
    private final RDUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final IRDRatingService ratingService;
    private final RDPartnerProductRepository partnerProductRepository;
    private final RDPartnerProductVariantSellerRepository partnerProductVariantSellerRepository;
    private final RDProductSellerRepository productSellerRepository;

    public RDDataImportService(RDSellerRepository sellerRepository, RDCategoryRepository categoryRepository,
                               RDAttributeRepository attributeRepository, IRDFileService fileService,
                               IRDMenuBuilderService menuBuilderService, RDProductRepository productRepository,
                               RDCategoryService categoryService, IRDProductVariantService productVariantService, IRDSellerService sellerService,
                               IRDProductSellerService productSellerService, RDBrandRepository brandRepository,
                               RDAttributePropertyRepository attributePropertyRepository,
                               RDFilterAttributeRepository filterAttributeRepository, RDUserRepository userRepository, PasswordEncoder passwordEncoder,  IRDRatingService ratingService, RDPartnerProductRepository partnerProductRepository, RDPartnerProductVariantSellerRepository partnerProductVariantSellerRepository, RDProductSellerRepository productSellerRepository) {
        this.sellerRepository = sellerRepository;
        this.categoryRepository = categoryRepository;
        this.attributeRepository = attributeRepository;
        this.fileService = fileService;
        this.menuBuilderService = menuBuilderService;
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.productVariantService = productVariantService;
        this.sellerService = sellerService;
        this.productSellerService = productSellerService;
        this.brandRepository = brandRepository;
        this.attributePropertyRepository = attributePropertyRepository;
        this.filterAttributeRepository = filterAttributeRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.ratingService = ratingService;
        this.partnerProductRepository = partnerProductRepository;
        this.partnerProductVariantSellerRepository = partnerProductVariantSellerRepository;
        this.productSellerRepository = productSellerRepository;
    }

    public void importData(MultipartFile file, String type, String fileType, String sellerEmail, Integer sheetNumber) throws IOException {
        if ("json".equals(fileType)) {
            try {
                switch (type.toLowerCase()) {
                    case "category":
                        importCategoriesFromMultipartFile(file);
                        break;
                    default:
                        throw new IllegalArgumentException("Unsupported type: " + type);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException(e);
            }

        } else {
            try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
                Sheet sheet = workbook.getSheetAt(0);
                Iterator<Row> rows = sheet.iterator();
                if (rows.hasNext()) {
                    rows.next(); // Skip header row
                }
                switch (type.toLowerCase()) {
                    case "seller":
                        importSellers(rows);
                        break;
                    case "category":
                        importCategories(rows);
                        break;
                    case "menu-builder":
                        importMenuBuilder(rows);
                        break;
                    case "rating-review":
                        importRatingReview(rows);
                        break;
                    case "product":
                        sheet = workbook.getSheetAt(sheetNumber);
                        rows = sheet.iterator();
                        importProducts(rows, sellerEmail);
                        break;
                    // Add other types as needed
                    default:
                        throw new IllegalArgumentException("Unsupported type: " + type);
                }
            }
        }
    }

    private void importRatingReview(Iterator<Row> rows) {
        int x = 0;
        while (rows.hasNext()) {
            Row row = rows.next();
            try {
                Long productId = getLongCellValue(row.getCell(0));
                String firstName = getStringCellValue(row.getCell(1));
                String lastName = getStringCellValue(row.getCell(2));
                Long phone = getLongCellValue(row.getCell(3));
                Double rating = getDoubleCellValue(row.getCell(4));
                String review = getStringCellValue(row.getCell(5));
                String email = getStringCellValue(row.getCell(6));
                String partner = getStringCellValue(row.getCell(7));

                RDProduct product = null;

                try {
                    product = productRepository.findById(productId).get();
                } catch (Exception e) {
                    continue;
                }
                int days = CommonUtils.randomNumberGenerator(50);
                Instant createdAt = Instant.now().minus(days, ChronoUnit.DAYS);

                RDRating rating1 = generateReviewRating(firstName, lastName, phone, email, partner, product, rating, review, createdAt);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public RDRating generateReviewRating(String firstName, String lastName, Long phone, String email, String partner, RDProduct product, Double rating, String review, Instant createdAt) {
        return generateReviewRating(firstName, lastName, phone, email, partner, product, rating, review, createdAt,null);
    }

    public RDRating generateReviewRating(String firstName, String lastName, Long phone, String email, String partner, RDProduct product, Double rating, String review, Instant createdAt,String image ) {
        Optional<RDUser> user = userRepository.findByMobileNumberAndEmail(phone.toString(), email);
        RDUser userObj = null;
        if (partner == null) {
            partner = "shopperce";
        }
        if (user.isEmpty()) {
            RDUser newUser = new RDUser();
            newUser.setLastName(lastName);
            newUser.setMobileNumber(phone.toString());
            newUser.setEmail(email);
            newUser.setFirstName(firstName);
            newUser.setPartner(partner);
            String encodedPassword = passwordEncoder.encode("1234567890");
            newUser.setPassword(encodedPassword);
            userRepository.save(newUser);
            userObj = newUser;
        } else {
            userObj = user.get();
        }
        RDRatingRequestDto ratingRequestDto = new RDRatingRequestDto();
        ratingRequestDto.setProductId(product.getId());
        ratingRequestDto.setRating(rating);
        ratingRequestDto.setCreatedAt(createdAt);
        if (review != null) {
            RDReviewRequestDto reviewRequestDto = new RDReviewRequestDto();
            reviewRequestDto.setReview(review);
            ratingRequestDto.setReview(reviewRequestDto);
            reviewRequestDto.setCreatedAt(createdAt);
        }

        return ratingService.getRating(ratingRequestDto, product, partner, userObj,image);
    }

    private Map<String, List<RDProductImportDto>> importUpdatedProducts(Iterator<Row> rows) {
        int x = 0;
        Map<String, List<RDProductImportDto>> productImportMap = new LinkedHashMap<>();
        while (rows.hasNext()) {
            if (x == 0) {
                x++; // Skip the first row
                rows.next();
            }
            System.out.println("Row number : " + x);
            x++;
            Row row = rows.next();
            RDProductImportDto productImportDto = new RDProductImportDto();
            try {
                String productId = getCellValue(row.getCell(0));
                if (!CommonUtils.isValidString(productId)) {
                    continue;
                }
                productId = productId.trim();
                System.out.println("Current file import process Product Id " + productId);
                logger.info("Current file import process Product Id " + productId);
                String productTitle = row.getCell(1).getStringCellValue().trim();
                if (!CommonUtils.isValidString(productTitle)) {
                    logger.info("Product Title not given");
                    continue;
                }
                productImportDto.setProductTitle(productTitle);

                String variantName = row.getCell(2).getStringCellValue();
                if (!CommonUtils.isValidString(variantName)) {
                    logger.info("Variant name is blank for row " + x);
                    continue;
                }
                productImportDto.setVariantTitle(variantName);

                String skuCode = row.getCell(3).getStringCellValue().trim();
                if (!CommonUtils.isValidString(skuCode)) {
                    logger.info("SKU CODE  is blank for row " + x);
                    continue;
                }
                productImportDto.setSkuCode(skuCode);

                String color = getCellValue(row.getCell(4));
//                if ("#N/A".equalsIgnoreCase(color)) {
//                    continue;
//                }
                productImportDto.setColor(color);
                String size = getCellValue(row.getCell(5));
                productImportDto.setSize(size);


                String smallDescription = getCellValue(row.getCell(6));
                productImportDto.setSmallDescription(smallDescription);

                String productDescription = row.getCell(7).getStringCellValue().trim();
                if (!CommonUtils.isValidString(productDescription)) {
                    logger.info("Product Description is blank for row " + x);
                    continue;
                }
                productImportDto.setDescription(productDescription);
                String productFeature = getCellValue(row.getCell(8));
                if (CommonUtils.isValidString(productFeature)) {
                    productImportDto.setFeatures(productFeature);
                }

                Double productWeight = getDoubleCellValue(row.getCell(9), true);
                if (productWeight == null) {
                    continue;
                }
                Double shippingWeight = getDoubleCellValue(row.getCell(10), true);
                if (shippingWeight == null) {
                    continue;
                }
                productImportDto.setProductWeight(productWeight);
                productImportDto.setShippingWeight(shippingWeight);
                String pacakagingDimension = getCellValue(row.getCell(11));

                String length;
                String breadth;
                String height;

                Integer lengthNum = 0;
                Integer breadthNum = 0;
                Integer heightNum = 0;
                try {
                    String[] dimensions = pacakagingDimension.split("\\*");
                    length = dimensions[0];
                    breadth = dimensions[1];
                    height = dimensions[2];

                    if (CommonUtils.isValidString(length) && length.contains(".")) {
                        Double value = CommonUtils.roundDecimals(Double.parseDouble(length));
                        lengthNum = value.intValue();
                    } else {
                        lengthNum = Integer.parseInt(length);
                    }

                    if (CommonUtils.isValidString(breadth) && breadth.contains(".")) {
                        Double value = CommonUtils.roundDecimals(Double.parseDouble(breadth));
                        breadthNum = value.intValue();
                    } else {
                        breadthNum = Integer.parseInt(breadth);
                    }

                    if (CommonUtils.isValidString(height) && height.contains(".")) {
                        Double value = CommonUtils.roundDecimals(Double.parseDouble(height));
                        heightNum = value.intValue();
                    } else {
                        breadthNum = Integer.parseInt(breadth);
                    }
                } catch (Exception e) {
                    lengthNum = 0;
                    breadthNum = 0;
                    heightNum = 0;
                }


                productImportDto.setPackageLength(lengthNum);
                productImportDto.setPackageBreadth(breadthNum);
                productImportDto.setPackageHeight(heightNum);

                String brand = row.getCell(12).getStringCellValue().trim();
                if (!CommonUtils.isValidString(brand)) {
                    logger.info("Brand is blank for row " + x);
                    continue;
                }
                productImportDto.setBrand(brand);
                String category = getCellValue(row.getCell(13));
                if (!CommonUtils.isValidString(category) || "#N/A".equalsIgnoreCase(category)) {
                    continue;
                }
                productImportDto.setCategoryDisplayName(category);
                String subCategory = getCellValue(row.getCell(14));
//                if ("#N/A".equalsIgnoreCase(category)) {
//                    continue;
//                }
                productImportDto.setSubCategoryDisplayName(subCategory);


                String ageGroup = getCellValue(row.getCell(15));
                productImportDto.setAgeGroup(ageGroup);
                if (!CommonUtils.isValidString(category) && !CommonUtils.isValidString(subCategory)) {
                    logger.info("Category And Subcategory not present");
                    continue;
                } else if (!CommonUtils.isValidString(category) && CommonUtils.isValidString(subCategory)) {
                    category = subCategory;
                }

                if (subCategory.startsWith("Lunch Box Combo")) {
                    System.out.println(category.length());
                }
                category = category.trim();
                subCategory = subCategory.trim();
                productImportDto.setCategoryName(category);
                productImportDto.setSubCategoryName(subCategory);

                System.out.println("Category " + category + " subcategory " + subCategory + " productId " + productId);

                RDGender gender = getGenderDetails(getCellValue(row.getCell(16)));
                productImportDto.setGender(gender);
                Boolean isReturnAvailable = CommonUtils.returnBooleanValueBasedOnString(getCellValue(row.getCell(17)));
                if (isReturnAvailable == null) isReturnAvailable = false;
                productImportDto.setReturnAvailable(isReturnAvailable);
                String returnStatement = getCellValue(row.getCell(18));

                Boolean isExchangeAvailable = CommonUtils.returnBooleanValueBasedOnString(getCellValue(row.getCell(19)));
                if (isExchangeAvailable == null) isExchangeAvailable = false;
                productImportDto.setExchangeAvailable(isExchangeAvailable);

                productImportDto.setReturnStatement(returnStatement);
                String exchangeStatement = getCellValue(row.getCell(20));
                productImportDto.setExchangeStatement(exchangeStatement);

                Integer quantity = getIntCellValue(row.getCell(21));
                productImportDto.setQuantity(quantity);
                Double gst = getDoubleCellValue(row.getCell(22));

                productImportDto.setGst(gst);
                String imageURL = getCellValue(row.getCell(23));
                if (!CommonUtils.isValidString(imageURL)) {
                    imageURL = brand + "/" + skuCode + "/";
                }
                productImportDto.setImageURL(imageURL);
                String shippingTime = getCellValue(row.getCell(24));
                productImportDto.setShippingTime(shippingTime);
                String warrenty = getCellValue(row.getCell(25));
                productImportDto.setWarranty(warrenty);
                String videoLink = getCellValue(row.getCell(26));
                productImportDto.setVideoLink(videoLink);
                String material = getCellValue(row.getCell(27));
                productImportDto.setMaterial(material);
                String packingIncludes = getCellValue(row.getCell(28));
                productImportDto.setMaterial(packingIncludes);

                Double finalPrice = getDoubleCellValue(row.getCell(29));
                if (finalPrice == null || finalPrice == 0.0) {
                    logger.info("Price is not given for this product");
                    continue;
                }
                productImportDto.setFinalPrice(finalPrice);

                Double mrp = getDoubleCellValue(row.getCell(30));
                productImportDto.setMrp(mrp);

                Double sellerPrice = getDoubleCellValue(row.getCell(31));
                if (sellerPrice == null || sellerPrice == 0.0) {
                    logger.info("Price is not given for this product");
                    continue;
                }
                productImportDto.setSellerPrice(sellerPrice);
                //review rating work

                JSONArray jsonArray = new JSONArray();

                String userName = getStringCellValue(row.getCell(36));

                String[] userNames = userName != null && userName.contains(",") ? userName.split(",") : "Rahul Saxena,Vijay Chauhan,Gautam Chaudhary".split(",");


                String mobileNumber = getCellValue(row.getCell(37));
                List<String> mobileNumberList = CommonUtils.convertCommaSeparatedToList(mobileNumber);


                if (mobileNumberList == null || mobileNumberList.size() < userNames.length) {
                    int tempLength = userNames.length - mobileNumberList.size();
                    for (int i = 0; i < tempLength; i++) {
                        String tempMobileNumber = System.currentTimeMillis() + "";
                        mobileNumberList.add(tempMobileNumber);
                    }
                }
                int ratingKey = 38;
                int reviewKey = 39;

                int tempUserLength = userNames.length;
                if (tempUserLength > 3) {
                    tempUserLength = 3;
                }

                for (int i = 0; i < tempUserLength; i++) {
                    Double rating = getDoubleCellValue(row.getCell(ratingKey));
                    String review = getCellValue(row.getCell(reviewKey));
                    JSONObject jsonObject = new JSONObject();

                    jsonObject.put("user", userNames[i]);
                    jsonObject.put("mobile", mobileNumberList.get(i));
                    jsonObject.put("rating", rating);
                    if (review != null) {
                        jsonObject.put("review", review);
                    }
                    jsonObject.put("productId", row.getRowNum());

                    jsonArray.put(jsonObject);

                    ratingKey += 2;
                    reviewKey += 2;
                }
                productImportDto.setRatingArray(jsonArray);


                //end
                // setting the key and value
                if (productImportMap.containsKey(productId)) {
                    List<RDProductImportDto> value = productImportMap.get(productId);
                    value.add(productImportDto);
                    productImportMap.put(productId, value);
                } else {
                    List<RDProductImportDto> productImportDtoList = new ArrayList<>();
                    productImportDtoList.add(productImportDto);
                    productImportMap.put(productId, productImportDtoList);
                }
            } catch (RuntimeException e) {
                logger.error("Error processing row " + ": " + e.getMessage(), e);
            }
        }
        return productImportMap;
    }

    //import Products with new price
    private void importProducts(Iterator<Row> rows, String sellerEmail) {
       Map<String, List<RDProductImportDto>> productImportMap = importUpdatedProducts(rows);
        int productSize = productImportMap.size();
        int index = 0;
        for (String productKey : productImportMap.keySet()) {

            RDProduct product = null;
            String mainCategoryDisplayName = null;
            String subCategoryDisplayName = null;
            RDFile mainImage = null;
            List<RDAttribute> allAttributes = new ArrayList<>();
            List<RDProductVariant> productVariants = new ArrayList<>();

            List<RDProductImportDto> productImportDtoList = productImportMap.get(productKey);
            Set<String> filterSet = new HashSet<>();
            JSONArray ratingArray = new JSONArray();

            for (RDProductImportDto productImportDto : productImportDtoList) {

                String filePathLocation = readFilePath + productImportDto.getImageURL();
                Path filePath = Paths.get(filePathLocation);
                List<RDFile> fileList = fileService.saveFilesFromLocation(filePath, "DS_Store");
                if (fileList == null || fileList.isEmpty()) {
                    logger.info("File {} not found for productKey {}", filePathLocation, productKey);
                    continue;
                }

                if (product == null) {
                    product = new RDProduct();
                    //save common product data like title,gst
                    product.setTitle(productImportDto.getProductTitle());
                    product.setExchangeCondition(productImportDto.getExchangeStatement());
                    product.setReturnCondition(productImportDto.getReturnStatement());
                    product.setSmallDescription(productImportDto.getSmallDescription());
                    product.setDescription(productImportDto.getDescription());
                    if (productImportDto.getReturnAvailable() == null) {
                        product.setReturnAvailable(false);
                    } else {
                        product.setReturnAvailable(productImportDto.getReturnAvailable());
                    }

                    if (productImportDto.getExchangeAvailable() == null) {
                        product.setExchangeAvailable(false);
                    } else {
                        product.setExchangeAvailable(productImportDto.getExchangeAvailable());
                    }

                    product.setGst(productImportDto.getGst());
                    product.setGender(productImportDto.getGender());

                    product.setProductCode(UUID.randomUUID());
                    product.setState(RDState.LIVE);

                    //brand setting
                    Optional<RDBrand> brandOptional = brandRepository.findByName(productImportDto.getBrand());
                    List<RDBrand> brandList = new ArrayList<>();
                    if (brandOptional != null && brandOptional.isPresent()) {
                        brandList.add(brandOptional.get());
                        product.setBrand(brandList);
                    } else {
                        RDBrand brandEntity = new RDBrand();
                        brandEntity.setName(productImportDto.getBrand());
                        brandRepository.save(brandEntity);
                        brandList.add(brandEntity);
                        product.setBrand(brandList);
                    }
                }

                mainCategoryDisplayName = productImportDto.getCategoryName();

                subCategoryDisplayName = productImportDto.getSubCategoryName();
                RDProduct finalProduct = productRepository.save(product);
                Double productWeight = productImportDto.getProductWeight();
                //Product variant details end

                //Product Variant start
                String variantTitle = productImportDto.getVariantTitle();
                Double finalPrice = productImportDto.getFinalPrice();
                String description = productImportDto.getDescription();
                Double shippingWeight = productImportDto.getShippingWeight();
                Integer packageLength = productImportDto.getPackageLength();
                Integer packageHeight = productImportDto.getPackageHeight();
                Integer packageBreadth = productImportDto.getPackageBreadth();
                Double sellerPrice = productImportDto.getSellerPrice();
                Double mrp = productImportDto.getMrp();

                RDProductVariant productVariant = new RDProductVariant();
                productVariant.setProduct(finalProduct);
                productVariant.setTitle(variantTitle);
                productVariant.setPrice(CommonUtils.roundDecimals(finalPrice));
                productVariant.setDescription(description);
                String ageGroup = productImportDto.getAgeGroup();
                productVariant.setPackageBreadth(packageBreadth);
                productVariant.setPackageHeight(packageHeight);
                productVariant.setPackageLength(packageLength);
                productVariant.setShippingWeight(shippingWeight);
                productVariant.setMrp(mrp);
                productVariant.setDiscountPercentage(0.0);

                //product features
                String features = productImportDto.getFeatures();
                if (CommonUtils.isValidString(features)) {
                    productVariant.setVariantFeatures(productVariant.getVariantFeatures(features));
                }

                productVariantService.save(productVariant);
                List<RDProductVariantSpecification> variantSpecifications = new ArrayList<>();
                String skuCode = productImportDto.getSkuCode();
                variantSpecifications.add(new RDProductVariantSpecification("SKU", skuCode, productVariant));

                if (productImportDto.getMaterial() != null) {
                    variantSpecifications.add(new RDProductVariantSpecification("Material", productImportDto.getMaterial(), productVariant));
                }
                if (productImportDto.getWarranty() != null) {
                    variantSpecifications.add(new RDProductVariantSpecification("Warranty", productImportDto.getWarranty(), productVariant));
                }
                if (productImportDto.getShippingTime() != null) {
                    variantSpecifications.add(new RDProductVariantSpecification("Shipping Time", productImportDto.getShippingTime(), productVariant));
                }


                // Attribute setting start
                String colors = productImportDto.getColor();
                String size = productImportDto.getSize();

                List<RDProductVariantAttribute> productVariantAttributesListOfColorAndSize = new ArrayList<>();

                if (CommonUtils.isValidString(colors)) {
                    filterSet.add("Color");
                    RDProductVariantAttribute productVariantAttribute = new RDProductVariantAttribute();
                    Optional<RDAttribute> attribute = attributeRepository.findByDisplayName("Color");
                    if (attribute.isPresent()) {
                        if (!allAttributes.contains(attribute.get())) {
                            allAttributes.add(attribute.get());
                        }
                        if (CommonUtils.isValidString(colors)) {
                            String[] colorArray = CommonUtils.convertStringToArray(colors);
                            Arrays.stream(colorArray).forEach(color -> {
                                color = color.trim().toUpperCase();
                                Optional<RDAttributeProperty> propertyEntity = attributePropertyRepository.findByName(color);
                                RDAttributeProperty property = null;
                                if (propertyEntity.isEmpty()) {
                                    property = new RDAttributeProperty();
                                    property.setAttribute(attribute.get());
                                    property.setName(color);
                                    property.setVisibility(true);
                                    property = attributePropertyRepository.save(property);
                                } else {
                                    property = propertyEntity.get();
                                }
                                List<RDAttribute> attributes = new ArrayList<>();
                                attributes.add(attribute.get());
                                productVariantAttribute.setAttributes(attributes);

                                List<RDAttributeProperty> properties = new ArrayList<>();
                                properties.add(property);
                                productVariantAttribute.setAttributeProperties(properties);

                                variantSpecifications.add(new RDProductVariantSpecification("Color", color, productVariant));
                            });

                            productVariantAttribute.setProductVariant(productVariant);
                            productVariantAttributesListOfColorAndSize.add(productVariantAttribute);
                        }
                    }
                }
                if (CommonUtils.isValidString(size)) {
                    filterSet.add("Size");

                    size = size.trim().toUpperCase();

                    RDProductVariantAttribute productVariantAttribute = new RDProductVariantAttribute();
                    Optional<RDAttribute> attribute = attributeRepository.findByDisplayName("Size");
                    if (!allAttributes.contains(attribute.get())) {
                        allAttributes.add(attribute.get());
                    }
                    Optional<RDAttributeProperty> propertyEntity = attributePropertyRepository.findByName(size);
                    RDAttributeProperty property = null;

                    if (propertyEntity.isEmpty()) {
                        property = new RDAttributeProperty();
                        property.setAttribute(attribute.get());
                        property.setName(size);
                        property.setVisibility(true);
                        property = attributePropertyRepository.save(property);
                    } else {
                        property = propertyEntity.get();
                    }

                    List<RDAttributeProperty> properties = new ArrayList<>();
                    properties.add(property);
                    productVariantAttribute.setAttributeProperties(properties);

                    List<RDAttribute> attributes = new ArrayList<>();
                    attribute.ifPresent(attributes::add);
                    productVariantAttribute.setAttributes(attributes);

                    productVariantAttribute.setProductVariant(productVariant);
                    productVariantAttributesListOfColorAndSize.add(productVariantAttribute);
                    variantSpecifications.add(new RDProductVariantSpecification("Size", size, productVariant));
                }

                if (!CommonUtils.isValidString(size) && !CommonUtils.isValidString(colors)) {
                    RDProductVariantAttribute productVariantAttribute = new RDProductVariantAttribute();
                    Optional<RDAttribute> attribute = attributeRepository.findByDisplayName("Model");
                    if (!allAttributes.contains(attribute.get())) {
                        allAttributes.add(attribute.get());
                    }

                    List<RDAttribute> attributes = new ArrayList<>();
                    attribute.ifPresent(attributes::add);
                    productVariantAttribute.setAttributes(attributes);

                    productVariantAttribute.setProductVariant(productVariant);
                    productVariantAttribute.setAttributeValue(skuCode);
                    productVariantAttributesListOfColorAndSize.add(productVariantAttribute);
                }


                if (productImportDto.getGender() != null) {
                    String genderName = productImportDto.getGender().name();
                    if (CommonUtils.isValidString(genderName) && productImportDto.getGender() != RDGender.NONE) {
                        filterSet.add("Gender");
                        variantSpecifications.add(new RDProductVariantSpecification("Gender", genderName, productVariant));
                    }
                }
                if (CommonUtils.isValidString(ageGroup)) {
                    variantSpecifications.add(new RDProductVariantSpecification("Age Group", ageGroup, productVariant));
                }
                if (productWeight != null && productWeight != 0.0) {
                    variantSpecifications.add(new RDProductVariantSpecification("Weight", productWeight + "KG", productVariant));
                }
                // Attribute setting end

                productVariant.setProductVariantAttributes(productVariantAttributesListOfColorAndSize);

                List<RDFile> files = new ArrayList<>();
                // Save main image if present
                if (fileList != null && !fileList.isEmpty()) {
                    RDFile firstImage = fileList.getFirst();
                    if (mainImage == null) {
                        mainImage = firstImage;
                    }
                    files.add(firstImage);
                    product.setMainImage(mainImage);
                    productVariant.setMainImage(files);
                    if (fileList.size() > 1) {
                        productVariant.setProductImages(fileList.subList(1, fileList.size()));
                    }
                }
                //product variants save
                productVariantService.save(productVariant);

                //set seller in variant
                RDSeller seller = sellerService.findByEmail(sellerEmail.trim());
                List<RDProductSeller> productSellers = new ArrayList<>();
                if (seller != null) {
                    Integer quantity = productImportDto.getQuantity();
                    if (quantity == null) quantity = 50;
                    RDProductSeller productSeller = new RDProductSeller();
                    productSeller.setProductId(finalProduct.getId());
                    productSeller.setSellerId(seller.getId());
                    productSeller.setPrice(CommonUtils.roundDecimals(sellerPrice));
                    productSeller.setVariantId(productVariant.getId());
                    productSeller.setQuantity(quantity);
                    productSeller.setSku(skuCode);
                    productSeller.setPriceIncludingGST(0.0);
                    productSeller = productSellerService.save(productSeller);
                    productSellers.add(productSeller);
                    productVariant.setSellers(productSellers);
                }
                productVariant.setVariantSpecifications(variantSpecifications);
                productVariantService.save(productVariant);
                productVariants.add(productVariant);
                ratingArray.put(productImportDto.getRatingArray());
                //variant end
            }

            //filter creation
            List<RDFilterAttribute> filterAttributes = new ArrayList<>();
            if (!filterSet.isEmpty()) {
                filterSet.forEach(filter -> {
                    Optional<RDFilterAttribute> filterAttribute = filterAttributeRepository.findByName(filter.trim().toUpperCase());
                    filterAttribute.ifPresent(filterAttributes::add);
                });
            }

            //category setting
            if (!CommonUtils.isValidString(mainCategoryDisplayName)) {
                continue;
            }
            mainCategoryDisplayName = mainCategoryDisplayName.trim();
            subCategoryDisplayName = subCategoryDisplayName.trim();

            String mainCategoryName = mainCategoryDisplayName.toLowerCase().replaceAll(" ", "-").replaceAll("&", "-");
            String subCategoryName = subCategoryDisplayName.toLowerCase().replaceAll(" ", "-").replaceAll("&", "-");
            //category setting
            List<RDFilterAttribute> filterAttributeList = new ArrayList<>();
            logger.info("Main category name : " + mainCategoryName);
            logger.info("Sub category name : " + subCategoryName);
            Optional<RDCategory> existingcategory = categoryRepository.findByName(mainCategoryName);

            Optional<RDCategory> existingSubCategory = categoryRepository.findByName(subCategoryName);
            List<RDCategory> linkedCategories = new ArrayList<>();
            if (existingcategory.isPresent()) {
                RDCategory category1 = existingcategory.get();
                if (existingSubCategory.isPresent()) {
                    product.setMainCategory(existingSubCategory.get());
                    linkedCategories = categoryService.getParentHierarchy(linkedCategories, existingSubCategory.get());
                } else {
                    if (existingSubCategory.isEmpty() && CommonUtils.isValidString(subCategoryDisplayName)) {
                        String categoryURL = generateCategoryURL(mainCategoryDisplayName);

                        RDCategory category2 = new RDCategory();
                        String subCategoryURL = categoryURL + generateCategoryURL(subCategoryDisplayName);
                        category2.setAttributes(allAttributes);
                        category2.setUrl(subCategoryURL);
                        category2.setDisplayName(subCategoryDisplayName);
                        category2.setName(subCategoryName);
                        category2.setFilters(filterAttributes);
                        if (category1 != null) {
                            category2.setParentId(category1.getId());
                        }
                        category2 = categoryService.save(category2);
                        product.setMainCategory(category2);
                        linkedCategories = categoryService.getParentHierarchy(linkedCategories, category2);

                    } else {
                        product.setMainCategory(category1);
                        linkedCategories = categoryService.getParentHierarchy(linkedCategories, category1);
                    }
                }
            } else {
                String categoryURL = generateCategoryURL(mainCategoryName);
                RDCategory category2 = null;
                RDCategory category1 = null;
                if (existingcategory.isEmpty()) {
                    category1 = new RDCategory();
                    category1.setFilters(filterAttributeList);
                    category1.setAttributes(allAttributes);
                    category1.setDisplayName(mainCategoryDisplayName);
                    category1.setName(mainCategoryName);
                    category1.setUrl(categoryURL);
                    category1.setFilters(filterAttributes);
                    category1 = categoryService.save(category1);

                }

                if (existingSubCategory.isEmpty() && CommonUtils.isValidString(subCategoryDisplayName)) {

                    category2 = new RDCategory();
                    String subCategoryURL = categoryURL + generateCategoryURL(subCategoryName);
                    category2.setFilters(filterAttributeList);
                    category2.setAttributes(allAttributes);
                    category2.setUrl(subCategoryURL);
                    category2.setDisplayName(subCategoryDisplayName);
                    category2.setName(subCategoryName);
                    category2.setFilters(filterAttributes);
                    if (category1 != null) {
                        category2.setParentId(category1.getId());
                    }
                    category2 = categoryService.save(category2);
                    product.setMainCategory(category2);
                    linkedCategories = categoryService.getParentHierarchy(linkedCategories, category2);

                }
                if (category2 == null) {
                    product.setMainCategory(category1);
                    linkedCategories = categoryService.getParentHierarchy(linkedCategories, category1);
                }
            }
            product.setCategories(linkedCategories);
            product.setVariants(productVariants);
            product = productRepository.save(product);
            logger.info("Remaining Products {} Product imported successfully for seller: {} and productId: {}", (productSize - (index - 1)), sellerEmail, productKey);
            ratingArray = ratingArray.getJSONArray(0);
            //rating work
//            for (int i = 0; i < ratingArray.length(); i++) {
//                JSONObject jsonObject = ratingArray.getJSONObject(i);
//                String mobileNumber = jsonObject.optString("mobile");
//                String userName = jsonObject.optString("user");
//                Double rating = jsonObject.optDouble("rating");
//                String review = jsonObject.optString("review");
//                String[] fullName = userName.split(" ");
//
//                String firstName = fullName[0];
//                String lastName = null;
//                if (fullName.length > 1) {
//                    lastName = fullName[1];
//                }
//
//                int days = CommonUtils.randomNumberGenerator(50);
//                Instant createdAt = Instant.now().minus(days, ChronoUnit.DAYS);
//
//                String email = firstName + "." + CommonUtils.getUniqueId() + "@shopperce.com";
//                RDRating rating1 = generateReviewRating(firstName, lastName, CommonUtils.getLong(mobileNumber), email, null, product, rating, review, createdAt);
//            }
        }
    }
    private RDGender getGenderDetails(String stringCellValue) {
        if (CommonUtils.isValidString(stringCellValue)) {
            if (stringCellValue.equalsIgnoreCase("Male")) {
                return RDGender.MALE;
            } else if (stringCellValue.equalsIgnoreCase("Female")) {
                return RDGender.FEMALE;
            } else if (stringCellValue.equalsIgnoreCase("Unisex")) {
                return RDGender.UNISEX;
            }
        }
        return RDGender.NONE;
    }

    private void importMenuBuilder(Iterator<Row> rows) {
        int x = 0;
        while (rows.hasNext()) {
            Row row = rows.next();
            try {
                String categoryName = row.getCell(0).getStringCellValue();
                if (!CommonUtils.isValidString(categoryName)) {
                    logger.info("Category name is blank for row " + x);
                    continue;
                }
                Optional<RDCategory> category = categoryRepository.findByName(categoryName.trim());
                if (category.isEmpty()) {
                    logger.info("Category " + categoryName + " does not exist");
                    continue;
                }
                String displayName = row.getCell(1).getStringCellValue();
                RDMenuType menuType = RDMenuType.SIDEBAR;
                String menuTypeString = row.getCell(2).getStringCellValue();
                if (CommonUtils.isValidString(menuTypeString)) {
                    try {
                        menuType = RDMenuType.valueOf(menuTypeString.toUpperCase());
                    } catch (Exception e) {
                        menuType = RDMenuType.SIDEBAR;
                    }
                }
                String indexString = row.getCell(3).getStringCellValue();
                int index = 1;
                try {
                    if (CommonUtils.isValidString(indexString)) {
                        index = Integer.parseInt(indexString);
                    }
                } catch (NumberFormatException e) {
                    index = 1;
                }
                String partner = row.getCell(4).getStringCellValue();
                if (!CommonUtils.isValidString(partner)) {
                    logger.info("Partner is not valid for row " + x);
                    continue;
                }
                String url = row.getCell(5).getStringCellValue();
                if (!CommonUtils.isValidString(url)) {
                    logger.info("URL is not valid for row " + x);
                    continue;
                }
                Long parentId = getLongCellValue(row.getCell(6));

                // Create the RDMenuBuilder instance
                RDMenuBuilder menuBuilder = new RDMenuBuilder();
                menuBuilder.setDisplayName(displayName);
                menuBuilder.setMenuType(menuType);
                menuBuilder.setCategoryId(category.get().getId()); // Assuming RDCategory has a getId() method
                menuBuilder.setUrl(url);
                menuBuilder.setOrderIndex(index);
                menuBuilder.setPartner(partner);
                menuBuilder.setParentId(parentId);
                // Assuming iconMediaName can be set or is optional
                // menuBuilder.setIconMediaName(iconMediaName);

                // Save the RDMenuBuilder to the repository
                menuBuilderService.save(menuBuilder); // Assuming you have a menuBuilderRepository for saving

                logger.info("MenuBuilder saved for row " + x);
            } catch (Exception e) {
                logger.error("Error processing row " + x + ": " + e.getMessage(), e);
            }
            x++;
        }
    }

    private void importSellers(Iterator<Row> rows) {
        while (rows.hasNext()) {
            Row row = rows.next();
            try {
                String firstName = row.getCell(0).getStringCellValue();
                String lastName = row.getCell(1).getStringCellValue();
                String email = row.getCell(2).getStringCellValue();
                String phoneNumber = row.getCell(3).getStringCellValue();
                String address = row.getCell(4).getStringCellValue();
                String city = row.getCell(5).getStringCellValue();
                String state = row.getCell(6).getStringCellValue();
                String postalCode = row.getCell(7).getStringCellValue();
                String country = row.getCell(8).getStringCellValue();

                RDSeller seller = new RDSeller();
                seller.setFirstName(firstName);
                seller.setLastName(lastName);
                seller.setEmail(email);
                seller.setMobileNumber(phoneNumber);
                seller.setAddress(address);
                seller.setCity(city);
                seller.setState(state);
                seller.setPostalCode(postalCode);
                seller.setCountry(country);
                seller.setVisibility(true);


                sellerRepository.save(seller);
            } catch (Exception e) {
                logger.error("Error in import", e);
            }
        }
    }


    private void importCategories(Iterator<Row> rows) {
        while (rows.hasNext()) {
            Row row = rows.next();
            String name = getStringCellValue(row.getCell(1));
            if (!CommonUtils.isValidString(name)) continue;
            System.out.println("Category Name " + name);
            Optional<RDCategory> existingCategory = categoryRepository.findByName(name);
            RDCategory category;
            category = existingCategory.orElseGet(RDCategory::new);

            Long parentId = getLongCellValue(row.getCell(0));
            if (parentId != null && parentId.equals(0)) {
                parentId = null;
            }
            category.setParentId(parentId);
            category.setName(name); // name
            category.setDisplayName(getStringCellValue(row.getCell(2))); // displayName
            category.setTitle(getStringCellValue(row.getCell(3))); // title
            category.setDescription(getStringCellValue(row.getCell(4))); // description
            category.setUrl(getStringCellValue(row.getCell(5))); // url
            category.setSortingOrder(getIntCellValue(row.getCell(6)));
            category.setVisibility(true);

            String backgroundImage = getStringCellValue(row.getCell(7));
            if (CommonUtils.isValidString(backgroundImage)) {
                category.setBackgroundImage(fileService.getFileObjectFromUrl(backgroundImage));
            }

            String thumbnailImage = getStringCellValue(row.getCell(8));
            if (CommonUtils.isValidString(thumbnailImage)) {
                category.setThumbnailImage(fileService.getFileObjectFromUrl(thumbnailImage));
            }

            String bannerImage = getStringCellValue(row.getCell(9));
            if (CommonUtils.isValidString(bannerImage)) {
                category.setBannerImage(fileService.getFileObjectFromUrl(bannerImage));
            }
            categoryRepository.save(category);
            categoryService.setHierrachyUrl(category);
            String attributeIds = getStringCellValue(row.getCell(10));
            if (CommonUtils.isValidString(attributeIds)) {
                List<String> attributeIdList = Arrays.asList(attributeIds.split(","));
                for (String attributeIdString : attributeIdList) {
                    if (CommonUtils.isValidString(attributeIdString)) {
                        Long attributeId = Long.parseLong(attributeIdString);
                        if (attributeId != null) {
                            Optional<RDAttribute> attributeOpt = attributeRepository.findById(attributeId);
                            if (attributeOpt.isPresent()) {
                                RDAttribute attribute = attributeOpt.get();

                                if (category.getAttributes() != null) {
                                    if (!category.getAttributes().contains(attribute)) {
                                        category.getAttributes().add(attribute);
                                    }
                                } else {
                                    category.addAttribute(attribute);
                                }
                                if (attribute.getCategories() != null) {
                                    if (!attribute.getCategories().contains(category)) {
                                        attribute.getCategories().add(category);
                                    }
                                } else {
                                    attribute.addCategory(category);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

//import json category

    public void importCategoriesFromMultipartFile(MultipartFile file) throws IOException {
        // Parse the uploaded JSON file into a List of Maps
        List<Map<String, Object>> categories = parseJsonFile(file);

        // Start the recursive import with no parent (root categories)
        importCategories(categories, null);
    }

    /**
     * Recursive method to import categories and their children.
     */
    @Transactional
    private void importCategories(List<Map<String, Object>> categories, Long parentId) {
        for (Map<String, Object> categoryData : categories) {
            String url = (String) categoryData.get("url");
            Optional<RDCategory> categoryEntity = categoryRepository.findByUrl(url);
            if (categoryEntity.isEmpty()) {
                RDCategory category = new RDCategory();
                category.setName((String) categoryData.get("name"));
                category.setDisplayName((String) categoryData.get("display_name"));
                category.setUrl(url);
                category.setParentId(parentId);

                // Process attribute IDs
                String attributeIdsStr = (String) categoryData.get("attribute_id");
                List<Long> attributeIds = parseAttributeIds(attributeIdsStr);
                List<RDAttribute> attributes = new ArrayList<>();
                for (Long attributeId : attributeIds) {
                    Optional<RDAttribute> attribute = attributeRepository.findById(attributeId);
                    if (attribute.isPresent()) {
                        attributes.add(attribute.get());
                    }
                }
                category.setAttributes(attributes);

                // Save the category
                RDCategory savedCategory = categoryRepository.save(category);
                categoryService.setHierrachyUrl(savedCategory);
                // Recursively import child categories
                List<Map<String, Object>> children = (List<Map<String, Object>>) categoryData.get("children");
                if (children != null && !children.isEmpty()) {
                    importCategories(children, savedCategory.getId());
                }
            }
        }
    }

    /**
     * Parses attribute IDs from a comma-separated string.
     */
    private List<Long> parseAttributeIds(String attributeIdsStr) {
        return Arrays.stream(attributeIdsStr.split(","))
                .map(Long::valueOf)
                .collect(Collectors.toList());
    }


    private void mapAttributesWithCategory(Iterator<Row> rows) {
        List<RDAttribute> attributesToSave = new ArrayList<>();
        List<RDCategory> categoriesToSave = new ArrayList<>();

        while (rows.hasNext()) {
            Row row = rows.next();
            Long attributeId = null;
            String categoryName = null;
            int count = 0;
            for (Iterator<Cell> it = row.cellIterator(); it.hasNext(); ) {
                Cell cell = it.next();
                String value = null;

                if (cell.getCellType() == CellType.STRING) {
                    value = getStringCellValue(cell);
                } else if (cell.getCellType() == CellType.NUMERIC) {
                    value = getLongCellValue(cell).intValue() + "";
                }

                if (count == 0) {
                    categoryName = value;
                } else if (count == 1) {
                    attributeId = CommonUtils.getLong(value);
                }
                count++;
            }
            if (attributeId == null || !CommonUtils.isValidString(categoryName)) continue;

            // Fetch attribute and category
            Optional<RDAttribute> attributeOpt = attributeRepository.findById(attributeId);
            Optional<RDCategory> categoryOpt = categoryRepository.findByName(categoryName);

            if (attributeOpt.isPresent() && categoryOpt.isPresent()) {
                RDAttribute attribute = attributeOpt.get();
                RDCategory category = categoryOpt.get();

                if (category.getAttributes() != null) {
                    if (!category.getAttributes().contains(attribute)) {
                        category.getAttributes().add(attribute);
                        attributesToSave.add(attribute);
                    }
                } else {
                    category.addAttribute(attribute);
                    attributesToSave.add(attribute);
                }
                if (attribute.getCategories() != null) {
                    if (!attribute.getCategories().contains(category)) {
                        attribute.getCategories().add(category);
                        categoriesToSave.add(category);
                    }
                } else {
                    attribute.addCategory(category);
                    categoriesToSave.add(category);
                }
            }
        }

        // Save changes in batches to improve performance
        if (!attributesToSave.isEmpty()) {
            attributeRepository.saveAll(attributesToSave);
        }
        if (!categoriesToSave.isEmpty()) {
            categoryRepository.saveAll(categoriesToSave);
        }
    }


    private void importPartners(Iterator<Row> rows) {
        //while (rows.hasNext()) {
        //Row row = rows.next();
        // Process each row for partners
        // Example: String partnerName = row.getCell(0).getStringCellValue();
        //}
    }

    private Long getLongCellValue(Cell cell) {
        return cell == null ? null : (long) cell.getNumericCellValue();
    }

    private Double getDoubleCellValue(Cell cell) {
        return getDoubleCellValue(cell, false);
    }

    private Double getDoubleCellValue(Cell cell, boolean isIgnoreRound) {
        Double value = 0.0;
        try {
            value = cell.getNumericCellValue();
            if (!isIgnoreRound) {
                value = CommonUtils.roundDecimals(value);
            }

        } catch (Exception e) {
            value = 0.0;
        }
        return value;
    }

    private Boolean getBooleanCellValue(Cell cell) {
        return cell == null ? null : cell.getBooleanCellValue();
    }

    private String getStringCellValue(Cell cell) {
        return cell == null ? null : cell.getStringCellValue();
    }

    private Integer getIntCellValue(Cell cell) {
        Integer value = 0;
        try {
            value = cell == null ? null : (int) cell.getNumericCellValue();
        } catch (Exception e) {
            value = 0;
        }
        return value;
    }

    private List<Map<String, Object>> parseJsonFile(MultipartFile file) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(file.getInputStream(), new TypeReference<>() {
        });
    }


    public String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                if (CommonUtils.isValidString(cell.getStringCellValue())) {
                    return cell.getStringCellValue().trim();
                }
                return null;

            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }

            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());

            case FORMULA:
                try {
                    // Handle formulas that evaluate to string or numeric values
                    return cell.getStringCellValue();
                } catch (IllegalStateException e) {
                    try {
                        return String.valueOf(cell.getNumericCellValue());
                    } catch (IllegalStateException ex) {
                        return handleFormulaError(cell);
                    }
                }

            case ERROR:
                return handleFormulaError(cell);

            default:
                return "";
        }
    }

    private String handleFormulaError(Cell cell) {
        byte errorCode = cell.getErrorCellValue();
        FormulaError formulaError = FormulaError.forInt(errorCode);

        if (formulaError == FormulaError.NA) {
            return "#N/A";  // Customize the handling of #N/A errors
        } else {
            return "#N/A";  // For other error types
        }
    }

    public static String validateSize(String inputSize) {
        // Predefined valid sizes
        String[] validSizes = {"XL", "XXL", "L", "M", "Large", "Extra Large"};

        // Check if the input size matches any valid size
        for (String size : validSizes) {
            if (size.equalsIgnoreCase(inputSize)) {
                return size; // Return the matching size
            }
        }

        return null; // Return null if no match is found
    }

    public String generateCategoryURL(String category) {
        if (category == null || category.isEmpty()) {
            return "/";
        }
        category = category.toLowerCase();
        // Normalize the string to remove accents, e.g., "Café" -> "Cafe"
        String normalized = Normalizer.normalize(category, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");

        // Replace non-alphanumeric characters (including spaces) with hyphens
        String name = normalized.replaceAll("[^a-zA-Z0-9]", "-");

        // Replace multiple hyphens with a single one
        name = name.replaceAll("-{2,}", "-");

        // Trim any trailing or leading hyphens
        name = name.replaceAll("^-|-$", "");
        Optional<RDCategory> category1  = categoryService.findByName(name);
        if(category1.isPresent()) {
            return category1.get().getUrl();
        }

        // Convert to lowercase
        return "/" + name.toLowerCase();
    }

    public void recoverImages(MultipartFile file, String sellerEmail, Integer sheetNumber) {
        sheetNumber = !CommonUtils.isValidInteger(sheetNumber) ? 0 : sheetNumber;
        RDSeller seller = sellerService.findByEmail(sellerEmail.trim());
        logger.info("Seller email {}, seller obj {}", sellerEmail, seller);
        if (seller != null) {
            try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
                Sheet sheet = workbook.getSheetAt(sheetNumber);
                Iterator<Row> rows = sheet.iterator();
                int x = 0;
                logger.info("Rows hashcode {}", rows.hashCode());
                while (rows.hasNext()) {
                    if (x == 0) {
                        rows.next();
                    }
                    x++;
                    Row row = rows.next();
                    String skuCode = row.getCell(3).getStringCellValue().trim();
                    System.out.println(skuCode);
                    if (!CommonUtils.isValidString(skuCode)) {
                        logger.info("SKU CODE  is blank for row " + x);
                        continue;
                    }


                    List<RDProductSeller> productSellers = sellerRepository.findAllBySkuAndSellerId(skuCode, seller.getId());
                    if (productSellers == null || productSellers.isEmpty()) continue;

                    String brand = row.getCell(12).getStringCellValue().trim();
                    if (!CommonUtils.isValidString(brand)) {
                        logger.info("Brand is blank for row " + x);
                        continue;
                    }

                    String imageURL = getCellValue(row.getCell(23));
                    if (!CommonUtils.isValidString(imageURL)) {
                        imageURL = brand + "/" + skuCode + "/";
                    }

                    String filePathLocation = readFilePath + imageURL;
                    Path filePath = Paths.get(filePathLocation);

                    logger.info("image path {} ", filePathLocation);
                    logger.info("Productseller ", productSellers);

                    for (RDProductSeller productSeller : productSellers) {
                        Optional<RDProductVariant> productVariantEntity = productVariantService.findById(productSeller.getVariantId());
                        if (productVariantEntity.isEmpty()) continue;

                        RDProductVariant productVariant = productVariantEntity.get();

                        List<RDFile> productImages = new ArrayList<>();
                        productImages.add(productVariant.getMainImage().getFirst());
                        productImages.addAll(productVariant.getProductImages());
                        List<String> files = fileService.updateExistingPathFile(filePath, productImages, "DS_Store");
                        System.out.println(files);
                        logger.info("Files {} ", files);
                    }

                }
            } catch (Exception e) {
                logger.error(e.getMessage());
            }
        }
    }


    public void updateProductDetails(MultipartFile file, String sellerEmail, Integer sheetNumber) {
        sheetNumber = !CommonUtils.isValidInteger(sheetNumber) ? 0 : sheetNumber;
        RDSeller seller = sellerService.findByEmail(sellerEmail.trim());
        if (seller != null) {
            try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {

                Map<Long, Double> productLowestPrice = new HashMap<>();

                Sheet sheet = workbook.getSheetAt(sheetNumber);
                Iterator<Row> rows = sheet.iterator();
                int x = 0;
                while (rows.hasNext()) {
                    if (x == 0) {
                        rows.next();
                    }
                    x++;
                    Row row = rows.next();
                    String productIdString = getCellValue(row.getCell(0));
                    logger.info("Sheet Product id  {}", productIdString);
                    if (!CommonUtils.isValidString(productIdString)) {
                        logger.info("Sheet Product id {} is blank for row {} ", productIdString, x);
                        continue;
                    }
                    String skuCode = row.getCell(3).getStringCellValue().trim();
                    if (!CommonUtils.isValidString(skuCode)) {
                        logger.info("SKU CODE  is blank for row " + x);
                        continue;
                    }

                    Integer stockQuantity = getIntCellValue(row.getCell(21));
                    if (stockQuantity == null) stockQuantity = 0;

                    Double gst = Double.parseDouble(getCellValue(row.getCell(22)));

                    logger.info("Sku code {}", skuCode);
                    List<RDProductSeller> productSellers = productSellerRepository.findAllBySkuAndSellerId(skuCode, seller.getId());

                    if (productSellers != null) {
                        for (RDProductSeller productSeller : productSellers) {
                            if (productSeller == null) continue;

                            Double finalPrice = getDoubleCellValue(row.getCell(29));
                            Double mrp = getDoubleCellValue(row.getCell(30));
                            Double sellerPrice = getDoubleCellValue(row.getCell(31));
                            Optional<RDProductVariant> productVariantEntity = productVariantService.findById(productSeller.getVariantId());
                            if (productVariantEntity.isEmpty()) continue;
                            RDProductVariant productVariant = productVariantEntity.get();
                            if (finalPrice > 0.0) {
                                productVariant.setPrice(finalPrice);
                            } else {
                                stockQuantity = 0;
                            }
                            if (mrp > 0.0) {
                                productVariant.setMrp(mrp);
                            }
                            if (sellerPrice > 0.0) {
                                productVariant.setSellerPrice(sellerPrice);
                                productSeller.setPrice(sellerPrice);
                            }

                            productSeller.setQuantity(stockQuantity);
                            productVariantService.save(productVariant);

                            RDProduct product = productVariant.getProduct();
                            logger.debug("DataImport logs: before update product gst {}", product.getGst());
                            product.setGst(gst);
                            productRepository.save(product);

                            logger.debug("DataImport logs: after update product gst {}", product.getGst());

                            List<RDPartnerProductVariantSeller> partnerProductVariantSellers = partnerProductVariantSellerRepository.findAllByProductIdAndVariantIdAndSellerId(productSeller.getProductId(), productVariant.getId(), seller.getId());

                            if (partnerProductVariantSellers != null && !partnerProductVariantSellers.isEmpty()) {
                                for (RDPartnerProductVariantSeller partnerProductSeller : partnerProductVariantSellers) {

                                    if (finalPrice > 0.0) {
                                        partnerProductSeller.setPrice(finalPrice);
                                        partnerProductSeller.setSellerPriceAmount(sellerPrice);
                                    }

                                    partnerProductSeller.setQuantity(stockQuantity);
                                    partnerProductVariantSellerRepository.save(partnerProductSeller);

                                    Long productId = partnerProductSeller.getProductId();

                                    if (finalPrice > 0.0) {
                                        if (productLowestPrice.containsKey(productId)) {
                                            if (productLowestPrice.get(productId) > finalPrice) {
                                                productLowestPrice.put(productId, finalPrice);
                                            }
                                        } else {
                                            productLowestPrice.put(productId, finalPrice);
                                        }
                                    }
                                }
                            }

                            productSeller.setQuantity(stockQuantity);
                            productSellerService.save(productSeller);
                            logger.info("SKU Quantity {} updated ", skuCode);
                        }
                    }
                }

                productLowestPrice.forEach((key, value) -> {
                    List<RDPartnerProduct> partnerProducts = partnerProductRepository.findAllByProductId(key);
                    if (partnerProducts != null && !partnerProducts.isEmpty()) {
                        for (RDPartnerProduct partnerProduct : partnerProducts) {
                            partnerProduct.setLowestPrice(value);
                            partnerProductRepository.save(partnerProduct);
                            logger.info("PartnerProduct product id {} and partner {} saved", partnerProduct.getProductId(), partnerProduct.getPartner());
                        }
                    }
                });

            } catch (Exception e) {
                logger.error(e.getMessage());
            }
        }
    }
}