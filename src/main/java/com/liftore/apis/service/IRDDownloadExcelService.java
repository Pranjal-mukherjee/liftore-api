package com.liftore.apis.service;

import com.liftore.apis.dto.invoice.RDExcelSheetRequestDto;
import com.liftore.apis.enums.RDSellerPaymentStatus;

import java.time.Instant;
import java.util.List;

public interface IRDDownloadExcelService {
    byte[] getExcel(RDExcelSheetRequestDto excelSheetRequestDto);
}
