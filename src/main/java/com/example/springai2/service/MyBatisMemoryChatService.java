package com.example.springai2.service;

import com.example.springai2.dto.MessageView;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Step 7 — MyBatis로 직접 구현한 ChatMemoryRepository 기반. chat_message_mybatis 테이블에 저장된다.
 */
@Service
@RequiredArgsConstructor
public class MyBatisMemoryChatService {

    @Qualifier("step7ChatClient")
    private final ChatClient chatClient;

    @Qualifier("myBatisChatMemory")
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
