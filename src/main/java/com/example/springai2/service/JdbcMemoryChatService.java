package com.example.springai2.service;

import com.example.springai2.dto.MessageView;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Step 6 — Spring AI 내장 JdbcChatMemoryRepository 기반. SPRING_AI_CHAT_MEMORY 테이블에 영속화된다.
 * Step 5와 코드는 사실상 같고, 주입받는 빈만 다르다.
 */
@Service
@RequiredArgsConstructor
public class JdbcMemoryChatService {

    @Qualifier("step6ChatClient")
    private final ChatClient chatClient;

    @Qualifier("jdbcChatMemory")
    private final ChatMemory chatMemory;

    public String ask(String conversationId, String message) {
        return chatClient.prompt()
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .user(message)
                .call()
                .content();
    }

    public List<MessageView> history(String conversationId) {
        return MessageView.from(chatMemory.get(conversationId));
    }

}
