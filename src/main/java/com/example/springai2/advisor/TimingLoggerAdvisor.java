package com.example.springai2.advisor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;

/**
 * 요청이 체인을 통과하는 데 걸린 시간을 재서 로그로 남기는 커스텀 Advisor.
 * adviseCall 안에서 chain.nextCall(...) 앞뒤를 감싸는 것이 Advisor의 기본 형태다.
 */
public class TimingLoggerAdvisor implements CallAdvisor {

    private static final Logger log = LoggerFactory.getLogger(TimingLoggerAdvisor.class);

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        long start = System.currentTimeMillis();
        log.info("[TimingLoggerAdvisor] 호출 시작 - prompt: {}", request.prompt().getContents());

        ChatClientResponse response = chain.nextCall(request);

        long elapsed = System.currentTimeMillis() - start;
        log.info("[TimingLoggerAdvisor] 호출 종료 - 소요 시간 {} ms", elapsed);
        return response;
    }

    @Override
    public String getName() {
        return "TimingLoggerAdvisor";
    }

    @Override
    public int getOrder() {
        // 값이 작을수록 체인의 바깥쪽(먼저 실행)에 놓인다. 전체 소요 시간을 재려면 가장 바깥이 좋다.
        return 0;
    }

}
