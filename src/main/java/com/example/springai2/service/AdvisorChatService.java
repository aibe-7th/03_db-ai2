package com.example.springai2.service;

import com.example.springai2.advisor.TimingLoggerAdvisor;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.stereotype.Service;

/**
 * Advisor 는 ChatClient 호출을 감싸는 인터셉터다.
 * 여기서는 빌더에 고정하지 않고 호출별로 .advisors(...) 로 얹는다.
 */
@Service
@RequiredArgsConstructor
public class AdvisorChatService {

    private final ChatClient chatClient;

    public String ask(String question) {
        return chatClient.prompt()
                .advisors(new SimpleLoggerAdvisor(), new TimingLoggerAdvisor())
                .user(question)
                .call()
                .content();
    }

}
