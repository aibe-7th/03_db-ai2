<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Step 4 - Advisor</title>
</head>
<body style="font-family: sans-serif; margin: 40px;">
<h2>Step 4 — Advisor</h2>
<p>
    Advisor는 ChatClient 호출을 감싸는 인터셉터다. 이 화면은 두 개를 얹어 호출한다.<br/>
    <strong>SimpleLoggerAdvisor</strong> — 요청/응답 전문을 DEBUG로 기록 (내장)<br/>
    <strong>TimingLoggerAdvisor</strong> — 호출 전후 시간을 재서 INFO로 기록 (직접 구현)
</p>

<form method="post" action="<c:url value='/step4'/>">
    <textarea name="question" rows="4" cols="60"><c:out value='${question}'/></textarea><br/>
    <button type="submit">질문하기</button>
</form>

<c:if test="${not empty answer}">
    <h3>답변</h3>
    <pre style="white-space:pre-wrap; border:1px solid #999; padding:12px; background:#f7f7f7;"><c:out value="${answer}"/></pre>
</c:if>

<p style="border-left:4px solid #f0ad4e; padding-left:12px; background:#fffaf0;">
    답변 자체는 Advisor를 얹지 않았을 때와 같다. <strong>서버 콘솔 로그</strong>에서
    SimpleLoggerAdvisor가 남긴 요청/응답 전문과 TimingLoggerAdvisor가 찍은 소요 시간(ms)을 확인하라.<br/>
    (application.properties에 <code>logging.level.org.springframework.ai.chat.client.advisor=DEBUG</code> 설정이 필요하다.)
</p>

<p><a href="<c:url value='/'/>">← 홈</a></p>
</body>
</html>
