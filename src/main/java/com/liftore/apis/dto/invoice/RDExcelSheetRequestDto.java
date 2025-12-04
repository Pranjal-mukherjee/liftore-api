package com.liftore.apis.dto.invoice;

import com.liftore.apis.enums.RDSellerPaymentStatus;
import java.time.Instant;
import java.util.List;

public class RDExcelSheetRequestDto {
    private Instant fromDate;
    private Instant toDate;
    private RDSellerPaymentStatus sellerPaymentStatus;
    private List<Long> sellerIds;

    public Instant getFromDate() {
        return fromDate;
    }

    public void setFromDate(Instant fromDate) {
        this.fromDate = fromDate;
    }

    public Instant getToDate() {
        return toDate;
    }

    public void setToDate(Instant toDate) {
        this.toDate = toDate;
    }

    public RDSellerPaymentStatus getSellerPaymentStatus() {
        return sellerPaymentStatus;
    }

    public void setSellerPaymentStatus(RDSellerPaymentStatus sellerPaymentStatus) {
        this.sellerPaymentStatus = sellerPaymentStatus;
    }

    public List<Long> getSellerIds() {
        return sellerIds;
    }

    public void setSellerIds(List<Long> sellerIds) {
        this.sellerIds = sellerIds;
    }
}
