package com.liftore.apis.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dao.RDProductCatalogueDao;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.dto.file.RDFileDto;
import com.liftore.apis.dto.partnerproduct.RDProductSellerRequestDto;
import com.liftore.apis.dto.seller.RDSellerDetailsResponseDto;
import com.liftore.apis.entity.RDProductSeller;
import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.payment.order.RDOrderShipmentItem;
import com.liftore.apis.repository.RDProductSellerRepository;
import com.liftore.apis.repository.RDProductVariantRepository;
import com.liftore.apis.dashboard.sellerUser.entity.RDSellerUser;
import com.liftore.apis.service.IRDProductSellerService;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class RDProductSellerServiceService implements IRDProductSellerService {
    private final RDProductSellerRepository productSellerRepository;
    private final DataConverter dataConverter;
    private final RDProductVariantRepository productVariantRepository;
    private final PasswordEncoder passwordEncoder;
    @Lazy
    private final RDProductCatalogueDao productCatalogueDao;
    public RDProductSellerServiceService(RDProductSellerRepository productSellerRepository, DataConverter dataConverter, RDProductVariantRepository productVariantRepository, PasswordEncoder passwordEncoder, @Lazy RDProductCatalogueDao productCatalogueDao) {
        this.productSellerRepository = productSellerRepository;
        this.dataConverter = dataConverter;
        this.productVariantRepository = productVariantRepository;
        this.passwordEncoder = passwordEncoder;
        this.productCatalogueDao = productCatalogueDao;
    }

    @Override
    public RDProductSeller save(RDProductSellerRequestDto productSeller) {
        return productSellerRepository.save(dataConverter.convertToEntity(productSeller, RDProductSeller.class));
    }

    @Override
    public RDProductSeller save(RDProductSeller productSeller) {
        return productSellerRepository.save(productSeller);
    }

    @Override
    public RDProductSeller findByProductAndSellerId(Long sellerID, Long productId) {
        return productSellerRepository.findByProductIdAndSellerId(productId, sellerID);
    }

    @Override
    public Page<RDSellerDetailsResponseDto> findSellerDetails(Integer pageNo, Integer size,String searchString) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size, 25, "id", "desc");
        RDSellerUser sellerUser = (RDSellerUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String search = searchString;
        if(searchString != null && !searchString.isEmpty()) {
         search = "%" + searchString + "%";
        }


        Long sellerId = sellerUser.getSeller().getId();

        Page<RDProductSeller> productSellerList = productCatalogueDao.findAllProductSellerBySearch(pageNo,size,search,sellerId);
        List<RDSellerDetailsResponseDto> sellerDetailsResponseDtoList = new ArrayList<>();
        AtomicReference<Long> c = new AtomicReference<>(0L);
        productSellerList.forEach(productSeller -> {
            Optional<RDProductVariant> productVariantEntity = productVariantRepository.findById(productSeller.getVariantId());
            if (productVariantEntity.isPresent()) {
                c.getAndSet(c.get() + 1);
                RDProductVariant productVariant = productVariantEntity.get();
                RDSellerDetailsResponseDto sellerDetailsResponseDto = new RDSellerDetailsResponseDto();
                sellerDetailsResponseDto.setId(c.get());
                sellerDetailsResponseDto.setVariantId(productVariant.getId());
                sellerDetailsResponseDto.setProductId(productVariant.getProduct().getId());
                sellerDetailsResponseDto.setSellerPrice(productSeller.getPrice());
                sellerDetailsResponseDto.setQuantity(productSeller.getQuantity());
                sellerDetailsResponseDto.setPrice(productVariant.getPrice());
                sellerDetailsResponseDto.setProductTitle(productVariant.getTitle());
                sellerDetailsResponseDto.setMrp(productVariant.getMrp());
                sellerDetailsResponseDto.setMainImage(dataConverter.convertToDtoList(productVariant.getMainImage(), RDFileDto.class));
                sellerDetailsResponseDto.setSkuCode(productSeller.getSku());
                sellerDetailsResponseDto.setSellerType(sellerUser.getSeller().getSellerType());
                sellerDetailsResponseDtoList.add(sellerDetailsResponseDto);
            } else {
                throw new RDBaseException("Product not found", HttpStatus.NOT_FOUND.value());
            }
        });
        return new PageImpl<>(sellerDetailsResponseDtoList,pageable,productSellerList.getTotalElements()) ;
    }
    @Override
    public void updateQuantityOfProduct(RDOrderShipmentItem orderShipmentItem, String operation) {
        RDProductSeller productSeller = productSellerRepository.findByProductIdAndVariantId(orderShipmentItem.getProductId(), orderShipmentItem.getVariantId());
        long updatedQuantity;
        if("subtract".equals(operation)) {
            updatedQuantity = productSeller.getQuantity() - orderShipmentItem.getQuantity();
        }
        else{
            updatedQuantity = productSeller.getQuantity() + orderShipmentItem.getQuantity();
        }

        productSeller.setQuantity(updatedQuantity);
        productSellerRepository.save(productSeller);
    }

}