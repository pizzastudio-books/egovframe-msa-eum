<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="수용가 관리"/>
<c:set var="menu" value="cust"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 수용가 &gt; 수용가 관리</p>
<h2 class="page-title">수용가 관리</h2>


<form method="get" action="${pageContext.request.contextPath}/cust/list">
  <label>성명 <input type="text" name="custNm" value="${search.custNm}"></label>
  <label>주소 <input type="text" name="addr" value="${search.addr}"></label>
  <label>급수구역
    <select name="areaCd">
      <option value="">전체</option>
      <c:forEach var="area" items="${areaList}">
        <option value="${area.areaCd}"
          <c:if test="${search.areaCd eq area.areaCd}">selected</c:if>>${area.areaNm}</option>
      </c:forEach>
    </select>
  </label>
  <label>사용여부
    <select name="useYn">
      <option value="Y" <c:if test="${search.useYn eq 'Y'}">selected</c:if>>사용</option>
      <option value="N" <c:if test="${search.useYn eq 'N'}">selected</c:if>>폐전</option>
      <option value="" <c:if test="${empty search.useYn}">selected</c:if>>전체</option>
    </select>
  </label>
  <input type="hidden" name="sortCol" value="${search.sortCol}">
  <button type="submit">조회</button>
  <a href="${pageContext.request.contextPath}/cust/form">신규 등록</a>
</form>

<p>
  모두 ${search.totalCount} 건 (${search.page} / ${search.totalPage} 쪽)
  <%-- 목록 내려받기. 서버 로컬 디스크에 파일을 만들어 내려보낸다 --%>
  <a href="${pageContext.request.contextPath}/cust/download?custNm=${search.custNm}&addr=${search.addr}&areaCd=${search.areaCd}&useYn=${search.useYn}">목록 내려받기</a>
</p>

<table border="1">
  <tr>
    <%-- 표 머리를 누르면 정렬 컬럼 이름이 그대로 넘어간다 --%>
    <th><a href="${pageContext.request.contextPath}/cust/list?sortCol=cust_no&custNm=${search.custNm}&addr=${search.addr}&areaCd=${search.areaCd}&useYn=${search.useYn}">수용가번호</a></th>
    <th><a href="${pageContext.request.contextPath}/cust/list?sortCol=cust_nm&custNm=${search.custNm}&addr=${search.addr}&areaCd=${search.areaCd}&useYn=${search.useYn}">성명</a></th>
    <th>급수구역</th>
    <th>주소</th>
    <th>용도</th>
    <th>전화번호</th>
    <th>휴대폰</th>
    <th>은행</th>
    <th>자동이체 계좌</th>
    <th>급수개시일</th>
    <th>사용여부</th>
  </tr>
  <c:forEach var="cust" items="${list}">
    <tr>
      <td>
        <a href="${pageContext.request.contextPath}/cust/form?custNo=${cust.custNo}">${cust.custNo}</a>
      </td>
      <td>${cust.custNm}</td>
      <td>${cust.areaNm}</td>
      <td>${cust.fullAddr}</td>
      <td>${cust.useTypeNm}</td>
      <td>${cust.telNo}</td>
      <td>${cust.mobileNo}</td>
      <td>${cust.bankNm}</td>
      <td>${cust.accountNo}</td>
      <td>${cust.openDtStr}</td>
      <td><c:if test="${cust.useYn eq 'Y'}">사용</c:if><c:if test="${cust.useYn ne 'Y'}">폐전</c:if></td>
    </tr>
  </c:forEach>
  <c:if test="${empty list}">
    <tr><td colspan="11">조회된 수용가가 없습니다.</td></tr>
  </c:if>
</table>

<div class="paging">
  <c:forEach var="i" begin="1" end="${search.totalPage}">
    <c:if test="${i eq search.page}"><strong>${i}</strong></c:if>
    <c:if test="${i ne search.page}">
      <a href="${pageContext.request.contextPath}/cust/list?page=${i}&custNm=${search.custNm}&addr=${search.addr}&areaCd=${search.areaCd}&useYn=${search.useYn}&sortCol=${search.sortCol}">${i}</a>
    </c:if>
  </c:forEach>
</div>

<c:if test="${not empty sessionScope.recentCustList}">
  <h2>최근에 본 수용가</h2>
  <ul>
    <c:forEach var="recent" items="${sessionScope.recentCustList}">
      <li>
        <a href="${pageContext.request.contextPath}/cust/form?custNo=${recent.custNo}">
          ${recent.custNo} ${recent.custNm}</a>
      </li>
    </c:forEach>
  </ul>
</c:if>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
