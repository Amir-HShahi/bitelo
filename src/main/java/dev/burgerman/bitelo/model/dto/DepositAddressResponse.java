package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response containing the deposit address for a user")
public record DepositAddressResponse(
    @Schema(description = "The deposit address", example = "1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa")
        String address) {
}
