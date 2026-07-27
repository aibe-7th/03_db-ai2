package com.example.springai2.dto;

/**
 * .entity() 가 내부에서 대신 처리해 주는 두 단계를 눈으로 확인하기 위한 묶음.
 * formatInstruction: 프롬프트에 덧붙는 포맷 지침 / rawText: 모델의 원본 응답 / movie: 변환된 객체
 */
public record ConversionResult(String formatInstruction, String rawText, MovieRecommendation movie) {
}
