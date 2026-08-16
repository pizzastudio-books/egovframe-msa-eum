<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
  <title>상수도 요금관리 시스템</title>
  <meta charset="UTF-8">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="login-box">
  <h1>상수도 요금관리 시스템</h1>
  <c:if test="${not empty message}">
    <p class="error">${message}</p>
  </c:if>
  <form method="post" action="${pageContext.request.contextPath}/login">
    <label>아이디 <input type="text" name="userId" autofocus></label>
    <label>비밀번호 <input type="password" name="passwd"></label>
    <button type="submit">로그인</button>
  </form>
  <p class="anon">
    고지서 번호로 요금을 조회하시려면
    <a href="${pageContext.request.contextPath}/bill/inquiry">여기</a>를 누르십시오.
  </p>
</div>
</body>
</html>
