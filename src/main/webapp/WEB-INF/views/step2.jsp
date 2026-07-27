<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Step 2 - 구조화 출력</title>
</head>
<body style="font-family: sans-serif; margin: 40px;">
<h2>Step 2 — 구조화 출력 (.entity())</h2>
<p>모델의 응답 문자열을 직접 파싱하지 않고 자바 타입으로 바로 받는다. 대상 타입에 맞는 포맷 지침이 프롬프트에 자동으로 덧붙는다.</p>

<div style="border:1px solid #ccc; padding:12px; margin-bottom:16px;">
    <strong>① record 로 받기</strong> — .entity(MovieRecommendation.class)
    <form method="post" action="<c:url value='/step2'/>">
        <input type="hidden" name="mode" value="entity"/>
        키워드 <input type="text" name="keyword" value="<c:out value='${keyword}'/>" placeholder="예: 우주, 첫사랑, 복수"/>
        <button type="submit">실행</button>
    </form>
</div>

<div style="border:1px solid #ccc; padding:12px; margin-bottom:16px;">
    <strong>② List&lt;String&gt; 으로 받기</strong> — .entity(new ListOutputConverter(...))
    <form method="post" action="<c:url value='/step2'/>">
        <input type="hidden" name="mode" value="list"/>
        키워드 <input type="text" name="keyword" value="<c:out value='${keyword}'/>" placeholder="예: 우주, 첫사랑, 복수"/>
        <button type="submit">실행</button>
    </form>
</div>

<div style="border:1px solid #ccc; padding:12px; margin-bottom:16px;">
    <strong>③ Map&lt;String, Object&gt; 로 받기</strong> — .entity(new ParameterizedTypeReference&lt;&gt;() {})
    <form method="post" action="<c:url value='/step2'/>">
        <input type="hidden" name="mode" value="map"/>
        키워드 <input type="text" name="keyword" value="<c:out value='${keyword}'/>" placeholder="예: 우주, 첫사랑, 복수"/>
        <button type="submit">실행</button>
    </form>
</div>

<c:if test="${not empty movie}">
    <h3>① record 결과</h3>
    <table border="1" cellpadding="6" cellspacing="0">
        <tr><th>제목</th><td><c:out value="${movie.title}"/></td></tr>
        <tr><th>연도</th><td><c:out value="${movie.year}"/></td></tr>
        <tr><th>장르</th><td><c:out value="${movie.genre}"/></td></tr>
        <tr><th>추천 이유</th><td><c:out value="${movie.reason}"/></td></tr>
    </table>
</c:if>

<c:if test="${not empty titles}">
    <h3>② List 결과</h3>
    <ol>
        <c:forEach var="title" items="${titles}">
            <li><c:out value="${title}"/></li>
        </c:forEach>
    </ol>
</c:if>

<c:if test="${not empty attributes}">
    <h3>③ Map 결과</h3>
    <table border="1" cellpadding="6" cellspacing="0">
        <tr><th>key</th><th>value</th></tr>
        <c:forEach var="entry" items="${attributes}">
            <tr>
                <td><c:out value="${entry.key}"/></td>
                <td><c:out value="${entry.value}"/></td>
            </tr>
        </c:forEach>
    </table>
</c:if>

<p><a href="<c:url value='/'/>">← 홈</a></p>
</body>
</html>
