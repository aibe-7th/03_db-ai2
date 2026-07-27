package com.example.springai2.service;

import com.example.springai2.dto.MovieRecommendation;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * ChatClient 의 .entity(...) 가 응답 문자열을 자바 타입으로 바꿔주는 세 가지 형태.
 */
@Service
@RequiredArgsConstructor
public class StructuredOutputService {

    private final ChatClient chatClient;

    // 1) record 로 매핑
    public MovieRecommendation recommend(String keyword) {
        return chatClient.prompt()
                .user(u -> u.text("{keyword} 분위기의 영화를 한 편 추천해줘.")
                        .param("keyword", keyword))
                .call()
                .entity(MovieRecommendation.class);
    }

    // 2) List<String> 으로 매핑 (콤마 구분 목록을 요구하는 포맷 지침이 붙는다)
    public List<String> recommendTitles(String keyword) {
        return chatClient.prompt()
                .user(u -> u.text("{keyword} 분위기의 영화 제목 5개를 알려줘.")
                        .param("keyword", keyword))
                .call()
                .entity(new ListOutputConverter(new DefaultConversionService()));
    }

    // 3) Map<String, Object> 로 매핑 (스키마를 미리 정하지 않고 받아본다)
    public Map<String, Object> recommendAsMap(String keyword) {
        return chatClient.prompt()
                .user(u -> u.text("{keyword} 분위기의 영화를 한 편 추천하고, 제목/연도/장르/추천이유를 알려줘.")
                        .param("keyword", keyword))
                .call()
                .entity(new ParameterizedTypeReference<Map<String, Object>>() {
                });
    }

}
