package com.example.springai2.service;

import com.example.springai2.dto.MessageView;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Step 5 — InMemoryChatMemoryRepository 기반. 앱을 재시작하면 대화가 사라진다.
 */
@Service
@RequiredArgsConstructor
public class MemoryChatService {

    @Qualifier("step5ChatClient")
    private final ChatClient chatClient;

    @Qualifier("inMemoryChatMemory")
    private final ChatMemory chatMemory;

    public String ask(String conversationId, String message) {
        return chatClient.prompt()
                // 어떤 대화에 속하는지는 Advisor 파라미터로 알려준다.
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .user(message)
                .call()
                .content();
    }

    public List<MessageView> history(String conversationId) {
        return MessageView.from(chatMemory.get(conversationId));
    }

}
