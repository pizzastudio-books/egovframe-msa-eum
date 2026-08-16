<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="계량기 관리"/>
<c:set var="menu" value="cust"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 수용가 &gt; 계량기 관리</p>
<h2 class="page-title">계량기 관리</h2>


<form method="get" action="${pageContext.request.contextPath}/meter/list">
  <label>계량기번호 <input type="text" name="meterNo" value="${search.meterNo}"></label>
  <label>수용가번호 <input type="text" name="custNo" value="${search.custNo}"></label>
  <label>수용가명 <input type="text" name="custNm" value="${search.custNm}"></label>
  <label>급수구역
    <select name="areaCd">
      <option value="">전체</option>
      <c:forEach var="area" items="${areaList}">
        <option value="${area.areaCd}"
          <c:if test="${search.areaCd eq area.areaCd}">selected</c:if>>${area.areaNm}</option>
      </c:forEach>
    </select>
  </label>
  <label>
    <input type="checkbox" name="oldOnly" value="Y"
      <c:if test="${search.oldOnly eq 'Y'}">checked</c:if>> 8년 넘은 것만
  </label>
  <button type="submit">조회</button>
</form>

<p>
  모두 ${search.totalCount} 건 (${search.page} / ${search.totalPage} 쪽)
  <%-- 프로세스 안에서 센 숫자다. 파드가 둘이면 두 파드의 숫자가 갈린다 --%>
  · 오늘 교체 ${todayChangeCount} 건
</p>

<table border="1">
  <tr>
    <th>계량기번호</th>
    <th>수용가번호</th>
    <th>수용가명</th>
    <th>급수구역</th>
    <th>주소</th>
    <th>구경(mm)</th>
    <th>설치일</th>
    <th>경과연수</th>
    <th>마지막 지침</th>
    <th>사용여부</th>
    <th>교체</th>
  </tr>
  <c:forEach var="meter" items="${list}">
    <tr>
      <td>${meter.meterNo}</td>
      <td>
        <a href="${pageContext.request.contextPath}/cust/form?custNo=${meter.custNo}">${meter.custNo}</a>
      </td>
      <td>${meter.custNm}</td>
      <td>${meter.areaNm}</td>
      <td>${meter.addr}</td>
      <td>${meter.caliber}</td>
      <td>${meter.installDtStr}</td>
      <td>${meter.usedYear}</td>
      <td>${meter.lastIdx}</td>
      <td><c:if test="${meter.useYn eq 'Y'}">사용</c:if><c:if test="${meter.useYn ne 'Y'}">철거</c:if></td>
      <td>
        <c:if test="${meter.useYn eq 'Y'}">
          <a href="${pageContext.request.contextPath}/meter/change?meterNo=${meter.meterNo}">교체</a>
        </c:if>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty list}">
    <tr><td colspan="11">조회된 계량기가 없습니다.</td></tr>
  </c:if>
</table>

<div class="paging">
  <c:forEach var="i" begin="1" end="${search.totalPage}">
    <c:if test="${i eq search.page}"><strong>${i}</strong></c:if>
    <c:if test="${i ne search.page}">
      <a href="${pageContext.request.contextPath}/meter/list?page=${i}&meterNo=${search.meterNo}&custNo=${search.custNo}&custNm=${search.custNm}&areaCd=${search.areaCd}&oldOnly=${search.oldOnly}">${i}</a>
    </c:if>
  </c:forEach>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
