package dev.burgerman.bitelo.model.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Response for network fee calculation")
public record NetworkFeeResponse(
    @Schema(description = "Destination address for the withdrawal", example = "1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa")
    String destinationAddress,
    @Schema(description = "Amount to withdraw", example = "0.5")
    BigDecimal amount,
    @Schema(description = "Network fee for the withdrawal", example = "0.0001")
    BigDecimal networkFee
) {
}
