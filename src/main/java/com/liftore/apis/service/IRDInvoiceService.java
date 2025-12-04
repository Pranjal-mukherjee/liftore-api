package com.liftore.apis.service;

import org.springframework.core.io.ByteArrayResource;

import java.io.BufferedInputStream;
import java.time.Instant;

public interface IRDInvoiceService {
    BufferedInputStream getShipmentInvoice(String orderId);

    BufferedInputStream getShipLabelInvoice(String shippingId,String orderId);
    BufferedInputStream getSellerInvoice(Long sellerId, Instant fromDate, Instant toDate);
}
