package dev.burgerman.bitelo.model.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request to send a message in an existing AI chat session")
public record ChatMessageRequest(
        @Schema(description = "ID of the chat session", example = "123e4567-e89b-12d3-a456-426614174000") @NotNull UUID chatId,
        @Schema(description = "Message content", example = "Hello, how are you?") @NotBlank String message) {
}
