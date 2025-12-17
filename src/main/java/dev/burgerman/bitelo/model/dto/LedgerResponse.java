package dev.burgerman.bitelo.model.dto;

import java.math.BigDecimal;
import java.time.Instant;

import dev.burgerman.bitelo.model.enums.LedgerType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Ledger entry response DTO")
public class LedgerResponse {
    @Schema(description = "Ledger entry ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private String id;
    @Schema(description = "User ID associated with the ledger entry", example = "550e8400-e29b-41d4-a716-446655440000")
    private String userId;
    @Schema(description = "Type of the ledger entry", example = "DEPOSIT")
    private LedgerType type;
    @Schema(description = "Amount involved in the ledger entry", example = "0.005")
    private BigDecimal amount;
    @Schema(description = "Balance before the ledger entry", example = "0.010")
    private BigDecimal balanceBefore;
    @Schema(description = "Balance after the ledger entry", example = "0.015")
    private BigDecimal balanceAfter;
    @Schema(description = "Timestamp when the ledger entry was created", example = "2024-01-01T12:00:00Z")
    private Instant createdAt;
}
