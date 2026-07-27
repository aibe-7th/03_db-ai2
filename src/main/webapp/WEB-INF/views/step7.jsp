<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Step 7 - MyBatis ChatMemory</title>
</head>
<body style="font-family: sans-serif; margin: 40px;">
<h2>Step 7 — ChatMemory (MyBatis 커스텀 저장소)</h2>
<p>
    이번에는 <code>ChatMemoryRepository</code> 인터페이스를 우리가 직접 구현했다.
    구현해야 할 메서드는 4개뿐이다:
    <code>findConversationIds()</code>, <code>findByConversationId()</code>,
    <code>saveAll()</code>, <code>deleteByConversationId()</code>.
    저장은 우리 스키마 <code>chat_message_mybatis</code>에 이루어진다.
</p>

<form method="post" action="<c:url value='/step7'/>">
    conversationId <input type="text" name="conversationId" value="<c:out value='${conversationId}'/>"/><br/><br/>
    <textarea name="message" rows="3" cols="60" placeholder="예: 내 이름은 홍길동이야 → 내 이름이 뭐라고 했지?"></textarea><br/>
    <button type="submit">보내기</button>
</form>

<c:if test="${not empty answer}">
    <h3>답변</h3>
    <pre style="white-space:pre-wrap; border:1px solid #999; padding:12px; background:#f7f7f7;"><c:out value="${answer}"/></pre>
</c:if>

<h3>대화 이력 (conversationId: <c:out value="${conversationId}"/>)</h3>
<c:choose>
    <c:when test="${empty history}">
        <p>아직 대화가 없다.</p>
    </c:when>
    <c:otherwise>
        <table border="1" cellpadding="6" cellspacing="0">
            <tr><th>역할</th><th>내용</th></tr>
            <c:forEach var="m" items="${history}">
                <tr>
                    <td><c:out value="${m.role}"/></td>
                    <td><c:out value="${m.text}"/></td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<p style="border-left:4px solid #5bc0de; padding-left:12px; background:#f0f8ff;">
    <code>saveAll()</code>의 계약은 "해당 대화의 메시지를 전부 교체"다. 그래서 구현도 DELETE 후 배치 INSERT다.<br/>
    <a href="<c:url value='/h2-console'/>" target="_blank">/h2-console</a> 에서
    <code>SELECT * FROM chat_message_mybatis ORDER BY conversation_id, seq</code> 로 확인해 보라.
    Step 6의 <code>SPRING_AI_CHAT_MEMORY</code>와 컬럼 구성이 어떻게 다른지 비교해 보면 좋다.
</p>

<p><a href="<c:url value='/'/>">← 홈</a></p>
</body>
</html>
