<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="미납 관리"/>
<c:set var="menu" value="arrear"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 미납 &gt; 미납 관리</p>
<h2 class="page-title">미납 관리</h2>


<c:if test="${not empty message}">
  <p class="msg">${message}</p>
</c:if>

<form method="get" action="${pageContext.request.contextPath}/arrear/list">
  <label>수용가번호 <input type="text" name="custNo" value="${search.custNo}" maxlength="12" size="14"></label>
  <label>수용가명 <input type="text" name="custNm" value="${search.custNm}" maxlength="30" size="10"></label>
  <label>급수구역 <input type="text" name="areaCd" value="${search.areaCd}" maxlength="6" size="8"></label>
  <label>고지연월
    <input type="text" name="fromYm" value="${search.fromYm}" maxlength="6" size="8">
    ~
    <input type="text" name="toYm" value="${search.toYm}" maxlength="6" size="8">
  </label>
  <label>밀린 달 <input type="text" name="overMonthFrom" value="${search.overMonthFrom}" size="4"> 개월 이상</label>
  <label>상태
    <select name="statCd">
      <option value="">전체</option>
      <c:forEach var="code" items="${statList}">
        <option value="${code.cd}" <c:if test="${search.statCd eq code.cd}">selected</c:if>>${code.cdNm}</option>
      </c:forEach>
    </select>
  </label>
  <button type="submit">조회</button>
</form>

<p>모두 ${search.totalCount}건</p>

<table class="list">
  <tr>
    <th>고지연월</th>
    <th>수용가</th>
    <th>주소</th>
    <th>납부 마감일</th>
    <th>밀린 달</th>
    <th>미납금액</th>
    <th>가산금</th>
    <th>합계</th>
    <th>상태</th>
    <th></th>
  </tr>
  <c:forEach var="row" items="${list}">
    <tr>
      <td>${row.billYm}</td>
      <td>${row.custNm} (${row.custNo})</td>
      <td>${row.addr}</td>
      <td>${row.dueDtStr}</td>
      <td>${row.overMonth}</td>
      <td class="amt">${row.arrearAmtStr}</td>
      <td class="amt">${row.interestAmtStr}</td>
      <td class="amt">${row.sumAmtStr}</td>
      <td>
        <c:choose>
          <c:when test="${row.statCd eq '20'}">분납</c:when>
          <c:when test="${row.statCd eq '30'}">결손</c:when>
          <c:when test="${row.statCd eq '40'}">완납</c:when>
          <c:otherwise>미납</c:otherwise>
        </c:choose>
      </td>
      <td>
        <a href="${pageContext.request.contextPath}/arrear/interest?billYm=${row.billYm}&custNo=${row.custNo}">가산금 내역</a>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty list}">
    <tr><td colspan="10">조회된 미납 내역이 없습니다.</td></tr>
  </c:if>
</table>

<div class="paging">
  <c:forEach var="i" begin="1" end="${search.totalPage}">
    <c:choose>
      <c:when test="${i eq search.page}"><strong>${i}</strong></c:when>
      <c:otherwise>
        <a href="${pageContext.request.contextPath}/arrear/list?page=${i}&custNo=${search.custNo}&custNm=${search.custNm}&areaCd=${search.areaCd}&fromYm=${search.fromYm}&toYm=${search.toYm}&statCd=${search.statCd}">${i}</a>
      </c:otherwise>
    </c:choose>
  </c:forEach>
</div>

<c:if test="${not empty arrear}">
  <h2>가산금 산출 내역 (${arrear.billYm} ${arrear.custNm})</h2>
  <p>납부 마감일이 지난 다음 달부터 월 1.2퍼센트를 더한다. 상한은 60개월이다.</p>
  <table class="list">
    <tr><th>계산월</th><th>기준금액</th><th>요율(%)</th><th>가산금</th></tr>
    <c:forEach var="interest" items="${interestList}">
      <tr>
        <td>${interest.calcYm}</td>
        <td class="amt">${interest.baseAmtStr}</td>
        <td>${interest.rate}</td>
        <td class="amt">${interest.interestAmtStr}</td>
      </tr>
    </c:forEach>
    <c:if test="${empty interestList}">
      <tr><td colspan="4">가산금 내역이 없습니다.</td></tr>
    </c:if>
  </table>
</c:if>

<h2>가산금 다시 계산</h2>
<p>요금 조정이 있었던 달에 수납 담당이 수동으로 실행한다.</p>
<form method="post" action="${pageContext.request.contextPath}/arrear/interest/calc">
  <label>계산월 <input type="text" name="calcYm" maxlength="6" size="8" placeholder="YYYYMM"></label>
  <button type="submit">계산</button>
</form>

<p>
  <a href="${pageContext.request.contextPath}/arrear/notice">독촉 관리</a>
  <a href="${pageContext.request.contextPath}/main">업무 메뉴</a>
</p>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
