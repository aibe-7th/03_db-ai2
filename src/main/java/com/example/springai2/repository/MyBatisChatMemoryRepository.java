package com.example.springai2.repository;

import com.example.springai2.mapper.ChatMessageMapper;
import com.example.springai2.mapper.ChatMessageRow;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * ChatMemoryRepository 를 MyBatis로 직접 구현한 것. 테이블은 chat_message_mybatis.
 * 인터페이스가 요구하는 메서드는 4개뿐이다: findConversationIds / findByConversationId / saveAll / deleteByConversationId
 */
@Repository
@RequiredArgsConstructor
public class MyBatisChatMemoryRepository implements ChatMemoryRepository {

    private final ChatMessageMapper chatMessageMapper;

    @Override
    public List<String> findConversationIds() {
        return chatMessageMapper.findConversationIds();
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        return chatMessageMapper.findByConversationId(conversationId).stream()
                .map(ChatMessageRow::toMessage)
                .toList();
    }

    /**
     * saveAll 의 계약은 "해당 대화의 기존 메시지를 전부 주어진 목록으로 교체"다.
     * (ChatMemoryRepository javadoc: Replaces all the existing messages for the given conversation ID)
     * 그래서 delete 후 전체를 다시 넣는다. 내장 JdbcChatMemoryRepository 도 같은 방식이다.
     */
    @Override
    @Transactional
    public void saveAll(String conversationId, List<Message> messages) {
        chatMessageMapper.deleteByConversationId(conversationId);

        List<ChatMessageRow> rows = new ArrayList<>();
        for (Message message : messages) {
            // 이 예제는 TOOL 메시지를 다루지 않는다.
            if (message.getMessageType() == MessageType.TOOL) {
                continue;
            }
            if (message instanceof AssistantMessage assistantMessage && assistantMessage.hasToolCalls()) {
                continue;
            }
            rows.add(ChatMessageRow.builder()
                    .conversationId(conversationId)
                    .messageType(message.getMessageType().name())
                    .content(message.getText())
                    .seq(rows.size())
                    .build());
        }

        if (!rows.isEmpty()) {
            chatMessageMapper.insertAll(rows);
        }
    }

    @Override
    @Transactional
    public void deleteByConversationId(String conversationId) {
        chatMessageMapper.deleteByConversationId(conversationId);
    }

}
