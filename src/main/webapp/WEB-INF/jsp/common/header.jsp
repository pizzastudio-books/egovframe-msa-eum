<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
  공통 머리 화면.

  업무 화면은 이렇게 3개를 순서대로 가져다 쓴다.

      <%@ include file="/WEB-INF/jsp/common/header.jsp" %>
      <%@ include file="/WEB-INF/jsp/common/nav.jsp" %>
      ... 본문 ...
      <%@ include file="/WEB-INF/jsp/common/footer.jsp" %>

  가져다 쓰는 화면에서 include 앞에 값 2개를 정해 둔다.

      <c:set var="pageTitle" value="수용가 관리"/>   화면 이름
      <c:set var="menu"      value="cust"/>          왼쪽 메뉴에서 켤 항목

  여기에는 page 지시자를 쓰지 않는다. <%@ include %> 는 부르는 화면과 같은 파일로
  합쳐져서, contentType 이나 pageEncoding 을 여기에 또 적으면 톰캣이 화면을
  못 만든다. 한글이 깨지지 않게 하는 설정은 web.xml 의 jsp-config 에 있다.
--%>
<%
    // 오른쪽 위 오늘 날짜. fmt 태그를 안 쓰기로 해서 여기서 만든다.
    String todayText = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<title><c:out value="${pageTitle}" default="업무"/> - 상수도 요금관리 시스템</title>
<link rel="stylesheet" href="${ctx}/static/css/style.css">
<%--
  jQuery 는 서버 안에 있는 파일을 부른다. 업무망이라 인터넷 주소를 부를 수 없다.
  2015년에 1.11.3 으로 올린 뒤 그대로다.
--%>
<script src="${ctx}/static/js/jquery-1.11.3.min.js"></script>
<script src="${ctx}/static/js/common.js"></script>
</head>
<body>
<div id="wrap">

  <div id="header" class="clear">
    <h1 class="logo"><a href="${ctx}/main">○○시 상수도 요금관리 시스템</a></h1>
    <div class="user">
      <c:choose>
        <c:when test="${empty loginUser}">
          <span class="anon-mark">로그인하지 않은 상태입니다</span>
          <a class="btn-top" href="${ctx}/login">로그인</a>
        </c:when>
        <c:otherwise>
          <span class="today"><%= todayText %></span>
          <span class="name">${loginUser.userNm}</span>
          <span class="role">
            <c:choose>
              <c:when test="${loginUser.roleCd eq '10'}">(관리자)</c:when>
              <c:when test="${loginUser.roleCd eq '20'}">(부과담당)</c:when>
              <c:when test="${loginUser.roleCd eq '30'}">(수납담당)</c:when>
              <c:when test="${loginUser.roleCd eq '40'}">(검침원)</c:when>
              <c:otherwise>(${loginUser.roleCd})</c:otherwise>
            </c:choose>
          </span>
          <a class="btn-top" href="${ctx}/main">업무 메뉴</a>
          <a class="btn-top" href="${ctx}/logout">로그아웃</a>
        </c:otherwise>
      </c:choose>
    </div>
  </div>

  <div id="container" class="clear">
