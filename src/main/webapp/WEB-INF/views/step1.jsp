<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Step 1 - PromptTemplate</title>
</head>
<body style="font-family: sans-serif; margin: 40px;">
<h2>Step 1 — PromptTemplate</h2>
<p>프롬프트를 문자열 이어붙이기 대신 <strong>{변수}</strong> 자리를 둔 템플릿으로 관리하는 세 가지 방법.</p>

<div style="border:1px solid #ccc; padding:12px; margin-bottom:16px;">
    <strong>① PromptTemplate + ChatModel</strong>
    <p style="margin:4px 0 8px 0;">템플릿에 Map으로 값을 채워 Prompt 객체를 만들고, ChatModel에 직접 넘긴다.</p>
    <form method="post" action="<c:url value='/step1'/>">
        <input type="hidden" name="mode" value="template"/>
        주제 <input type="text" name="topic" value="<c:out value='${topic}'/>" placeholder="예: 고양이"/>
        형용사 <input type="text" name="adjective" value="<c:out value='${adjective}'/>" placeholder="예: 썰렁한"/>
        <button type="submit">실행</button>
    </form>
</div>

<div style="border:1px solid #ccc; padding:12px; margin-bottom:16px;">
    <strong>② ChatClient의 user(...).param(...)</strong>
    <p style="margin:4px 0 8px 0;">ChatClient 안에서 템플릿 문자열과 파라미터를 함께 지정한다. Prompt 객체를 만들 필요가 없다.</p>
    <form method="post" action="<c:url value='/step1'/>">
        <input type="hidden" name="mode" value="client"/>
        작곡가 <input type="text" name="composer" value="<c:out value='${composer}'/>" placeholder="예: 한스 짐머"/>
        <button type="submit">실행</button>
    </form>
</div>

<div style="border:1px solid #ccc; padding:12px; margin-bottom:16px;">
    <strong>③ SystemPromptTemplate</strong>
    <p style="margin:4px 0 8px 0;">시스템 메시지도 템플릿으로 만든다. 시스템 + 사용자 메시지를 리스트로 묶어 Prompt를 구성한다.</p>
    <form method="post" action="<c:url value='/step1'/>">
        <input type="hidden" name="mode" value="system"/>
        페르소나 <input type="text" name="persona" value="<c:out value='${persona}'/>" placeholder="예: 조선시대 훈장"/><br/>
        질문 <textarea name="question" rows="3" cols="60"><c:out value='${question}'/></textarea><br/>
        <button type="submit">실행</button>
    </form>
</div>

<c:if test="${not empty answer}">
    <h3>결과 (mode: <c:out value="${mode}"/>)</h3>
    <pre style="white-space:pre-wrap; border:1px solid #999; padding:12px; background:#f7f7f7;"><c:out value="${answer}"/></pre>
</c:if>

<p><a href="<c:url value='/'/>">← 홈</a></p>
</body>
</html>
