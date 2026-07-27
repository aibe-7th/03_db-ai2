<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Spring AI 활용</title>
</head>
<body style="font-family: sans-serif; margin: 40px;">
<h1>Spring AI 활용 — 단계별 예제</h1>
<div style="display:flex; flex-direction:column; gap:12px;">
    <div>
        <a href="<c:url value='/step1'/>">Step 1</a> — PromptTemplate로 프롬프트를 템플릿화하는 세 가지 방법
    </div>
    <div>
        <a href="<c:url value='/step2'/>">Step 2</a> — .entity()로 응답을 record / List / Map으로 바로 받기
    </div>
    <div>
        <a href="<c:url value='/step3'/>">Step 3</a> — BeanOutputConverter를 직접 써서 포맷 지침·원본 응답·변환 결과를 눈으로 확인
    </div>
    <div>
        <a href="<c:url value='/step4'/>">Step 4</a> — Advisor로 호출을 감싸 요청/응답 로깅과 소요 시간 측정
    </div>
</div>

<h2 style="margin-top:32px;">ChatMemory — 같은 기능, 저장소만 교체</h2>
<p style="margin-top:0; color:#555;">
    Step 5~8은 모두 같은 대화 화면이다. 바뀌는 것은 <code>ChatMemory</code>에 물린
    <code>ChatMemoryRepository</code> 구현체뿐이라는 점을 확인하며 진행한다.
</p>
<div style="display:flex; flex-direction:column; gap:12px;">
    <div>
        <a href="<c:url value='/step5'/>">Step 5</a> — InMemory 저장소. conversationId로 대화 분리, 재시작하면 소멸
    </div>
    <div>
        <a href="<c:url value='/step6'/>">Step 6</a> — Spring AI 내장 JDBC 저장소로 영속화 (SPRING_AI_CHAT_MEMORY)
    </div>
    <div>
        <a href="<c:url value='/step7'/>">Step 7</a> — ChatMemoryRepository를 MyBatis로 직접 구현 (chat_message_mybatis)
    </div>
    <div>
        <a href="<c:url value='/step8'/>">Step 8</a> — 같은 계약을 JPA로 구현 (chat_message_jpa)
    </div>
    <div>
        <a href="<c:url value='/h2-console'/>">/h2-console</a> — 저장된 테이블 직접 확인 (JDBC URL <code>jdbc:h2:file:./data/chatdb</code>, User <code>sa</code>)
    </div>
</div>
</body>
</html>
