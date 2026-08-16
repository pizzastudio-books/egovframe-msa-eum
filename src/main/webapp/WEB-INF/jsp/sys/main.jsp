<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head><title>업무 메뉴</title><meta charset="UTF-8"></head>
<body>
<h1>업무 메뉴</h1>
<p>${loginUser.userNm} 님</p>
<ul>
  <li><a href="${pageContext.request.contextPath}/cust/list">수용가 관리</a></li>
  <li><a href="${pageContext.request.contextPath}/reading/list">검침 입력</a></li>
  <li><a href="${pageContext.request.contextPath}/billing/list">요금 부과</a></li>
  <li><a href="${pageContext.request.contextPath}/payment/list">수납 처리</a></li>
  <li><a href="${pageContext.request.contextPath}/arrear/list">미납 관리</a></li>
</ul>
<a href="${pageContext.request.contextPath}/logout">로그아웃</a>
</body>
</html>
