package dev.burgerman.bitelo.model.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request to transfer funds to another user")
public record TransferRequest(
        @Schema(description = "Username of the recipient", example = "john_doe")
        String recipientUsername,
        @Schema(description = "Amount to transfer", example = "100.00")
        BigDecimal amount) {
}
