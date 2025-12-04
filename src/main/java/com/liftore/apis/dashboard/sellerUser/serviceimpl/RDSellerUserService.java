package com.liftore.apis.dashboard.sellerUser.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dashboard.sellerUser.dto.RDSellerUserChangePasswordRequestDto;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.product.RDProductUpdateDashboardDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.enums.RDSellerType;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.*;
import com.liftore.apis.dashboard.sellerUser.dto.RDSellerUserRequestDto;
import com.liftore.apis.dashboard.sellerUser.entity.RDSellerUser;
import com.liftore.apis.dashboard.sellerUser.repository.RDSellerUserRepository;
import com.liftore.apis.dashboard.sellerUser.service.IRDSellerUserService;
import com.liftore.apis.serviceimpl.RDProductVariantService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class RDSellerUserService implements IRDSellerUserService {

    private final RDSellerUserRepository sellerUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final DataConverter dataConverter;
    private final RDSellerRepository sellerRepository;
    private final RDProductSellerRepository productSellerRepository;
    private final RDProductVariantService productVariantService;
    private final RDPartnerProductRepository partnerProductRepository;
    private final RDPartnerProductVariantSellerRepository partnerProductVariantSellerRepository;
    private final RDProductVariantRepository productVariantRepository;

    public RDSellerUserService(RDSellerUserRepository sellerUserRepository, PasswordEncoder passwordEncoder, DataConverter dataConverter, RDSellerRepository sellerRepository, RDProductSellerRepository productSellerRepository, RDProductVariantService productVariantService, RDPartnerProductRepository partnerProductRepository, RDPartnerProductVariantSellerRepository partnerProductVariantSellerRepository, RDProductVariantRepository productVariantRepository) {
        this.sellerUserRepository = sellerUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.dataConverter = dataConverter;
        this.sellerRepository = sellerRepository;
        this.productSellerRepository = productSellerRepository;
        this.productVariantService = productVariantService;
        this.partnerProductRepository = partnerProductRepository;
        this.partnerProductVariantSellerRepository = partnerProductVariantSellerRepository;
        this.productVariantRepository = productVariantRepository;
    }

    @Override
    public Page<RDSellerUser> findAllBySellerId(Long sellerId, Integer pageNo, Integer size) {
        Optional<RDSeller> sellerUserEntity = sellerRepository.findById(sellerId);
        if (sellerUserEntity.isEmpty()) {
            throw new RDBaseException("Seller does not exist", HttpStatus.NOT_FOUND.value());
        }
        RDSeller seller = sellerUserEntity.get();
        Pageable pageable = CommonUtils.getPageable(pageNo, size);
        return sellerUserRepository.findAllBySeller(seller, pageable);
    }

    @Override
    public RDSellerUser update(Long id, RDSellerUserRequestDto userRequestDto) {
        Optional<RDSellerUser> existingSellerUserEntity = sellerUserRepository.findById(id);
        if (existingSellerUserEntity.isEmpty()) {
            throw new RDBaseException("User not found", HttpStatus.NOT_FOUND.value());
        }

        Optional<RDSellerUser> existingSellerUserEmailEntity = sellerUserRepository.findByEmailAndSeller(userRequestDto.getEmail(), existingSellerUserEntity.get().getSeller());
        if (existingSellerUserEmailEntity.isPresent() && !existingSellerUserEmailEntity.get().getEmail().equals(userRequestDto.getEmail())) {
            throw new RDBaseException("User with same email exist", HttpStatus.NOT_FOUND.value());
        }

        RDSellerUser sellerUser = existingSellerUserEntity.get();
        sellerUser.setFirstName(userRequestDto.getFirstName());
        sellerUser.setLastName(userRequestDto.getLastName());
        sellerUser.setEmail(userRequestDto.getEmail());

        if (CommonUtils.isValidString(userRequestDto.getPassword())) {
            sellerUser.setPassword(passwordEncoder.encode(userRequestDto.getPassword()));
        }
        return sellerUserRepository.save(sellerUser);
    }

    @Override
    public void updateProductDetails(List<RDProductUpdateDashboardDto> productUpdateDashboardDtoList) {
        if (productUpdateDashboardDtoList != null && !productUpdateDashboardDtoList.isEmpty()) {
            RDSellerUser sellerUser = (RDSellerUser) CommonUtils.getUserPrincipal();

            RDSeller seller = sellerUser.getSeller();
            Map<Long, Double> productLowestPrice = new HashMap<>();
            for (RDProductUpdateDashboardDto productUpdateDashboardDto : productUpdateDashboardDtoList) {
                Double price;
                Double sellerPrice;

                if (RDSellerType.COMMISSION_X.equals(seller.getSellerType())) {
                    sellerPrice = productUpdateDashboardDto.getSellerPrice();
                    price = getFinalPrice(sellerPrice, productUpdateDashboardDto.getVariantId());
                } else {
                    price = productUpdateDashboardDto.getPrice();
                    sellerPrice = getSellerPrice(price);
                }

                Double mrp = productUpdateDashboardDto.getMrp();
                if(mrp < price){
                    throw new RDBaseException("MRP is lower than price", HttpStatus.BAD_REQUEST.value());
                }
                Integer stockQuantity = productUpdateDashboardDto.getQuantity();
                Optional<RDProductVariant> productVariantEntity = productVariantService.findById(productUpdateDashboardDto.getVariantId());
                RDProductSeller productSeller = productSellerRepository.findByProductIdAndVariantId(productUpdateDashboardDto.getProductId(), productUpdateDashboardDto.getVariantId());
                if (!productVariantEntity.isEmpty()) {
                    RDProductVariant productVariant = productVariantEntity.get();
                    if (price > 0.0) {
                        productVariant.setPrice(price);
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
                    List<RDPartnerProductVariantSeller> partnerProductVariantSellers = partnerProductVariantSellerRepository.findAllByProductIdAndVariantIdAndSellerId(productSeller.getProductId(), productVariant.getId(), seller.getId());

                    if (partnerProductVariantSellers != null && !partnerProductVariantSellers.isEmpty()) {
                        for (RDPartnerProductVariantSeller partnerProductSeller : partnerProductVariantSellers) {

                            if (price > 0.0) {
                                partnerProductSeller.setPrice(price);
                                partnerProductSeller.setSellerPriceAmount(sellerPrice);
                            }

                            partnerProductSeller.setQuantity(stockQuantity);
                            partnerProductVariantSellerRepository.save(partnerProductSeller);

                            Long productId = partnerProductSeller.getProductId();

                            if (price > 0.0) {
                                if (productLowestPrice.containsKey(productId)) {
                                    if (productLowestPrice.get(productId) > price) {
                                        productLowestPrice.put(productId, price);
                                    }
                                } else {
                                    productLowestPrice.put(productId, price);
                                }
                            }
                        }
                    }

                    productSeller.setQuantity(stockQuantity);
                    productSellerRepository.save(productSeller);
                }

            }
            productLowestPrice.forEach((key, value) -> {
                List<RDPartnerProduct> partnerProducts = partnerProductRepository.findAllByProductId(key);
                if (partnerProducts != null && !partnerProducts.isEmpty()) {
                    for (RDPartnerProduct partnerProduct : partnerProducts) {
                        partnerProduct.setLowestPrice(value);
                        partnerProductRepository.save(partnerProduct);
                    }
                }
            });
        }
    }

    @Override
    public Double getSellerPrice(Double price) {
        RDSellerUser sellerUser = (RDSellerUser) CommonUtils.getUserPrincipal();
        RDSeller seller = sellerUser.getSeller();
        if (seller != null) {
            return CommonUtils.roundDecimals(price * (100 - seller.getShopperceCommissionPercentage()) / 100);
        }
        return null;
    }

    @Override
    public Double getFinalPrice(Double sellerPrice, Long variantId) {
        RDSellerUser sellerUser = (RDSellerUser) CommonUtils.getUserPrincipal();

        RDSeller seller = sellerUser.getSeller();
        if (seller != null && sellerPrice != null) {
            Double originalSellerPrice = productSellerRepository.findBySellerIdAndVariantId(seller.getId(), variantId);
            Optional<RDProductVariant> productVariantEntity = productVariantRepository.findById(variantId);
            if (productVariantEntity.isPresent()) {
                Double productPrice = productVariantEntity.get().getPrice();
                Double sellerPercentage = CommonUtils.roundDecimalsToTwoPlaces(originalSellerPrice / productPrice);
                return CommonUtils.roundDecimals(sellerPrice / sellerPercentage);
            } else {
                throw new RDBaseException("Variant not found", HttpStatus.NOT_FOUND.value());
            }

        }
        return 0.0;
    }

    @Override
    public RDSellerUser findById(Long id) {
        return sellerUserRepository.findById(id)
                .orElseThrow(() -> new RDBaseException("User not found with ID: " + id, HttpStatus.NOT_FOUND.value()));
    }

    @Override
    public RDSellerUser save(RDSellerUser sellerUser) {
        return sellerUserRepository.save(sellerUser);
    }

    @Override
    public RDSellerUser save(RDSellerUserRequestDto sellerUserRequestDto) {
        Optional<RDSeller> sellerEntity = sellerRepository.findById(sellerUserRequestDto.getSellerId());
        if (sellerEntity.isEmpty()) {
            throw new RDBaseException("Seller not found", HttpStatus.NOT_FOUND.value());
        }

        Optional<RDSellerUser> sellerUserEntity = sellerUserRepository.findByEmailAndSeller(sellerUserRequestDto.getEmail(), sellerEntity.get());
        if (sellerUserEntity.isPresent()) {
            throw new RDBaseException("User with same email exist", HttpStatus.NOT_FOUND.value());
        }
        RDSellerUser sellerUser = dataConverter.convertToEntity(sellerUserRequestDto, RDSellerUser.class);
        sellerUser.setPassword(passwordEncoder.encode(sellerUser.getPassword()));
        sellerUser.setSeller(sellerEntity.get());
        return sellerUserRepository.save(sellerUser);
    }

    @Override
    public void delete(Long id) {
        Optional<RDSellerUser> existingSellerUser = sellerUserRepository.findById(id);
        if (existingSellerUser.isEmpty()) {
            throw new RDBaseException("User not found", HttpStatus.NOT_FOUND.value());
        }
        sellerUserRepository.delete(existingSellerUser.get());
    }
    @Override
    public String changePassword(RDSellerUserChangePasswordRequestDto changePasswordRequestDto) {
        String oldPassword = changePasswordRequestDto.getOldPassword();
        String newPassword = changePasswordRequestDto.getNewPassword();
        RDSellerUser sellerUser = (RDSellerUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(!passwordEncoder.matches(oldPassword,sellerUser.getPassword())){
            throw new RDBaseException("Password does not match", HttpStatus.BAD_REQUEST.value());
        }
        if(passwordEncoder.matches(newPassword, sellerUser.getPassword())) {
            throw new RDBaseException("Password Already In Use", HttpStatus.CONFLICT.value());
        }
        else{
            sellerUser.setPassword(passwordEncoder.encode(newPassword));
            sellerUserRepository.save(sellerUser);
            return "Password Changed Successfully";
        }
    }
}