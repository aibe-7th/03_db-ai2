package com.example.springai2.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 같은 "템플릿에 값을 채워 프롬프트를 만든다"는 작업을 세 가지 방식으로 보여준다.
 */
@Service
@RequiredArgsConstructor
public class PromptTemplateService {

    @Qualifier("openAiChatModel")
    private final ChatModel chatModel;

    private final ChatClient chatClient;

    // 1) PromptTemplate 으로 Prompt 를 직접 만들어 ChatModel 에 넘기는 저수준 방식
    public String byPromptTemplate(String topic, String adjective) {
        PromptTemplate promptTemplate = new PromptTemplate("{topic}에 대한 {adjective} 농담을 하나 해줘.");
        Prompt prompt = promptTemplate.create(Map.of("topic", topic, "adjective", adjective));
        return chatModel.call(prompt).getResult().getOutput().getText();
    }

    // 2) ChatClient 의 user(...) 안에서 텍스트와 파라미터를 함께 지정하는 방식
    public String byChatClientParam(String composer) {
        return chatClient.prompt()
                .user(u -> u.text("{composer}의 대표 영화음악 5편을 목록으로 알려줘.")
                        .param("composer", composer))
                .call()
                .content();
    }

    // 3) SystemPromptTemplate 으로 시스템 메시지를 만들고 사용자 메시지와 묶어 보내는 방식
    public String bySystemPromptTemplate(String persona, String question) {
        SystemPromptTemplate systemPromptTemplate =
                new SystemPromptTemplate("너는 {persona}다. 그 말투와 관점을 끝까지 유지해서 답해라.");
        Message systemMessage = systemPromptTemplate.createMessage(Map.of("persona", persona));
        Message userMessage = new UserMessage(question);

        Prompt prompt = new Prompt(List.of(systemMessage, userMessage));
        return chatModel.call(prompt).getResult().getOutput().getText();
    }

}
