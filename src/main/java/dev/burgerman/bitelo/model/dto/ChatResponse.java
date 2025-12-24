package dev.burgerman.bitelo.model.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ChatResponse(
        UUID id,
        String context,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<MessageResponse> messages) {
}
