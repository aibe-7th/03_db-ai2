<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Step 3 - BeanOutputConverter</title>
</head>
<body style="font-family: sans-serif; margin: 40px;">
<h2>Step 3 — BeanOutputConverter 수동 2단계</h2>
<p>
    Step 2의 <code>.entity()</code>가 내부에서 대신 해주던 두 단계를 직접 수행한다.<br/>
    ① <code>getFormat()</code>이 만든 포맷 지침을 프롬프트에 덧붙이고 → ② 돌아온 원본 텍스트를 <code>convert()</code>로 객체화한다.
</p>

<form method="post" action="<c:url value='/step3'/>">
    키워드 <input type="text" name="keyword" value="<c:out value='${keyword}'/>" placeholder="예: 우주, 첫사랑, 복수"/>
    <button type="submit">실행</button>
</form>

<c:if test="${not empty result}">
    <h3>① 프롬프트에 덧붙은 포맷 지침 (converter.getFormat())</h3>
    <pre style="white-space:pre-wrap; border:1px solid #999; padding:12px; background:#f7f7f7;"><c:out value="${result.formatInstruction}"/></pre>

    <h3>② 모델이 실제로 뱉은 원본 텍스트</h3>
    <pre style="white-space:pre-wrap; border:1px solid #999; padding:12px; background:#f7f7f7;"><c:out value="${result.rawText}"/></pre>

    <h3>③ converter.convert() 로 변환된 객체</h3>
    <table border="1" cellpadding="6" cellspacing="0">
        <tr><th>제목</th><td><c:out value="${result.movie.title}"/></td></tr>
        <tr><th>연도</th><td><c:out value="${result.movie.year}"/></td></tr>
        <tr><th>장르</th><td><c:out value="${result.movie.genre}"/></td></tr>
        <tr><th>추천 이유</th><td><c:out value="${result.movie.reason}"/></td></tr>
    </table>
</c:if>

<p><a href="<c:url value='/'/>">← 홈</a></p>
</body>
</html>
