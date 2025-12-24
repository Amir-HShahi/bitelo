package dev.burgerman.bitelo.model.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@AllArgsConstructor
@Getter
@Setter
@Schema(description = "AI Chat Response DTO")
public class AiChatResponse {
    @Schema(description = "ID of the chat session", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID chatId;
    @Schema(description = "Response from the AI chat", example = "Hello! How can I assist you today?")
    private String response;
}
