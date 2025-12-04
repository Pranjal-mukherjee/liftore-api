package com.liftore.apis.serviceimpl;

import com.liftore.apis.base.RDHeaderService;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.component.RDPriceCalculator;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.common.RDProductPriceShareDto;
import com.liftore.apis.dto.user.cart.RDUserCartDetailResponseDto;
import com.liftore.apis.dto.user.cart.RDUserCartRequestDto;
import com.liftore.apis.dto.variant.RDProductVariantResponseDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.enums.RDDeliveryServices;
import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.external.apis.service.IRDDeliveredAvailabilityService;
import com.liftore.apis.external.apis.service.IRDDeliveryService;
import com.liftore.apis.external.apis.serviceimpl.RDDelhiveryDeliveryService;
import com.liftore.apis.external.apis.serviceimpl.RDShiprocketDeliveryService;
import com.liftore.apis.repository.RDProductSellerRepository;
import com.liftore.apis.repository.RDUserCartRepository;
import com.liftore.apis.service.*;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.ByteBuffer;
import java.util.*;

@Service
public class RDUserCartService implements IRDUserCartService {
    private final Logger logger = LoggerFactory.getLogger(RDUserCartService.class);

    private final RDUserCartRepository cartRepository;
    private final IRDUserService userService;
    private final IRDProductService productService;
    private final IRDProductVariantService productVariantService;
    private final RDHeaderService headerService;
    private final IRDPartnerProductVariantSellerService partnerProductVariantSellerService;
    private final DataConverter dataConverter;
    private final IRDSellerService sellerService;
    private final IRDDeliveredAvailabilityService deliveredAvailabilityService;
    private final RDProductSellerRepository productSellerRepository;
    public RDUserCartService(RDUserCartRepository cartRepository, IRDUserService userService, IRDProductService productService, IRDProductVariantService productVariantService, RDHeaderService headerService, IRDPartnerProductVariantSellerService partnerProductVariantSellerService, DataConverter dataConverter, IRDSellerService sellerService, IRDDeliveredAvailabilityService deliveredAvailabilityService, RDProductSellerRepository productSellerRepository) {
        this.cartRepository = cartRepository;
        this.userService = userService;
        this.productService = productService;
        this.productVariantService = productVariantService;
        this.headerService = headerService;
        this.partnerProductVariantSellerService = partnerProductVariantSellerService;
        this.dataConverter = dataConverter;
        this.sellerService = sellerService;
        this.deliveredAvailabilityService = deliveredAvailabilityService;
        this.productSellerRepository = productSellerRepository;
    }

    @Override
    public RDUserCart save(RDUserCartRequestDto cartRequestDto) {
        int quantity = cartRequestDto.getQuantity();
        validateQuantity(quantity > 10, "Maximum 10 quantity allowed for a product", HttpStatus.BAD_REQUEST);
        RDUser user = userService.findByMobileNumber(CommonUtils.getUserName());
        if (user == null) {
            throw new RDBaseException("Unauthorized", HttpStatus.UNAUTHORIZED.value());
        }
        RDPartnerProductVariantSeller partnerProductVariantSeller = partnerProductVariantSellerService.findByProductIdAndVariantIdAndPartner(cartRequestDto.getProductId(), cartRequestDto.getProductVariantId(), headerService.getPartner());
        if (partnerProductVariantSeller == null) {
            throw new RDBaseException("Product not found", HttpStatus.NOT_FOUND.value());
        }
        String partnerName = headerService.getPartner();
        RDUserCart userCart = getUserCart(cartRequestDto, user, partnerName);
        return cartRepository.save(userCart);
    }

    @Transactional
    @Override
    public RDUserCart update(Long cartId, RDUserCartRequestDto cartRequestDto) {
        RDUser user = userService.findByMobileNumber(CommonUtils.getUserName());
        if (user == null) {
            throw new RDBaseException("Unauthorized", HttpStatus.UNAUTHORIZED.value());
        }
        String partnerName = headerService.getPartner();
        RDPartnerProductVariantSeller partnerProductVariantSeller = partnerProductVariantSellerService.findByProductIdAndVariantIdAndPartner(cartRequestDto.getProductId(), cartRequestDto.getProductVariantId(), partnerName);
        if (partnerProductVariantSeller == null) {
            throw new RDBaseException("Product not found", HttpStatus.NOT_FOUND.value());
        }
        RDUserCart existingCart = cartRepository.findByIdAndPartner(cartId, partnerName).orElseThrow();

        Integer quantity = cartRequestDto.getQuantity();
        validateQuantity(quantity > 10, "Maximum 10 quantity allowed for a product", HttpStatus.BAD_REQUEST);
        RDProduct product = productService.findById(cartRequestDto.getProductId()).orElseThrow();
        RDProductVariant productVariant = productVariantService.findById(cartRequestDto.getProductVariantId()).orElseThrow();

        existingCart.setUser(user);
        existingCart.setProductId(product.getId());
        existingCart.setVariantId(productVariant.getId());
        existingCart.setQuantity(quantity);
        existingCart.setPartner(partnerName);
        cartRepository.save(existingCart);
        return existingCart;
    }

