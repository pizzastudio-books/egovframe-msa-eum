<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="검침 입력"/>
<c:set var="menu" value="reading"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 검침 &gt; 검침 입력</p>
<h2 class="page-title">검침 입력</h2>

<p>
  ${loginUser.userNm} 님 |
  <a href="${pageContext.request.contextPath}/reading/plan">검침 계획</a> |
  <a href="${pageContext.request.contextPath}/reading/error?readYm=${search.readYm}">이상 검침</a>
</p>

<c:if test="${not empty message}">
  <p class="message">${message}</p>
</c:if>

<form method="get" action="${pageContext.request.contextPath}/reading/list">
  <label>검침 연월 <input type="text" name="readYm" value="${search.readYm}" maxlength="6"></label>
  <label>구역 <input type="text" name="areaCd" value="${search.areaCd}" maxlength="6"></label>
  <label>수용가명 <input type="text" name="custNm" value="${search.custNm}"></label>
  <label>검침 구분
    <select name="readTypeCd">
      <option value="">전체</option>
      <c:forEach var="code" items="${readTypeList}">
        <option value="${code.cd}"
          <c:if test="${search.readTypeCd eq code.cd}">selected</c:if>>${code.cdNm}</option>
      </c:forEach>
    </select>
  </label>
  <label>미입력만 <input type="checkbox" name="doneYn" value="N"
    <c:if test="${search.doneYn eq 'N'}">checked</c:if>></label>
  <label>이상만 <input type="checkbox" name="errorYn" value="Y"
    <c:if test="${search.errorYn eq 'Y'}">checked</c:if>></label>
  <input type="hidden" name="sortColumn" value="${search.sortColumn}">
  <button type="submit">조회</button>
</form>

<p class="count">
  모두 ${search.totalCount}건
  <c:if test="${not empty progress}">| 이 구역 진행 ${progress}</c:if>
</p>

<table class="list">
  <tr>
    <th><a href="${pageContext.request.contextPath}/reading/list?readYm=${search.readYm}&amp;areaCd=${search.areaCd}&amp;sortColumn=c.cust_no">수용가번호</a></th>
    <th><a href="${pageContext.request.contextPath}/reading/list?readYm=${search.readYm}&amp;areaCd=${search.areaCd}&amp;sortColumn=c.cust_nm">성명</a></th>
    <th>주소</th>
    <th>계량기</th>
    <th>지난 지침</th>
    <th>이번 지침</th>
    <th><a href="${pageContext.request.contextPath}/reading/list?readYm=${search.readYm}&amp;areaCd=${search.areaCd}&amp;sortColumn=r.use_ton desc">사용량</a></th>
    <th>구분</th>
    <th>사진</th>
    <th>이상</th>
    <th>&nbsp;</th>
  </tr>
  <c:forEach var="reading" items="${readingList}">
    <tr>
      <td>${reading.custNo}</td>
      <td>${reading.custNm}</td>
      <td>${reading.addr}</td>
      <td>${reading.meterNo}</td>
      <td>${reading.prevIdx}</td>
      <td>${reading.currIdx}</td>
      <td>${reading.useTon}</td>
      <td>${reading.readTypeNm}</td>
      <td>${reading.photoCnt}</td>
      <td>
        <c:if test="${not empty reading.errorCd}">
          <span class="error">이상</span>
        </c:if>
      </td>
      <td>
        <a href="${pageContext.request.contextPath}/reading/form?readYm=${search.readYm}&amp;custNo=${reading.custNo}">
          <c:choose>
            <c:when test="${empty reading.readDt}">입력</c:when>
            <c:otherwise>수정</c:otherwise>
          </c:choose>
        </a>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty readingList}">
    <tr><td colspan="11">조회된 수용가가 없습니다.</td></tr>
  </c:if>
</table>

<div class="paging">
  <c:forEach var="no" begin="1" end="${search.totalPage}">
    <c:choose>
      <c:when test="${no eq search.page}">
        <strong>${no}</strong>
      </c:when>
      <c:otherwise>
        <a href="${pageContext.request.contextPath}/reading/list?readYm=${search.readYm}&amp;areaCd=${search.areaCd}&amp;custNm=${search.custNm}&amp;doneYn=${search.doneYn}&amp;errorYn=${search.errorYn}&amp;sortColumn=${search.sortColumn}&amp;page=${no}">${no}</a>
      </c:otherwise>
    </c:choose>
  </c:forEach>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
