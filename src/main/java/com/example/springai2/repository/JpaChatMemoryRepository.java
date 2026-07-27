package com.example.springai2.repository;

import com.example.springai2.entity.ChatMessageEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Step 7과 완전히 같은 계약(ChatMemoryRepository)을 JPA로 구현한 것. 테이블은 chat_message_jpa.
 * SQL은 사라졌지만 Message ↔ 엔티티 변환은 그대로 필요하다 (ChatMessageEntity 가 담당).
 */
@Repository
@RequiredArgsConstructor
public class JpaChatMemoryRepository implements ChatMemoryRepository {

    private final ChatMessageJpaRepository chatMessageJpaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<String> findConversationIds() {
        return chatMessageJpaRepository.findDistinctConversationIds();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Message> findByConversationId(String conversationId) {
        return chatMessageJpaRepository.findByConversationIdOrderBySeqAsc(conversationId).stream()
                .map(ChatMessageEntity::toMessage)
                .toList();
    }

    /** 계약은 전체 교체다. Step 7과 마찬가지로 지우고 다시 넣는다. */
    @Override
    @Transactional
    public void saveAll(String conversationId, List<Message> messages) {
        chatMessageJpaRepository.deleteByConversationId(conversationId);
        chatMessageJpaRepository.flush();
        chatMessageJpaRepository.saveAll(ChatMessageEntity.from(conversationId, messages));
    }

    @Override
    @Transactional
    public void deleteByConversationId(String conversationId) {
        chatMessageJpaRepository.deleteByConversationId(conversationId);
    }

}
