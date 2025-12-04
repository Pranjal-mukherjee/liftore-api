package com.liftore.apis.dashboard.dashboarddata.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dao.RDSellerDao;
import com.liftore.apis.dashboard.dashboarddata.dto.RDAdminUploadResponseDto;
import com.liftore.apis.dashboard.dashboarddata.dto.RDSellerUploadRequestDto;
import com.liftore.apis.dashboard.dashboarddata.dto.RDSellerUploadResponseDto;
import com.liftore.apis.dashboard.dashboarddata.entity.RDSellerUpload;
import com.liftore.apis.dashboard.dashboarddata.enums.RDSellerUploadStatus;
import com.liftore.apis.dashboard.dashboarddata.repository.RDSellerUploadRepository;
import com.liftore.apis.dashboard.dashboarddata.service.IRDSellerDashboardService;
import com.liftore.apis.dataconverter.DataConverter;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.entity.RDSeller;
import com.liftore.apis.dashboard.dashboarddata.dto.RDSellerDataListDto;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.payment.order.RDOrderShipmentItemRepository;
import com.liftore.apis.dashboard.sellerUser.entity.RDSellerUser;
import com.liftore.apis.service.IRDFileService;
import com.liftore.apis.service.IRDSellerService;
import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import static com.liftore.apis.common.CommonUtils.*;
import static com.liftore.apis.common.CommonUtils.cancelledOrders;

@Service
public class RDSellerDashboardService implements IRDSellerDashboardService {
    private final RDOrderShipmentItemRepository orderShipmentItemRepository;
    private final RDSellerDao sellerDao;
    private final IRDFileService fileService;
    private final RDSellerUploadRepository sellerUploadRepository;
    private final DataConverter dataConverter;

    public RDSellerDashboardService(RDOrderShipmentItemRepository orderShipmentItemRepository, RDSellerDao sellerDao, IRDFileService fileService, RDSellerUploadRepository sellerUploadRepository, DataConverter dataConverter) {
        this.orderShipmentItemRepository = orderShipmentItemRepository;
        this.sellerDao = sellerDao;
        this.fileService = fileService;
        this.sellerUploadRepository = sellerUploadRepository;
        this.dataConverter = dataConverter;
    }

    @Override
    public JSONObject countOrders() {
        RDSellerUser sellerUser = (RDSellerUser) CommonUtils.getUserPrincipal();
        Long sellerId = sellerUser.getSeller().getId();
        Long totalProcessOrders = orderShipmentItemRepository.countTotalOrdersBySellerAndStatus(sellerId, processOrders);
        Long totalCancelledOrders = orderShipmentItemRepository.countTotalOrdersBySellerAndStatus(sellerId, cancelledOrders);
        Object[] totalDeliveredOrders = orderShipmentItemRepository.countTotalOrdersAndRevenueBySellerAndStatus(sellerId, deliveredOrders);
        return RDPartnerDashboardService.generateDashboardData(totalDeliveredOrders, totalProcessOrders, totalCancelledOrders);
    }

    @Override
    public Page<RDSellerDataListDto> getOrders(HttpServletRequest request) {

        RDSellerUser sellerUser = (RDSellerUser) CommonUtils.getUserPrincipal();
        RDSeller seller = sellerUser.getSeller();

        return sellerDao.findSellerOrdersByFilter(request, seller, allOrdersStatus);
    }

    @Override
    public RDSellerUpload uploadFile(MultipartFile multipartFile) {
        RDSellerUser sellerUser = (RDSellerUser) CommonUtils.getUserPrincipal();
        RDSeller seller = sellerUser.getSeller();
        RDFile file = fileService.save(multipartFile);
        RDSellerUpload upload = new RDSellerUpload();
        upload.setSeller(seller);
        upload.setFile(file);
        upload.setStatus(RDSellerUploadStatus.PENDING);
        return sellerUploadRepository.save(upload);
    }

    @Override
    public Page<RDSellerUploadResponseDto> findAllUploads(Integer pageNo, Integer size) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size, "desc");
        Page<RDSellerUpload> uploads = sellerUploadRepository.findAll(pageable);
        return dataConverter.convertToDtoPage(uploads, RDSellerUploadResponseDto.class, pageNo, size);
    }

    @Override
    public Optional<RDSellerUpload> findById(Long id) {
        return sellerUploadRepository.findById(id);
    }

    @Override
    public RDSellerUpload updateStatus(Long id, RDSellerUploadRequestDto requestDto) {
        Optional<RDSellerUpload> upload = findById(id);
        if (upload.isPresent()) {
            RDSellerUpload uploadData = upload.get();
            if (requestDto.getStatus() != null) {
                uploadData.setStatus(requestDto.getStatus());
            }
            if (requestDto.getNotes() != null) {
                uploadData.setNotes(requestDto.getNotes());
            }
            return sellerUploadRepository.save(uploadData);
        }
        throw new RDBaseException("File Not Found", HttpStatus.NOT_FOUND.value());
    }

    @Override
    public byte[] downloadFile(RDFile file) throws IOException {
        if (file != null && file.getServerLocation() != null) {
            Path filePath = Paths.get(file.getServerLocation());
            return Files.readAllBytes(filePath);
        }
        return new byte[0];
    }

    @Override
    public Page<RDAdminUploadResponseDto> findAllUploadsForAdmin(Integer pageNo, Integer size) {
        Pageable pageable = CommonUtils.getPageable(pageNo, size, "desc");
        Page<RDSellerUpload> uploads = sellerUploadRepository.findAll(pageable);
        return dataConverter.convertToDtoPage(uploads, RDAdminUploadResponseDto.class, pageNo, size);
    }
}
