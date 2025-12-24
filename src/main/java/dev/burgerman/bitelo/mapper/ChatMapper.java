package dev.burgerman.bitelo.mapper;

import java.util.List;
import java.util.stream.Collectors;

import dev.burgerman.bitelo.model.Chat;
import dev.burgerman.bitelo.model.dto.ChatResponse;
import dev.burgerman.bitelo.model.dto.MessageResponse;

public class ChatMapper {

    public static ChatResponse toChatResponse(Chat chat) {
        return new ChatResponse(
                chat.getId(),
                chat.getContext(),
                chat.getCreatedAt(),
                chat.getUpdatedAt(),
                chat.getMessages().stream()
                        .map(ChatMapper::toMessageResponse)
                        .collect(Collectors.toList()));
    }

    public static MessageResponse toMessageResponse(dev.burgerman.bitelo.model.Message message) {
        return new MessageResponse(
                message.getId(),
                message.getRole(),
                message.getContent(),
                message.getCreatedAt());
    }

    public static List<ChatResponse> toChatResponseList(List<Chat> chats) {
        return chats.stream()
                .map(ChatMapper::toChatResponse)
                .collect(Collectors.toList());
    }
}
