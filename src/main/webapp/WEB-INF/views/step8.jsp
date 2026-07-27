<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Step 8 - JPA ChatMemory</title>
</head>
<body style="font-family: sans-serif; margin: 40px;">
<h2>Step 8 — ChatMemory (JPA 커스텀 저장소)</h2>
<p>
    Step 7과 <strong>완전히 같은 계약</strong>(<code>ChatMemoryRepository</code>의 메서드 4개)을 이번에는 JPA로 구현했다.
    저장은 <code>chat_message_jpa</code> 테이블에 이루어진다.
</p>

<form method="post" action="<c:url value='/step8'/>">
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
    SQL을 한 줄도 쓰지 않고 같은 계약을 구현했다. <strong>대신 <code>Message</code> ↔ 엔티티 변환 로직은
    <code>ChatMessageEntity</code>가 떠안는다</strong> — 어느 쪽이 사라진 게 아니라 옮겨 간 것이다.<br/>
    <a href="<c:url value='/h2-console'/>" target="_blank">/h2-console</a> 에서
    <code>SELECT * FROM chat_message_jpa ORDER BY conversation_id, seq</code> 로 확인해 보라.
</p>

<p><a href="<c:url value='/'/>">← 홈</a></p>
</body>
</html>
