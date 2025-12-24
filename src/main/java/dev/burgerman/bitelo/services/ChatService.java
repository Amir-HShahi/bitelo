package dev.burgerman.bitelo.services;

import dev.burgerman.bitelo.model.Chat;
import dev.burgerman.bitelo.model.Message;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.ChatNotFoundException;
import dev.burgerman.bitelo.model.exception.DomainException;
import dev.burgerman.bitelo.news.CryptoNewsService;
import dev.burgerman.bitelo.repository.ChatRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatService {
    private final CryptoNewsService cryptoNewsService;
    private final ChatRepo chatRepo;
    private final RestTemplate restTemplate;

    @Value("${github.ai.token}")
    private String githubToken;

    @Value("${github.ai.endpoint:https://models.github.ai/inference/chat/completions}")
    private String endpoint;

    @Value("${github.ai.model:xai/grok-3}")
    private String model;

    @Transactional
    public Chat startChat(User user, String context) {
        Chat chat = new Chat();
        chat.setUser(user);
        chat.setContext(context);
        chat.setMessages(new ArrayList<>());

        // Build system message based on context
        String systemPrompt = buildSystemPrompt(context);
        chat.setSystemPrompt(systemPrompt);

        try {
            return chatRepo.save(chat);
        } catch (OptimisticLockingFailureException e) {
            log.error("Optimistic locking failure when starting chat", e);
            throw new DomainException("Chat could not be started due to a concurrent update. Please try again.",
                    DomainErrorType.OPTIMISTIC_LOCK_FAILED);
        }
    }

    @Transactional
    public Message sendMessage(User user, UUID chatId, String userMessage) {
        int maxRetries = 3;
        int attempt = 0;

        while (true) {
            attempt++;
            try {
                // Fetch chat with lock to prevent concurrent modifications
                Chat chat = chatRepo.findByIdAndUser(chatId, user)
                        .orElseThrow(() -> new ChatNotFoundException("Chat not found", DomainErrorType.CHAT_NOT_FOUND));

                // Build message history
                List<Map<String, String>> messages = new ArrayList<>();

                // Add system message
                messages.add(Map.of(
                        "role", "system",
                        "content", chat.getSystemPrompt()));

                // Add conversation history
                for (Message msg : chat.getMessages()) {
                    messages.add(Map.of(
                            "role", msg.getRole(),
                            "content", msg.getContent()));
                }

                // Add current user message
                messages.add(Map.of(
                        "role", "user",
                        "content", userMessage));

                // Build request body
                Map<String, Object> requestBody = Map.of(
                        "messages", messages,
                        "model", model,
                        "temperature", 1.0,
                        "top_p", 1.0);

                // Set up headers
                HttpHeaders headers = new HttpHeaders();
                headers.set("Content-Type", "application/json");
                headers.set("Authorization", "Bearer " + githubToken);

                HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

                // Call GitHub AI API
                @SuppressWarnings("unchecked")
                ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                        endpoint,
                        HttpMethod.POST,
                        request,
                        (Class<Map<String, Object>>) (Class<?>) Map.class);

                Map<String, Object> responseBody = response.getBody();
                if (responseBody == null) {
                    throw new DomainException("Empty response from AI service", DomainErrorType.EXTERNAL_SERVICE_ERROR);
                }

                @SuppressWarnings("unchecked")
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                if (choices == null || choices.isEmpty()) {
                    throw new DomainException("No choices in AI response", DomainErrorType.EXTERNAL_SERVICE_ERROR);
                }

                @SuppressWarnings("unchecked")
                Map<String, Object> messageObj = (Map<String, Object>) choices.get(0).get("message");
                String aiResponse = (String) messageObj.get("content");

                // Create user message - DO NOT manually set ID, let JPA generate it
                Message userMsg = new Message();
                userMsg.setChat(chat);
                userMsg.setRole("user");
                userMsg.setContent(userMessage);
                chat.getMessages().add(userMsg);

                // Create AI response - DO NOT manually set ID, let JPA generate it
                Message assistantMsg = new Message();
                assistantMsg.setChat(chat);
                assistantMsg.setRole("assistant");
                assistantMsg.setContent(aiResponse);
                chat.getMessages().add(assistantMsg);

                // Save chat with new messages
                chatRepo.save(chat);

                return assistantMsg;

            } catch (OptimisticLockingFailureException e) {
                log.error("Optimistic locking failure when sending message to chat {} (attempt {}/{}).", chatId,
                        attempt, maxRetries, e);
                if (attempt >= maxRetries) {
                    throw new DomainException("Your chat was updated by another process. Please reload and try again.",
                            DomainErrorType.OPTIMISTIC_LOCK_FAILED);
                }
                // Add exponential backoff before retrying
                try {
                    Thread.sleep(100L * attempt);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new DomainException("Message sending was interrupted", DomainErrorType.INTERNAL_SERVER_ERROR);
                }
            } catch (Exception e) {
                log.error("Error calling GitHub AI API", e);
                throw new DomainException("Failed to get AI response: " + e.getMessage(),
                        DomainErrorType.EXTERNAL_SERVICE_ERROR);
            }
        }
    }

    private String buildSystemPrompt(String context) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a helpful AI assistant for a crypto wallet application. ");

        switch (context.toLowerCase()) {
            case "news":
                List<CryptoNewsService.NewsArticle> news = cryptoNewsService.getLatestNews();
                String newsContext = cryptoNewsService.formatNewsForAI(news, 10);
                prompt.append(
                        "You specialize in providing information about cryptocurrency news and market updates.\n\n");
                prompt.append(newsContext);
                break;

            case "market":
                CryptoNewsService.TronData tronData = cryptoNewsService.getTronData();
                prompt.append("You specialize in cryptocurrency market analysis.\n\n");
                prompt.append(formatTronDataForAI(tronData));
                break;

            case "wallet":
                prompt.append(
                        "You help users manage their crypto wallet, make transfers, and understand transactions.");
                break;

            default:
                prompt.append("You can help with crypto news, market data, and wallet management.");
        }

        return prompt.toString();
    }

    private String formatTronDataForAI(CryptoNewsService.TronData tronData) {
        CryptoNewsService.MarketData market = tronData.getMarketData();
        return String.format(
                "Current Tron (TRX) Market Data:\n" +
                        "Price: $%.6f\n" +
                        "24h Change: %.2f%%\n" +
                        "7d Change: %.2f%%\n" +
                        "Market Cap: $%,d\n" +
                        "Volume 24h: $%,d\n\n" +
                        "%s",
                market.getCurrentPriceUSD(),
                market.getPriceChange24h(),
                market.getPriceChange7d(),
                market.getMarketCapUSD(),
                market.getVolume24hUSD(),
                cryptoNewsService.formatNewsForAI(tronData.getNews(), 5));
    }
}