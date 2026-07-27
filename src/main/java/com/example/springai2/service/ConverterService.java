package com.example.springai2.service;

import com.example.springai2.dto.ConversionResult;
import com.example.springai2.dto.MovieRecommendation;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * .entity() 없이 BeanOutputConverter 를 직접 써서 두 단계를 수동으로 수행한다.
 * (1) getFormat() 으로 얻은 포맷 지침을 프롬프트에 덧붙이고
 * (2) 돌아온 원본 텍스트를 convert() 로 객체화한다.
 */
@Service
@RequiredArgsConstructor
public class ConverterService {

    @Qualifier("openAiChatModel")
    private final ChatModel chatModel;

    public ConversionResult convert(String keyword) {
        BeanOutputConverter<MovieRecommendation> converter =
                new BeanOutputConverter<>(MovieRecommendation.class);

        String formatInstruction = converter.getFormat();

        Prompt prompt = PromptTemplate.builder()
                .template("{keyword} 분위기의 영화를 추천해줘.\n{format}")
                .variables(Map.of("keyword", keyword, "format", formatInstruction))
                .build()
                .create();

        String rawText = chatModel.call(prompt).getResult().getOutput().getText();
        MovieRecommendation movie = converter.convert(rawText);

        return new ConversionResult(formatInstruction, rawText, movie);
    }

}
