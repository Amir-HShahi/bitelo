package dev.burgerman.bitelo.model.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(description = "Response for a withdrawal request")
@Builder
public record WithdrawResponse(
    @Schema(description = "Response message", example = "Withdrawal request accepted")
    String message,
    @Schema(description = "Withdrawal address", example = "1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa")
    String address,
    @Schema(description = "Amount to withdraw", example = "0.5")
    BigDecimal amount,
    @Schema(description = "Transaction fee", example = "0.0001")
    BigDecimal fee,
    @Schema(description = "Amount sent after deducting the fee", example = "0.4999")
    BigDecimal sentAmount
) {
}