    @Override
    public RDUserCartDetailResponseDto findByUser(Long addressId, String paymentType) {
        String mobileNumber = CommonUtils.getUserName();
        if (CommonUtils.isValidString(mobileNumber)) {
            RDUser user = userService.findByVerifiedMobileNumber(mobileNumber);
            if (user != null) {
                return getUserCartProductDetailsWithCost(user, headerService.getPartner(), addressId, paymentType);
            }
        }
        return null;
    }

    @Transactional
    @Override
    public RDUserCartDetailResponseDto saveAll(List<RDUserCartRequestDto> cartRequestDtos) {
        RDUser user = userService.findByVerifiedMobileNumber(CommonUtils.getUserName());
        if (user == null) {
            throw new RDBaseException("Unauthorized", HttpStatus.UNAUTHORIZED.value());
        }
        String partnerName = headerService.getPartner();
        List<RDUserCart> userCarts = new ArrayList<>();
        if (cartRequestDtos != null && !cartRequestDtos.isEmpty()) {
            cartRequestDtos.forEach(cartRequestDto -> {
                Long productId = cartRequestDto.getProductId();
                Long productVariantId = cartRequestDto.getProductVariantId();
                RDProductStatus cartStatus = RDProductStatus.IN_CART;
                RDUserCart userCart = cartRepository.findByUserAndPartnerAndProductIdAndVariantIdAndStatus(user, partnerName, productId, productVariantId, cartStatus);
                if (userCart != null) {
                    Integer quantity = cartRequestDto.getQuantity();
                    quantity += userCart.getQuantity();
                    userCart.setQuantity(quantity);
                    userCart = cartRepository.save(userCart);
                    userCarts.add(userCart);
                } else {
                    userCart = new RDUserCart();
                    Optional<RDProduct> product = productService.findById(productId);
                    Optional<RDProductVariant> productVariant = productVariantService.findById(productVariantId);
                    if (product.isEmpty() || productVariant.isEmpty()) {
                        throw new RDBaseException("Product not found", HttpStatus.NOT_FOUND.value());
                    }
                    userCart.setUser(user);
                    userCart.setProductId(productId);
                    userCart.setVariantId(productVariantId);
                    userCart.setQuantity(cartRequestDto.getQuantity());
                    userCart.setStatus(cartStatus);
                    userCart.setPartner(partnerName);
                    userCart = cartRepository.save(userCart);
                    userCarts.add(userCart);
                }
            });
        }
        if (!userCarts.isEmpty()) {
            return getUserCartProductDetailsWithCost(user, partnerName);
        }
        return null;
    }

    @Override
    public RDUserCartDetailResponseDto findAllProductVariantsDetailByCartItems(List<RDUserCartRequestDto> cartRequestDtos) {
        return getCartProductDetailsWithCost(cartRequestDtos);
    }

    @Override
    public Long findByTotalCount() {
        RDUser user = userService.findByMobileNumber(CommonUtils.getUserName());
        if (user == null) {
            throw new RDBaseException("Unauthorized", HttpStatus.UNAUTHORIZED.value());
        }
        List<RDUserCart> userCarts = cartRepository.findAllByUserAndPartnerAndStatus(user, headerService.getPartner(), RDProductStatus.IN_CART);
        if (userCarts != null) {
            long sum = 0;
            for (RDUserCart userCart : userCarts) {
                sum += userCart.getQuantity();
            }
            return sum;
        } else {
            return 0l;
        }
    }

    @Transactional
    @Override
    public void delete(Long id) {
        RDUser user = userService.findByVerifiedMobileNumber(CommonUtils.getUserName());
        if (user == null) {
            throw new RDBaseException("Permission Denied", HttpStatus.FORBIDDEN.value());
        }
        cartRepository.deleteByUserAndIdAndPartner(user, id, headerService.getPartner());
    }

