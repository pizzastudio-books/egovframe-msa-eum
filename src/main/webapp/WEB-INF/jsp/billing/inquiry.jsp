<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="상수도 요금 조회"/>
<%--
  로그인 없이 들어오는 화면이라 왼쪽 메뉴를 쓰지 않는다.
  nav.jsp 대신 content 를 직접 열고 footer.jsp 에서 닫는다.
--%>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
  <div id="content">

<h2 class="title">상수도 요금 조회</h2>

<p class="guide">
  고지서 오른쪽 위에 찍힌 열여섯 자리 번호와 납부자 이름 뒤 두 글자를 넣으십시오.
  로그인하지 않아도 조회됩니다.
</p>

<c:if test="${not empty message}">
  <p class="error">${message}</p>
</c:if>

<form method="post" action="${ctx}/bill/inquiry">
<table class="search">
  <tr>
    <th>고지서 번호 <span class="req">*</span></th>
    <td><input type="text" name="noticeNo" value="${noticeNo}" maxlength="16" size="20"
               placeholder="2026060100000001"></td>
    <th>이름 뒤 두 글자 <span class="req">*</span></th>
    <td><input type="text" name="custNmTail" maxlength="10" size="8"></td>
  </tr>
</table>
<div class="search-btn">
  <button type="submit" class="btn btn-blue">조회</button>
</div>
</form>

<c:if test="${not empty bill}">
<h3 class="sub-title">부과 내역</h3>
<table class="view">
  <tr>
    <th>부과연월</th><td>${bill.billYm}</td>
    <th>납부자</th><td>${bill.custNm}</td>
  </tr>
  <tr>
    <th>주소</th><td colspan="3">${bill.fullAddr}</td>
  </tr>
  <tr>
    <th>용도</th><td>${bill.useTypeNm}</td>
    <th>사용량</th><td class="num">${bill.useTon} 톤</td>
  </tr>
  <tr>
    <th>상수도료</th><td class="num">${bill.waterFee} 원</td>
    <th>하수도료</th><td class="num">${bill.sewerFee} 원</td>
  </tr>
  <tr>
    <th>물이용부담금</th><td class="num">${bill.fundFee} 원</td>
    <th>감면액</th><td class="num">${bill.discountAmt} 원</td>
  </tr>
  <tr>
    <th>납부하실 금액</th><td class="num">${bill.totalAmt} 원</td>
    <th>납부 기한</th><td>${bill.dueDt}</td>
  </tr>
  <tr>
    <th>납부 상태</th><td colspan="3" class="stat-${bill.payStatCd}">${bill.payStatNm}</td>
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
  </tbody>
</table>

<p class="guide">
  요금이 맞지 않으면 상수도사업소 요금관리팀(000-000-2314)으로 알려 주십시오.
</p>
</c:if>

<div class="btn-area">
  <a class="btn" href="${ctx}/login">직원 로그인</a>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
