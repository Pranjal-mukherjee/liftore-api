package com.liftore.apis.enums;

public enum RDOrderReverseActionStatus {
    NONE,
    REQUESTED,               // Initial request from the user for return/exchange/cancellation
    CONFIRMED,               // Action request confirmed by the system or admin
    CANCELLED,               // Request cancelled by the user or admin

    // Stages specific to return/exchange handling
    PICKUP_SCHEDULED,        // Pickup scheduled with a courier for return/exchange
    PICKUP_IN_PROGRESS,      // Courier is on the way for pickup
    PICKUP_CONFIRMED,        // Product picked up successfully by the courier
    PICKUP_CANCELLED,        // Pickup was cancelled or failed

    // Stages for return/exchange processing
    IN_TRANSIT,              // Product is in transit back to the warehouse or seller
    RECEIVED_AT_WAREHOUSE,   // Product received at the warehouse for inspection
    INSPECTION_IN_PROGRESS,  // Inspection of the returned/exchanged product is in progress
    INSPECTION_FAILED,       // Product did not pass inspection criteria
    INSPECTION_PASSED,       // Product passed inspection and approved for further steps

    // Payment and completion stages
    REFUND_INITIATED,        // Refund process started (for returns or cancellations)
    REFUND_COMPLETED,        // Refund issued to the customer
    EXCHANGE_DISPATCHED,     // Replacement or exchange product dispatched
    EXCHANGE_DELIVERED,      // Exchange product delivered to the customer

    COMPLETED                // Final stage, process is fully completed
}
