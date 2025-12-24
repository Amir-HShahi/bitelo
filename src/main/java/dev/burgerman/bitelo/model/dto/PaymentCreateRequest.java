package dev.burgerman.bitelo.model.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request to create a payment request")
public record PaymentCreateRequest(
    @Schema(description = "Amount to request", example = "10.00")
    BigDecimal amount
) {
}
