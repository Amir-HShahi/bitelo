package dev.burgerman.bitelo.model.dto;

import java.math.BigDecimal;
import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO exposing only non-sensitive account balance information")
public record AccountBalanceResponse(
        @Schema(description = "Current account balance", example = "1234.567890123456789012")
        BigDecimal balance,
        @Schema(description = "Timestamp of the last update to the account balance", example = "2024-01-01T12:00:00Z")
        Instant lastUpdated
) {}