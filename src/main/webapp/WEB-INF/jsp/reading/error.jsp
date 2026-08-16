<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="이상 검침"/>
<c:set var="menu" value="reading"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 검침 &gt; 이상 검침</p>
<h2 class="page-title">이상 검침</h2>

<p>
  ${loginUser.userNm} 님 |
  <a href="${pageContext.request.contextPath}/reading/plan">검침 계획</a> |
  <a href="${pageContext.request.contextPath}/reading/list?readYm=${search.readYm}">검침 입력</a>
</p>

<c:if test="${not empty message}">
  <p class="message">${message}</p>
</c:if>

<form method="get" action="${pageContext.request.contextPath}/reading/error">
  <label>검침 연월 <input type="text" name="readYm" value="${search.readYm}" maxlength="6"></label>
  <label>구역 <input type="text" name="areaCd" value="${search.areaCd}" maxlength="6"></label>
  <button type="submit">조회</button>
</form>

<p class="count">모두 ${search.totalCount}건</p>

<table class="list">
  <tr>
    <th>구역</th>
    <th>수용가번호</th>
    <th>성명</th>
    <th>연락처</th>
    <th>이상 구분</th>
    <th>지난 6개월 평균</th>
    <th>이번 사용량</th>
    <th>확인</th>
    <th>&nbsp;</th>
  </tr>
  <c:forEach var="error" items="${errorList}">
    <tr>
      <td>${error.areaNm}</td>
      <td>${error.custNo}</td>
      <td>${error.custNm}</td>
      <td>${error.tel}</td>
      <td>${error.errorNm}</td>
      <td>${error.prevAvg}</td>
      <td>${error.currTon}</td>
      <td>
        <c:choose>
          <c:when test="${error.confirmYn eq 'Y'}">확인 (${error.confirmId})</c:when>
          <c:otherwise>미확인</c:otherwise>
        </c:choose>
      </td>
      <td>
        <a href="${pageContext.request.contextPath}/reading/form?readYm=${error.readYm}&amp;custNo=${error.custNo}">검침</a>
        <c:if test="${error.confirmYn ne 'Y'}">
          <form method="post" action="${pageContext.request.contextPath}/reading/error/confirm">
            <input type="hidden" name="readYm" value="${error.readYm}">
            <input type="hidden" name="custNo" value="${error.custNo}">
            <input type="hidden" name="errorCd" value="${error.errorCd}">
            <button type="submit">확인 처리</button>
          </form>
        </c:if>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty errorList}">
    <tr><td colspan="9">이상 검침이 없습니다.</td></tr>
  </c:if>
</table>

<div class="paging">
  <c:forEach var="no" begin="1" end="${search.totalPage}">
    <c:choose>
      <c:when test="${no eq search.page}">
        <strong>${no}</strong>
      </c:when>
      <c:otherwise>
        <a href="${pageContext.request.contextPath}/reading/error?readYm=${search.readYm}&amp;areaCd=${search.areaCd}&amp;page=${no}">${no}</a>
      </c:otherwise>
    </c:choose>
  </c:forEach>
</div>

<p class="note">
  판단 기준은 지난 6개월 평균입니다. 평균의 2배를 넘으면 급증, 5배를 넘으면 누수 의심,
  30% 아래면 급감입니다. 지침이 줄어들면 역주행, 사용량이 0이면 그대로 남깁니다.
  확인하지 않아도 요금 산정은 그대로 돕니다.
</p>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
