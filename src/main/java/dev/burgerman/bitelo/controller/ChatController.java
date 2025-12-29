package dev.burgerman.bitelo.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import dev.burgerman.bitelo.mapper.ChatMapper;
import dev.burgerman.bitelo.model.Chat;
import dev.burgerman.bitelo.model.Message;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.annotation.RateLimit;
import dev.burgerman.bitelo.model.annotation.swagger.ApiBearerAuth;
import dev.burgerman.bitelo.model.annotation.swagger.ApiInternalServerErrorResponse;
import dev.burgerman.bitelo.model.dto.ChatMessageRequest;
import dev.burgerman.bitelo.model.dto.ChatResponse;
import dev.burgerman.bitelo.model.dto.MessageResponse;
import dev.burgerman.bitelo.model.dto.StartChatRequest;
import dev.burgerman.bitelo.services.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/chat")
@ApiInternalServerErrorResponse
@ApiBearerAuth
@Tag(name = "Chat Management", description = "Endpoints for managing AI chat interactions")
public class ChatController {
    private final ChatService chatService;

    @PostMapping("/start")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Start a new chat session", description = "Initializes a new AI chat session with optional context (news, market, wallet).")
    @ApiResponse(responseCode = "201", description = "Chat session created")
    @RateLimit(maxAttempts = 1, windowMinutes = 3)
    public ChatResponse startChat(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody StartChatRequest request) {
        Chat chat = chatService.startChat(user, request.context());
        return ChatMapper.toChatResponse(chat);
    }

    @PostMapping("/message")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Send a chat message", description = "Sends a message to an existing chat session and receives AI response.")
    @ApiResponse(responseCode = "200", description = "Message processed and response generated")
    @RateLimit(maxAttempts = 1, windowMinutes = 3)
    public MessageResponse sendMessage(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ChatMessageRequest request) {
        Message message = chatService.sendMessage(user, request.chatId(), request.message());
        return ChatMapper.toMessageResponse(message);
    }
}
