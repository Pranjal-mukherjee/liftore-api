package com.liftore.apis.dashboard.dashboarddata.service;

import com.liftore.apis.dashboard.dashboarddata.dto.RDAdminUploadResponseDto;
import com.liftore.apis.dashboard.dashboarddata.dto.RDSellerDataListDto;
import com.liftore.apis.dashboard.dashboarddata.dto.RDSellerUploadRequestDto;
import com.liftore.apis.dashboard.dashboarddata.dto.RDSellerUploadResponseDto;
import com.liftore.apis.dashboard.dashboarddata.entity.RDSellerUpload;
import com.liftore.apis.entity.RDFile;
import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

public interface IRDSellerDashboardService {
    JSONObject countOrders();

    Page<RDSellerDataListDto> getOrders(HttpServletRequest request);

    RDSellerUpload uploadFile(MultipartFile file);

    Page<RDSellerUploadResponseDto> findAllUploads(Integer pageNo, Integer size);

    Optional<RDSellerUpload> findById(Long id);

    RDSellerUpload updateStatus(Long id, RDSellerUploadRequestDto requestDto);

    byte[] downloadFile(RDFile file) throws IOException;

    Page<RDAdminUploadResponseDto> findAllUploadsForAdmin(Integer pageNo, Integer size);
}
