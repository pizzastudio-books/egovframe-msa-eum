<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="요금 조정"/>
<c:set var="menu" value="billing"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">업무 &gt; 부과 &gt; 요금 조정</p>
<h2 class="title">요금 조정</h2>

<table class="view">
  <tr>
    <th>부과연월</th><td>${bill.billYm}</td>
    <th>수용가</th><td>${bill.custNo} ${bill.custNm}</td>
  </tr>
  <tr>
    <th>사용량</th><td class="num">${bill.useTon} 톤</td>
    <th>현재 부과액</th><td class="num">${bill.totalAmt} 원</td>
  </tr>
</table>

<h3 class="sub-title">조정 등록</h3>
<form method="post" action="${ctx}/billing/adjust">
  <input type="hidden" name="billYm" value="${bill.billYm}">
  <input type="hidden" name="custNo" value="${bill.custNo}">
<table class="search">
  <tr>
    <th>구분 <span class="req">*</span></th>
    <td>
      <select name="adjustCd">
        <c:forEach var="code" items="${adjustCdList}">
          <option value="${code.cd}">${code.cdNm}</option>
        </c:forEach>
      </select>
    </td>
    <th>금액 <span class="req">*</span></th>
    <td><input type="text" name="adjustAmt" maxlength="12" size="14"> 원</td>
  </tr>
  <tr>
    <th>사유</th>
    <td colspan="3"><input type="text" name="reason" maxlength="300" size="70"></td>
  </tr>
</table>
<div class="search-btn">
  <button type="submit" class="btn btn-blue">조정 등록</button>
  <a class="btn" href="${ctx}/billing/detail?billYm=${bill.billYm}&custNo=${bill.custNo}">부과 상세</a>
</div>
</form>

<p class="guide">
  감액은 금액을 그냥 넣으면 빼 줍니다. 증액은 더합니다.
  소급은 넣은 부호를 그대로 씁니다. 지난달 요금을 덜어 낼 때는 금액 앞에 빼기 기호를 넣으십시오.
  조정을 등록하면 부과액을 다시 구합니다.
</p>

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

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
