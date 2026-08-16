<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="검침 계획"/>
<c:set var="menu" value="reading"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 검침 &gt; 검침 계획</p>
<h2 class="page-title">검침 계획</h2>

<p>${loginUser.userNm} 님 | <a href="${pageContext.request.contextPath}/main">업무 메뉴</a></p>

<c:if test="${not empty message}">
  <p class="message">${message}</p>
</c:if>

<form method="get" action="${pageContext.request.contextPath}/reading/plan">
  <label>검침 연월 <input type="text" name="planYm" value="${planYm}" maxlength="6"></label>
  <button type="submit">조회</button>
</form>

<table class="list">
  <tr>
    <th>구역</th>
    <th>구역명</th>
    <th>검침원</th>
    <th>예정일</th>
    <th>대상</th>
    <th>처리</th>
    <th>진행률</th>
    <th>마감</th>
    <th>&nbsp;</th>
  </tr>
  <c:forEach var="plan" items="${planList}">
    <tr>
      <td>${plan.areaCd}</td>
      <td>
        <a href="${pageContext.request.contextPath}/reading/list?readYm=${planYm}&amp;areaCd=${plan.areaCd}">
          ${plan.areaNm}
        </a>
      </td>
      <td>${plan.readerNm}</td>
      <td>${plan.planDtText}</td>
      <td>${plan.targetCnt}</td>
      <td>${plan.doneCnt}</td>
      <td>${plan.doneRate}%</td>
      <td>
        <c:choose>
          <c:when test="${plan.closed}">마감 (${plan.closeDtText})</c:when>
          <c:otherwise>미마감</c:otherwise>
        </c:choose>
      </td>
      <td>
        <c:if test="${not plan.closed}">
          <form method="post" action="${pageContext.request.contextPath}/reading/close">
            <input type="hidden" name="planYm" value="${planYm}">
            <input type="hidden" name="areaCd" value="${plan.areaCd}">
            <button type="submit">마감</button>
          </form>
        </c:if>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty planList}">
    <tr><td colspan="9">검침 계획이 없습니다. 매월 25일 새벽에 다음 달 계획이 만들어집니다.</td></tr>
  </c:if>
</table>

<p class="note">
  마감한 구역만 요금 산정이 돕니다. 대상 건수와 처리 건수가 같아야 마감할 수 있습니다.
</p>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
