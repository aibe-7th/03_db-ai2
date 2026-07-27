package com.example.springai2.mapper;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

/**
 * chat_message_mybatis 테이블의 한 행. MyBatis 매핑 편의를 위해 record 대신 기본 생성자를 가진 클래스로 둔다.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageRow {

    private String conversationId;
    private String messageType;
    private String content;
    private int seq;

    /** 저장된 행을 Spring AI의 Message 로 되돌린다. */
    public Message toMessage() {
        MessageType type = MessageType.valueOf(this.messageType);
        return switch (type) {
            case USER -> new UserMessage(this.content);
            case ASSISTANT -> new AssistantMessage(this.content);
            case SYSTEM -> new SystemMessage(this.content);
            // TOOL 메시지는 이 예제의 범위 밖이다. 저장 단계에서 걸러진다.
            default -> throw new IllegalStateException("지원하지 않는 메시지 타입: " + this.messageType);
        };
    }

}
