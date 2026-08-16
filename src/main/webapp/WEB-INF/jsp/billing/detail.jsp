<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="부과 상세"/>
<c:set var="menu" value="billing"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">업무 &gt; 부과 &gt; 부과 상세</p>
<h2 class="title">부과 상세</h2>

<c:if test="${empty bill}">
  <p class="msg">부과 내역이 없습니다.</p>
</c:if>

<c:if test="${not empty bill}">
<table class="view">
  <tr>
    <th>고지서 번호</th><td>${bill.noticeNo}</td>
    <th>부과연월</th><td>${bill.billYm}</td>
  </tr>
  <tr>
    <th>수용가</th><td>${bill.custNo} ${bill.custNm}</td>
    <th>급수구역</th><td>${bill.areaNm}</td>
  </tr>
  <tr>
    <th>주소</th><td colspan="3">${bill.fullAddr}</td>
  </tr>
  <tr>
    <th>용도</th><td>${bill.useTypeNm}</td>
    <th>사용량</th><td class="num">${bill.useTon} 톤</td>
  </tr>
  <tr>
    <th>납기일</th><td>${bill.dueDt}</td>
    <th>납부상태</th><td class="stat-${bill.payStatCd}">${bill.payStatNm}</td>
  </tr>
  <tr>
    <th>산정일시</th><td colspan="3">${bill.calcDt}</td>
  </tr>
</table>

<h3 class="sub-title">누진 구간별 산정 내역</h3>
<table class="grid">
  <thead>
  <tr><th>구간</th><th>구간 사용량(톤)</th><th>단가(원)</th><th>구간 금액(원)</th></tr>
  </thead>
  <tbody>
  <c:forEach var="step" items="${stepList}" varStatus="row">
    <tr class="${row.index % 2 eq 1 ? 'odd' : ''}">
      <td>${step.stepNo}</td>
      <td class="num">${step.stepTon}</td>
      <td class="num">${step.unitPrice}</td>
      <td class="num">${step.stepAmt}</td>
    </tr>
  </c:forEach>
  <c:if test="${empty stepList}">
    <tr><td class="empty" colspan="4">구간 내역이 없습니다.</td></tr>
  </c:if>
  </tbody>
</table>

<h3 class="sub-title">항목별 내역</h3>
<table class="grid">
  <thead>
  <tr><th>항목</th><th>금액(원)</th></tr>
  </thead>
  <tbody>
  <c:forEach var="item" items="${detailList}" varStatus="row">
    <tr class="${row.index % 2 eq 1 ? 'odd' : ''}">
      <td>${item.itemNm}</td>
      <td class="num">${item.amt}</td>
    </tr>
  </c:forEach>
  <tr><th>감면액</th><td class="num">${bill.discountAmt}</td></tr>
  <tr><th>조정 합계</th><td class="num">${bill.adjustAmt}</td></tr>
  <tr><th>부과액</th><td class="num">${bill.totalAmt}</td></tr>
  </tbody>
</table>

<h3 class="sub-title">조정 이력</h3>
<table class="grid">
  <thead>
  <tr><th>구분</th><th>금액(원)</th><th>사유</th><th>담당</th><th>등록일시</th></tr>
  </thead>
  <tbody>
  <c:forEach var="adjust" items="${adjustList}" varStatus="row">
    <tr class="${row.index % 2 eq 1 ? 'odd' : ''}">
      <td>${adjust.adjustNm}</td>
      <td class="num">${adjust.adjustAmt}</td>
      <td class="left">${adjust.reason}</td>
      <td>${adjust.regId}</td>
      <td>${adjust.regDt}</td>
    </tr>
  </c:forEach>
  <c:if test="${empty adjustList}">
    <tr><td class="empty" colspan="5">조정 이력이 없습니다.</td></tr>
  </c:if>
  </tbody>
</table>

<div class="btn-area">
  <a class="btn" href="${ctx}/billing/list?billYm=${bill.billYm}">목록</a>
  <a class="btn btn-blue" href="${ctx}/billing/adjust?billYm=${bill.billYm}&custNo=${bill.custNo}">요금 조정</a>
</div>

<form method="post" action="${ctx}/billing/recalc">
  <input type="hidden" name="billYm" value="${bill.billYm}">
  <input type="hidden" name="custNo" value="${bill.custNo}">
  <div class="btn-area right">
    <button type="submit" class="btn">이 건 다시 부과</button>
  </div>
</form>
</c:if>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
