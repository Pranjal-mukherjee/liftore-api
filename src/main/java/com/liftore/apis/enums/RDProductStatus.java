package com.liftore.apis.enums;

public enum RDProductStatus {

    IN_CART,            // Product added to the cart but not ordered
    PAYMENT_PENDING,   // Order created, waiting for payment
    PAYMENT_CONFIRMED, // Payment successful, waiting for product availability confirmation
    PAYMENT_FAILED,    // Payment failed
    PRODUCT_CONFIRMED, // Seller confirmed product availability
    PRODUCT_REJECTED,  // Seller rejected product availability
    CANCELLED,         // Order cancelled (due to payment failure or unavailability)
    DISPATCHED,        // Order dispatched to the customer
    DELIVERED,         // Order successfully delivered
    RETURNED,          // Order returned
    REFUNDED,           // Refund processed successfully
    OUT_FOR_PICKUP,      // Out For Pickup
    PICKED_UP,
    OUT_FOR_DELIVERY,
    PICKUP_SCHEDULED,
    RTO

}
