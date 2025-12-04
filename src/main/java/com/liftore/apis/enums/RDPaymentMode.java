package com.liftore.apis.enums;

public enum RDPaymentMode {

    UPI("Instant bank transfer via Google Pay, PhonePe, Paytm, etc."),
    CREDIT_CARD("Payment using Visa, Mastercard, Rupay, and Amex cards."),
    DEBIT_CARD("Payment via bank-issued debit cards."),
    NET_BANKING("Direct payment through online banking portals."),
    WALLET("Digital wallets like Paytm and Amazon Pay."),
    CASH_ON_DELIVERY("Payment made at the time of delivery."),
    EMI("Installment-based payment for high-value purchases."),
    UPI_QR_CODE("Scan merchant UPI QR codes to pay."),
    BANK_TRANSFER("Direct bank-to-bank fund transfer via NEFT/RTGS/IMPS."),
    CRYPTO("Payments via cryptocurrencies like Bitcoin."),
    COD("Payment made at the time of delivery."),
    ONLINE("Payment made online");

    private final String description;

    RDPaymentMode(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
