package dev.burgerman.bitelo.model.dto;

import java.math.BigDecimal;
import java.time.Instant;

import dev.burgerman.bitelo.model.enums.PaymentRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Payment request response DTO")
public class PaymentRequestResponse {
    @Schema(description = "Payment request ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private String id;

    @Schema(description = "Receiver profile")
    private GetProfileResponse receiver;

    @Schema(description = "Requested amount", example = "10.00")
    private BigDecimal amount;

    @Schema(description = "Status of the payment request", example = "PENDING")
    private PaymentRequestStatus status;

    @Schema(description = "Creation timestamp")
    private Instant createdAt;

    @Schema(description = "Expiry timestamp")
    private Instant expiresAt;

    @Schema(description = "Paid timestamp, if paid")
    private Instant paidAt;
}
