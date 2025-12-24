package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request to start a new AI chat session")
public record StartChatRequest(
        @Schema(description = "Context for the chat session", example = "news", allowableValues = {
                "news", "market", "wallet", "general" }) @NotNull String context // "news", "market", "wallet",
                                                                                 // "general"
    ){
}