    private RDUserCart getUserCart(RDUserCartRequestDto cartRequestDto, RDUser user, String partnerName) {
        Long productId = cartRequestDto.getProductId();
        Long productVariantId = cartRequestDto.getProductVariantId();
        RDProductStatus cartStatus = RDProductStatus.IN_CART;
        Long totalVariantProductQuantity = productSellerRepository.findByVariantId(productVariantId);
        RDUserCart userCart = cartRepository.findByUserAndPartnerAndProductIdAndVariantIdAndStatus(user, partnerName, productId, productVariantId, cartStatus);
        if (userCart != null) {
            Integer quantity = cartRequestDto.getQuantity();
            quantity += userCart.getQuantity();
            validateQuantity(quantity > 10, "Maximum 10 quantity allowed for a product", HttpStatus.BAD_REQUEST);
            validateQuantity(quantity > totalVariantProductQuantity , "You’ve hit the stock limit! You can’t add more than " +totalVariantProductQuantity +" units in total.", HttpStatus.BAD_REQUEST);
            userCart.setQuantity(quantity);
            return userCart;
        }

        userCart = new RDUserCart();
        RDProduct product = productService.findById(productId).orElseThrow();
        RDProductVariant productVariant = productVariantService.findById(productVariantId).orElseThrow();
        if (product == null || productVariant == null) {
            throw new RDBaseException("Product not found", HttpStatus.NOT_FOUND.value());
        }
        userCart.setUser(user);
        userCart.setProductId(product.getId());
        userCart.setVariantId(productVariant.getId());
        userCart.setQuantity(cartRequestDto.getQuantity());
        userCart.setStatus(cartStatus);
        userCart.setPartner(partnerName);
        userCart.setProductCode(product.getProductCode());
        return userCart;
    }

    private RDUserCartDetailResponseDto getCartProductDetailsWithCost(List<RDUserCartRequestDto> cartRequestDtos) {
        if (cartRequestDtos != null && !cartRequestDtos.isEmpty()) {
            Map<Long, Integer> variantQuantityMapping = new HashMap<>();

            cartRequestDtos.forEach(cartRequestDto -> {
                Long variantId = cartRequestDto.getProductVariantId();
                if (CommonUtils.isValidLong(variantId)) {
                    Integer quantity = cartRequestDto.getQuantity();
                    if (!CommonUtils.isValidInteger(quantity)) quantity = 1;
                    if (!variantQuantityMapping.containsKey(variantId)) {
                        variantQuantityMapping.put(variantId, quantity);
                    } else {
                        quantity += variantQuantityMapping.get(variantId);
                        variantQuantityMapping.put(variantId, quantity);
                    }
                }
            });
            if (!variantQuantityMapping.isEmpty()) {
                List<Long> variantIds = new ArrayList<>(variantQuantityMapping.keySet());
                if (!variantIds.isEmpty()) {

                    String partnerName = headerService.getPartner();
                    List<RDPartnerProductVariantSeller> partnerProductVariantSellers = partnerProductVariantSellerService.findAllByPartnerAndVariantIds(partnerName, variantIds);
                    if (partnerProductVariantSellers != null && !partnerProductVariantSellers.isEmpty()) {
                        Double totalShippingCost = 0.0;
                        Double totalPrice = 0.0;

                        List<RDProductVariantResponseDto> productVariantResponseDtos = new ArrayList<>();
                        for (RDPartnerProductVariantSeller variantData : partnerProductVariantSellers) {
                            Optional<RDProductVariant> productVariant = productVariantService.findById(variantData.getVariantId());
                            if (productVariant.isPresent()) {
                                RDProductVariant variant = productVariant.get();
                                RDProductVariantResponseDto productVariantResponseDto = dataConverter.convertToDto(variant, RDProductVariantResponseDto.class);
                                Double price = variantData.getPrice();
                                productVariantResponseDto.setPrice(price);
                                Integer quantity = variantQuantityMapping.get(variantData.getVariantId());
                                price = quantity * price;
                                totalPrice += price;

                                productVariantResponseDto.setProductId(variantData.getProductId());
                                productVariantResponseDto.setSelectedQuantity(quantity);
                                productVariantResponseDto.setSellers(null);
                                productVariantResponseDto.setProductCode(variant.getProduct().getProductCode());
                                productVariantResponseDto.setStockQuantity(variant.getSellers().getFirst().getQuantity());
                                productVariantResponseDtos.add(productVariantResponseDto);
                            }
                        }

                        RDUserCartDetailResponseDto userCartDetailResponseDto = new RDUserCartDetailResponseDto();
                        userCartDetailResponseDto.setProductVariants(productVariantResponseDtos);

                        userCartDetailResponseDto.setShippingCost(totalShippingCost);
                        userCartDetailResponseDto.setTotalProductPrice(totalPrice);
                        userCartDetailResponseDto.setOverallPrice(totalPrice);
                        return userCartDetailResponseDto;
                    }
                }
            }
        }
        return null;
    }

