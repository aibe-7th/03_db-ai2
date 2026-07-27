package com.example.springai2.dto;

import org.springframework.ai.chat.messages.Message;

import java.util.List;

/**
 * JSP에서 대화 이력을 표시하기 위한 단순 뷰 모델. Step 5~8이 공유한다.
 */
public record MessageView(String role, String text) {

    public static MessageView of(Message message) {
        return new MessageView(message.getMessageType().getValue(), message.getText());
    }

    public static List<MessageView> from(List<Message> messages) {
        return messages.stream().map(MessageView::of).toList();
    }

}
