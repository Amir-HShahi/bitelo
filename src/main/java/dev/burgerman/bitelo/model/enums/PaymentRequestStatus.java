package dev.burgerman.bitelo.model.enums;

public enum PaymentRequestStatus {
    PENDING,   // Payment request created, waiting for payer
    PAID,      // Payment completed successfully
    EXPIRED,   // Request expired before payment
    CANCELED   // Receiver canceled the request manually
}
