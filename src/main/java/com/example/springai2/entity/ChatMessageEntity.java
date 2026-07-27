package com.example.springai2.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * Step 8용 엔티티. SQL을 쓰지 않는 대신 Message ↔ 엔티티 변환 로직을 여기서 떠안는다.
 */
@Entity
@Table(name = "chat_message_jpa")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "conversation_id", nullable = false, length = 64)
    private String conversationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", nullable = false, length = 20)
    private MessageType messageType;

    @Lob
    @Column(name = "content", nullable = false)
    private String content;

    @Column(name = "seq", nullable = false)
    private int seq;

    public Message toMessage() {
        return switch (this.messageType) {
            case USER -> new UserMessage(this.content);
            case ASSISTANT -> new AssistantMessage(this.content);
            case SYSTEM -> new SystemMessage(this.content);
            default -> throw new IllegalStateException("지원하지 않는 메시지 타입: " + this.messageType);
        };
    }

    public static List<ChatMessageEntity> from(String conversationId, List<Message> messages) {
        List<ChatMessageEntity> entities = new ArrayList<>();
        for (Message message : messages) {
            // 이 예제는 TOOL 메시지를 다루지 않는다.
            if (message.getMessageType() == MessageType.TOOL) {
                continue;
            }
            if (message instanceof AssistantMessage assistantMessage && assistantMessage.hasToolCalls()) {
                continue;
            }
            entities.add(ChatMessageEntity.builder()
                    .conversationId(conversationId)
                    .messageType(message.getMessageType())
                    .content(message.getText())
                    .seq(entities.size())
                    .build());
        }
        return entities;
    }

}
