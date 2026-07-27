package com.example.springai2.config;

import com.example.springai2.repository.JpaChatMemoryRepository;
import com.example.springai2.repository.MyBatisChatMemoryRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepositoryDialect;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * Step 5~8은 "같은 대화 기능을 저장소만 바꿔" 네 번 구현한 것이다.
 * 저장소(ChatMemoryRepository)마다 ChatMemory 빈과 ChatClient 빈을 따로 만들고,
 * 각 서비스는 @Qualifier 로 자기 것을 주입받는다.
 * <p>
 * ChatMemoryRepository 빈이 여러 개이므로 auto-configuration 에 기대지 않고
 * JDBC 저장소도 여기서 명시적으로 만든다. (auto-config 의 jdbcChatMemoryRepository 빈은
 * @ConditionalOnMissingBean 이라 아래 빈이 있으면 물러난다. 스키마 초기화 빈은 그대로 동작한다.)
 */
@Configuration
public class ChatMemoryConfig {

    private static final int MAX_MESSAGES = 10;
    private static final String SYSTEM_PROMPT = "당신은 친절한 한국어 AI 도우미입니다. 이전 대화 내용을 기억하고 이어서 답합니다.";

    // 대화 창(window) 방식: 최근 MAX_MESSAGES 개만 남기고 나머지는 버린다.
    private ChatMemory messageWindow(ChatMemoryRepository repository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(repository)
                .maxMessages(MAX_MESSAGES)
                .build();
    }

    // 주어진 ChatMemory 를 기본 Advisor 로 얹은 ChatClient 를 만든다.
    private ChatClient chatClientWith(ChatModel chatModel, ChatMemory chatMemory) {
        return ChatClient.builder(chatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    // --- Step 5: 인메모리 ---
    @Bean
    public ChatMemory inMemoryChatMemory() {
        return messageWindow(new InMemoryChatMemoryRepository());
    }

    // --- Step 6: Spring AI 내장 JDBC 저장소 ---
    @Bean
    public JdbcChatMemoryRepository jdbcChatMemoryRepository(JdbcTemplate jdbcTemplate, DataSource dataSource) {
        return JdbcChatMemoryRepository.builder()
                .jdbcTemplate(jdbcTemplate)
                .dialect(JdbcChatMemoryRepositoryDialect.from(dataSource))
                .build();
    }

    @Bean
    public ChatMemory jdbcChatMemory(JdbcChatMemoryRepository jdbcChatMemoryRepository) {
        return messageWindow(jdbcChatMemoryRepository);
    }

    // --- Step 7: MyBatis 커스텀 저장소 ---
    @Bean
    public ChatMemory myBatisChatMemory(MyBatisChatMemoryRepository myBatisChatMemoryRepository) {
        return messageWindow(myBatisChatMemoryRepository);
    }

    // --- Step 8: JPA 커스텀 저장소 ---
    @Bean
    public ChatMemory jpaChatMemory(JpaChatMemoryRepository jpaChatMemoryRepository) {
        return messageWindow(jpaChatMemoryRepository);
    }

    // --- Step 별 ChatClient ---
    @Bean
    public ChatClient step5ChatClient(@Qualifier("openAiChatModel") ChatModel chatModel,
                                      @Qualifier("inMemoryChatMemory") ChatMemory chatMemory) {
        return chatClientWith(chatModel, chatMemory);
    }

    @Bean
    public ChatClient step6ChatClient(@Qualifier("openAiChatModel") ChatModel chatModel,
                                      @Qualifier("jdbcChatMemory") ChatMemory chatMemory) {
        return chatClientWith(chatModel, chatMemory);
    }

    @Bean
    public ChatClient step7ChatClient(@Qualifier("openAiChatModel") ChatModel chatModel,
                                      @Qualifier("myBatisChatMemory") ChatMemory chatMemory) {
        return chatClientWith(chatModel, chatMemory);
    }

    @Bean
    public ChatClient step8ChatClient(@Qualifier("openAiChatModel") ChatModel chatModel,
                                      @Qualifier("jpaChatMemory") ChatMemory chatMemory) {
        return chatClientWith(chatModel, chatMemory);
    }

}
