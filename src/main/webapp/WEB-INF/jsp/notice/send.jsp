<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="고지서 일괄 작업"/>
<c:set var="menu" value="notice"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<h2 class="page-title">고지서 일괄 작업</h2>

<form class="search" method="get" action="${ctx}/notice/send">
  <label>부과 연월 <input type="text" name="billYm" value="${billYm}" size="8"></label>
  <button type="submit">조회</button>
  <a class="btn" href="${ctx}/notice/list?billYm=${billYm}">고지서 목록</a>
</form>

<%--
  누르면 다 돌 때까지 화면이 기다린다. 몇 만 건이면 십 분이 넘게 걸리고,
  그 사이에 브라우저가 끊기면 어디까지 갔는지 화면에서 확인할 수 없다.
  진행 상황은 작업을 시작한 서버의 메모리에만 있다. 10장에서 다룬다.
--%>
<div class="batch">
  <form method="post" action="${ctx}/notice/makeAll">
    <input type="hidden" name="billYm" value="${billYm}">
    <button type="submit">고지서 일괄 생성</button>
  </form>
  <form method="post" action="${ctx}/notice/sendAll">
    <input type="hidden" name="billYm" value="${billYm}">
    <button type="submit">문자 일괄 발송</button>
  </form>
  <p>진행 상황 : <c:out value="${progress}" default="-"/>
     <a href="${ctx}/notice/send?billYm=${billYm}">새로 고침</a></p>
</div>

<h3>고지서를 만들지 않은 부과 건</h3>
<p>모두 ${targetCnt} 건</p>

<table border="1">
  <tr>
    <th>수용가번호</th>
    <th>성명</th>
    <th>휴대폰</th>
    <th>고지금액</th>
    <th>납부마감일</th>
    <th></th>
  </tr>
  <c:forEach var="target" items="${targetList}">
    <tr>
      <td>${target.custNo}</td>
      <td>${target.custNm}</td>
      <td>${target.mobileNo}</td>
      <td>${target.amtText}</td>
      <td>${target.dueDtText}</td>
      <td>
        <form method="post" action="${ctx}/notice/make">
          <input type="hidden" name="billYm" value="${billYm}">
          <input type="hidden" name="custNo" value="${target.custNo}">
          <button type="submit">만들기</button>
        </form>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty targetList}">
    <tr><td colspan="6">고지서를 만들지 않은 건이 없습니다.</td></tr>
  </c:if>
</table>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
