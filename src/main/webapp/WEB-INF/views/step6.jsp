<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Step 6 - JDBC ChatMemory</title>
</head>
<body style="font-family: sans-serif; margin: 40px;">
<h2>Step 6 — ChatMemory (Spring AI 내장 JDBC 저장소)</h2>
<p>
    Step 5와 화면도 서비스 코드도 사실상 같다. 바뀐 것은 <code>ChatMemory</code>에 물린 저장소뿐이다:
    <code>InMemoryChatMemoryRepository</code> → <code>JdbcChatMemoryRepository</code>.
    대화는 <code>SPRING_AI_CHAT_MEMORY</code> 테이블에 저장된다.
</p>

<form method="post" action="<c:url value='/step6'/>">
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
    <strong>앱을 재시작해도 같은 <code>conversationId</code>면 대화가 그대로 이어진다.</strong><br/>
    <a href="<c:url value='/h2-console'/>" target="_blank">/h2-console</a> 에 접속해
    JDBC URL <code>jdbc:h2:file:./data/chatdb</code>, User <code>sa</code>, 비밀번호 없음으로 로그인한 뒤
    <code>SELECT * FROM SPRING_AI_CHAT_MEMORY ORDER BY conversation_id, sequence_id</code> 를 실행해
    실제로 어떤 컬럼에 무엇이 들어갔는지 직접 확인해 보라.
</p>

<p><a href="<c:url value='/'/>">← 홈</a></p>
</body>
</html>
