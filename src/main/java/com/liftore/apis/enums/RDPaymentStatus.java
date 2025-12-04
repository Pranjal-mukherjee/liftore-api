package com.liftore.apis.enums;

public enum RDPaymentStatus {
    CASH_ON_DELIVERY, //
    INITIATED,     // Payment process started
    SUCCESS,       // Payment verified successfully
    FAILED,        // Payment failed
    CANCELLED,     // Payment cancelled by user
    PENDING,       // Awaiting confirmation (payment in progress)
    REFUNDED_INITIATED,
    REFUNDED       // Payment refunded successfully
}