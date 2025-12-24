package dev.burgerman.bitelo.model.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request to calculate network fee")
public record NetworkFeeRequest(
        @Schema(description = "Destination address for the withdrawal", example = "1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa")
        String destinationAddress,
        @Schema(description = "Amount to withdraw", example = "0.5")
        BigDecimal amount) {
}
