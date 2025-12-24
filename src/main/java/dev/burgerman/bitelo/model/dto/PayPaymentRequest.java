package dev.burgerman.bitelo.model.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request to pay a payment request")
public record PayPaymentRequest(
    @Schema(description = "UUID of the payment request to pay", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    UUID paymentRequestId
) {
}