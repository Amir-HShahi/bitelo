package dev.burgerman.bitelo.model.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request to withdraw funds from the user's wallet")
public record WithdrawRequest(
                @Schema(description = "The destination address for the withdrawal", example = "1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa")
                String toAddress,
                @Schema(description = "The amount to withdraw", example = "0.01")
                BigDecimal amount) {
}
