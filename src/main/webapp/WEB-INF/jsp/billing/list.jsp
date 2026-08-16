<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="요금 부과"/>
<c:set var="menu" value="billing"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">업무 &gt; 부과 &gt; 요금 부과</p>
<h2 class="title">요금 부과</h2>

<c:if test="${not empty message}">
  <p class="msg">${message}</p>
</c:if>

<form method="get" action="${ctx}/billing/list">
<table class="search">
  <tr>
    <th>부과연월</th>
    <td><input type="text" name="billYm" value="${search.billYm}" maxlength="6" size="8"></td>
    <th>급수구역</th>
    <td><input type="text" name="areaCd" value="${search.areaCd}" maxlength="6" size="8"></td>
    <th>납부상태</th>
    <td>
      <select name="payStatCd">
        <option value="">전체</option>
        <c:forEach var="code" items="${payStatList}">
          <option value="${code.cd}"
            <c:if test="${search.payStatCd eq code.cd}">selected</c:if>>${code.cdNm}</option>
        </c:forEach>
      </select>
    </td>
  </tr>
  <tr>
    <th>수용가번호</th>
    <td><input type="text" name="custNo" value="${search.custNo}" maxlength="12" size="14"></td>
    <th>수용가명</th>
    <td><input type="text" name="custNm" value="${search.custNm}" maxlength="30" size="10"></td>
    <th>정렬</th>
    <td>
      <%-- 고른 값이 그대로 ORDER BY 로 넘어간다 --%>
      <select name="sortColumn">
        <option value="b.cust_no">수용가번호</option>
        <option value="b.total_amt DESC"
          <c:if test="${search.sortColumn eq 'b.total_amt DESC'}">selected</c:if>>부과액 많은 순</option>
        <option value="b.due_dt"
          <c:if test="${search.sortColumn eq 'b.due_dt'}">selected</c:if>>납기일</option>
      </select>
    </td>
  </tr>
</table>
<div class="search-btn">
  <button type="submit" class="btn btn-blue">조회</button>
</div>
</form>

<div class="list-info">
  모두 <strong>${paging.totalCount}</strong> 건 (${paging.page} / ${paging.totalPage} 쪽)
  <span class="right">
    검침이 마감된 구역만 부과됩니다.
  </span>
</div>

<table class="grid">
  <thead>
  <tr>
    <th>부과연월</th>
    <th>수용가번호</th>
    <th>수용가명</th>
    <th>급수구역</th>
    <th>용도</th>
    <th>사용량(톤)</th>
    <th>상수도료</th>
    <th>하수도료</th>
    <th>물이용부담금</th>
    <th>감면액</th>
    <th>부과액</th>
    <th>납기일</th>
    <th>납부상태</th>
  </tr>
  </thead>
  <tbody>
  <c:forEach var="bill" items="${billList}" varStatus="row">
    <tr class="${row.index % 2 eq 1 ? 'odd' : ''}">
      <td>${bill.billYm}</td>
      <td>
        <a href="${ctx}/billing/detail?billYm=${bill.billYm}&custNo=${bill.custNo}">${bill.custNo}</a>
      </td>
      <td class="left">${bill.custNm}</td>
      <td class="left">${bill.areaNm}</td>
      <td>${bill.useTypeNm}</td>
      <td class="num">${bill.useTon}</td>
      <td class="num">${bill.waterFee}</td>
      <td class="num">${bill.sewerFee}</td>
      <td class="num">${bill.fundFee}</td>
      <td class="num">${bill.discountAmt}</td>
      <td class="num">${bill.totalAmt}</td>
      <td>${bill.dueDt}</td>
      <td class="stat-${bill.payStatCd}">${bill.payStatNm}</td>
    </tr>
  </c:forEach>
  <c:if test="${empty billList}">
    <tr><td class="empty" colspan="13">조회된 부과 내역이 없습니다.</td></tr>
  </c:if>
  </tbody>
</table>

<div class="paging">
  <c:forEach var="p" begin="1" end="${paging.totalPage}">
    <c:choose>
      <c:when test="${p eq paging.page}">
        <strong>${p}</strong>
      </c:when>
      <c:otherwise>
        <a href="${ctx}/billing/list?page=${p}&billYm=${search.billYm}&areaCd=${search.areaCd}&custNo=${search.custNo}&custNm=${search.custNm}&payStatCd=${search.payStatCd}&sortColumn=${search.sortColumn}">${p}</a>
      </c:otherwise>
    </c:choose>
  </c:forEach>
</div>

<form method="post" action="${ctx}/billing/calc">
  <input type="hidden" name="billYm" value="${search.billYm}">
  <input type="hidden" name="areaCd" value="${search.areaCd}">
  <div class="btn-area right">
    <button type="submit" class="btn btn-blue">이 구역 부과하기</button>
  </div>
</form>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
