<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<title>로그인 - 상수도 요금관리 시스템</title>
<link rel="stylesheet" href="${ctx}/static/css/style.css">
<script src="${ctx}/static/js/jquery-1.11.3.min.js"></script>
</head>
<body class="login-body">

<div class="login-box">
  <h1>○○시 상수도 요금관리 시스템</h1>

  <c:if test="${not empty message}">
    <p class="error">${message}</p>
  </c:if>

  <form method="post" action="${ctx}/login" onsubmit="return checkLogin();">
    <label>아이디 <input type="text" id="userId" name="userId" maxlength="20" autofocus></label>
    <label>비밀번호 <input type="password" id="passwd" name="passwd" maxlength="30"></label>
    <div class="clear"></div>
    <button type="submit" class="btn btn-blue login-btn">로그인</button>
  </form>

  <p class="anon">
    고지서에 적힌 번호로 요금을 조회하시려면
    <a href="${ctx}/bill/inquiry">여기</a>를 누르십시오.
  </p>
  <p class="guide">
    비밀번호를 잊으셨으면 요금관리팀(000-000-2314)으로 연락해 주십시오.
  </p>
</div>

<p class="login-foot">○○시 상수도사업소 · waterbill 1.0.0</p>

<script>
function checkLogin() {
    if (document.getElementById("userId").value === "") {
        alert("아이디를 넣어 주십시오.");
        return false;
    }
    if (document.getElementById("passwd").value === "") {
        alert("비밀번호를 넣어 주십시오.");
        return false;
    }
    return true;
}
</script>
</body>
</html>
