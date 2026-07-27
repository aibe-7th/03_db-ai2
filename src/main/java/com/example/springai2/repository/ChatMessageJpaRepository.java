package com.example.springai2.repository;

import com.example.springai2.entity.ChatMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ChatMessageJpaRepository extends JpaRepository<ChatMessageEntity, Long> {

    List<ChatMessageEntity> findByConversationIdOrderBySeqAsc(String conversationId);

    void deleteByConversationId(String conversationId);

    @Query("SELECT DISTINCT e.conversationId FROM ChatMessageEntity e")
    List<String> findDistinctConversationIds();

}