    private RDUserCartDetailResponseDto getUserCartProductDetailsWithCost(RDUser user, String partner) {
        return getUserCartProductDetailsWithCost(user, partner, null, null);
    }

    private RDUserCartDetailResponseDto getUserCartProductDetailsWithCost(RDUser user, String partner, Long addressId, String paymentType) {
        List<Object[]> partnerProductVariantSellersData = partnerProductVariantSellerService.findAllUserCartProductByUserAndPartner(user, partner);
        if (partnerProductVariantSellersData != null && !partnerProductVariantSellersData.isEmpty()) {
            List<RDProductVariantResponseDto> productVariantResponseDtos = new ArrayList<>();
            Double overallProductsAmount = 0.0;
            Double overallShippingCost = 0.0;
            Double overallPaidAmount = 0.0;

            RDUserAddress userAddress = null;
            Integer deliveryPinCode = null;
            boolean isServiceAvailable = false;
            IRDDeliveryService deliveryService = null;

            // check for address validity
            if (CommonUtils.isValidLong(addressId) && user.getAddresses() != null) {
                for (RDUserAddress address : user.getAddresses()) {
                    if (address.getId().equals(addressId)) {
                        userAddress = address;
                        deliveryPinCode = CommonUtils.getInteger(userAddress.getPinCode());
                        break;
                    }
                }
            }

            Map<Long, JSONObject> productShippingDetails = new HashMap<>();

            //user cart data
            for (Object[] dataObj : partnerProductVariantSellersData) {
                Long cartId = ((Number) dataObj[0]).longValue();
                Integer quantityBuy = (Integer) dataObj[1];
                Long productId = ((Number) dataObj[2]).longValue();
                Long variantId = ((Number) dataObj[3]).longValue();
                Double productPrice = ((Number) dataObj[4]).doubleValue();

                Integer quantity = quantityBuy;
                UUID productCode = null;

                //total products of a shipment price
                Double totalProductsPrice = 0.0;

                //check if service available
                if (!isServiceAvailable && CommonUtils.isValidInteger(deliveryPinCode)) {
                    deliveryService = deliveredAvailabilityService.getInstance(variantId, deliveryPinCode, quantity);
                    if (deliveryService != null) {
                        isServiceAvailable = true;
                    }

                }

                if (dataObj[5] instanceof byte[]) {
                    byte[] uuidBytes = (byte[]) dataObj[5];
                    ByteBuffer byteBuffer = ByteBuffer.wrap(uuidBytes);
                    long mostSigBits = byteBuffer.getLong();
                    long leastSigBits = byteBuffer.getLong();
                    productCode = new UUID(mostSigBits, leastSigBits);
                } else {
                    throw new ClassCastException("Expected a byte array for UUID conversion.");
                }

                double sellerPrice = ((Number) dataObj[8]).doubleValue();
                long sellerId = ((Number) dataObj[9]).longValue();
                RDSeller seller = sellerService.findById(sellerId);
                RDDeliveryServices deliveryServiceName = null;
                if(deliveryService != null) {
                    deliveryServiceName = deliveryService.getDeliveryServiceType();
                }
                RDProductPriceShareDto productPriceShareDto = RDPriceCalculator.calculatePrice(productPrice * quantityBuy, sellerPrice * quantityBuy, paymentType,seller,deliveryServiceName);
                double deliveryBearableAmount = productPriceShareDto.getShippingCostAmount();
                Optional<RDProductVariant> productVariant = productVariantService.findById(variantId);
                if (productVariant.isPresent()) {
                    RDProductVariant variant = productVariant.get();
                    RDProductVariantResponseDto productVariantResponseDto = dataConverter.convertToDto(variant, RDProductVariantResponseDto.class);
                    productVariantResponseDto.setPrice(productPrice);

                    //get basic details of product
                    if (userAddress != null && isServiceAvailable) {
                        Double weight = variant.getShippingWeight() * quantityBuy;
                        if (weight == null) {
                            weight = 0.5;
                        }
                        Integer breadth = variant.getPackageBreadth();
                        if (breadth == null) {
                            breadth = 0;
                        }
                        Integer height = variant.getPackageHeight();
                        if (height == null) {
                            height = 0;
                        }
                        Integer length = variant.getPackageLength();
                        if (length == null) {
                            length = 0;
                        }

                        //make products group based on the seller
                        JSONObject obj = null;
                        if (productShippingDetails.containsKey(sellerId)) {
                            obj = productShippingDetails.get(sellerId);
                            weight += obj.getDouble("weight");
                            breadth += obj.getInt("breadth");
                            height += obj.getInt("height");
                            quantity += obj.getInt("quantity");
                            length += obj.getInt("length");
                            deliveryBearableAmount += obj.getInt("deliveryBearableAmount");
                            totalProductsPrice = obj.getDouble("totalProductsPrice");
                        } else {
                            obj = new JSONObject();
                        }
                        obj.put("weight", weight);
                        obj.put("breadth", breadth);
                        obj.put("height", height);
                        obj.put("quantity", quantity);
                        obj.put("length", length);
                        obj.put("deliveryBearableAmount", (deliveryBearableAmount));
                        productPrice *= quantityBuy;

                        totalProductsPrice += productPrice;
                        obj.put("totalProductsPrice", totalProductsPrice);
                        productShippingDetails.put(sellerId, obj);
                    } else {
                        overallProductsAmount += (productPrice * quantityBuy);
                        overallPaidAmount += overallProductsAmount;
                    }

                    productVariantResponseDto.setProductId(productId);
                    productVariantResponseDto.setSelectedQuantity(quantityBuy);
                    productVariantResponseDto.setCartId(cartId);
                    productVariantResponseDto.setSellers(null);
                    productVariantResponseDto.setProductCode(productCode);
                    productVariantResponseDto.setStockQuantity(variant.getSellers().getFirst().getQuantity());
                    productVariantResponseDtos.add(productVariantResponseDto);
                }
            }

            if (!productShippingDetails.isEmpty()) {
                for (Map.Entry<Long, JSONObject> productDetail : productShippingDetails.entrySet()) {
                    Long sellerId = productDetail.getKey();

                    JSONObject obj = productShippingDetails.get(sellerId);
                    Double weight = obj.getDouble("weight");
                    Integer breadth = obj.getInt("breadth");
                    Integer height = obj.getInt("height");
                    Integer quantity = obj.getInt("quantity");
                    Integer length = obj.getInt("length");
                    double deliveryBearableAmount = obj.getInt("deliveryBearableAmount");

                    Double totalProductsPrice = obj.getDouble("totalProductsPrice");

                    RDSeller seller = sellerService.findById(sellerId);

                    boolean cod = paymentType.equalsIgnoreCase("CASH");

                    Double actualDeliveryServiceValue = deliveryService.getOrderServiceLowestRate(deliveryPinCode, weight, length, breadth, height, Integer.parseInt(seller.getPostalCode()), cod);
                    if (actualDeliveryServiceValue != null && actualDeliveryServiceValue != Double.MAX_VALUE) {
                        try {
                            double shippingCost = actualDeliveryServiceValue;
                            shippingCost -= deliveryBearableAmount;
                            if (shippingCost < 0) {
                                shippingCost = 0.0;
                            }
                            overallShippingCost += shippingCost;
                        } catch (Exception e) {
                            logger.error("Error in delivery service rate ", e);
                        }
                    }else{
                        isServiceAvailable=false;
                    }
                    overallProductsAmount += totalProductsPrice;
                }
            }
            if(deliveryService != null) {
                RDDeliveryServices deliveryServiceName =  deliveryService.getDeliveryServiceType();
                if(paymentType.equalsIgnoreCase("CASH") && RDDeliveryServices.DELHIVERY.equals(deliveryServiceName) && overallProductsAmount <= 2000) {
                    overallShippingCost += RDPriceCalculator.CODE_CHARGE;
                }
            }

            overallShippingCost = CommonUtils.roundDecimals(overallShippingCost);
            overallPaidAmount = overallProductsAmount;
            if (overallShippingCost > 0) {
                overallPaidAmount = overallPaidAmount + overallShippingCost;
            }

            RDUserCartDetailResponseDto userCartDetailResponseDto = new RDUserCartDetailResponseDto();
            userCartDetailResponseDto.setProductVariants(productVariantResponseDtos);
            userCartDetailResponseDto.setServiceAvailable(isServiceAvailable);
            userCartDetailResponseDto.setShippingCost(overallShippingCost);
            userCartDetailResponseDto.setTotalProductPrice(overallProductsAmount);
            userCartDetailResponseDto.setOverallPrice(overallPaidAmount);
            return userCartDetailResponseDto;
        }
        return null;
    }

    private static void validateQuantity(boolean quantity, String message, HttpStatus httpStatus) {
        if (quantity) {
            throw new RDBaseException(message, httpStatus.value());
        }
    }
}