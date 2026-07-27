<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Step 5 - InMemory ChatMemory</title>
</head>
<body style="font-family: sans-serif; margin: 40px;">
<h2>Step 5 — ChatMemory (인메모리)</h2>
<p>
    <code>MessageWindowChatMemory</code> + <code>InMemoryChatMemoryRepository</code>.
    <code>MessageChatMemoryAdvisor</code>가 매 호출마다 이전 대화를 프롬프트 앞에 끼워 넣는다.
    대화는 <code>conversationId</code>로 구분되며 최근 10개 메시지만 유지된다.
</p>

<form method="post" action="<c:url value='/step5'/>">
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

<p style="border-left:4px solid #f0ad4e; padding-left:12px; background:#fffaf0;">
    <code>conversationId</code>를 다른 값으로 바꿔 보면 맥락이 완전히 분리된다.<br/>
    다만 이 저장소는 메모리에만 있으므로 <strong>앱을 재시작하면 대화가 전부 사라진다.</strong> Step 6에서 이 문제를 해결한다.
</p>

<p><a href="<c:url value='/'/>">← 홈</a></p>
</body>
</html>
