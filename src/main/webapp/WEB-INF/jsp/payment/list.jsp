<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="수납 처리"/>
<c:set var="menu" value="payment"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 수납 &gt; 수납 처리</p>
<h2 class="page-title">수납 처리</h2>


<c:if test="${not empty message}">
  <p class="msg">${message}</p>
</c:if>

<form method="get" action="${pageContext.request.contextPath}/payment/list">
  <label>고지연월 <input type="text" name="billYm" value="${search.billYm}" maxlength="6" size="8"></label>
  <label>수용가번호 <input type="text" name="custNo" value="${search.custNo}" maxlength="12" size="14"></label>
  <label>수용가명 <input type="text" name="custNm" value="${search.custNm}" maxlength="30" size="10"></label>
  <label>수납방법
    <select name="payWayCd">
      <option value="">전체</option>
      <c:forEach var="code" items="${payWayList}">
        <option value="${code.cd}" <c:if test="${search.payWayCd eq code.cd}">selected</c:if>>${code.cdNm}</option>
      </c:forEach>
    </select>
  </label>
  <label>수납일
    <input type="text" name="fromDt" value="${search.fromDt}" maxlength="8" size="8" placeholder="YYYYMMDD">
    ~
    <input type="text" name="toDt" value="${search.toDt}" maxlength="8" size="8" placeholder="YYYYMMDD">
  </label>
  <label>취소 건
    <select name="cancelYn">
      <option value="">전체</option>
      <option value="N" <c:if test="${search.cancelYn eq 'N'}">selected</c:if>>정상</option>
      <option value="Y" <c:if test="${search.cancelYn eq 'Y'}">selected</c:if>>취소</option>
    </select>
  </label>
  <button type="submit">조회</button>
  <a href="${pageContext.request.contextPath}/payment/form">수납 등록</a>
</form>

<p>모두 ${search.totalCount}건</p>

<table class="list">
  <tr>
    <th>수납번호</th>
    <th>고지연월</th>
    <th>수용가</th>
    <th>수납일</th>
    <th>고지금액</th>
    <th>수납금액</th>
    <th>수납방법</th>
    <th>금융결제원 거래번호</th>
    <th>취소</th>
    <th></th>
  </tr>
  <c:forEach var="pay" items="${list}">
    <tr>
      <td>${pay.paySeq}</td>
      <td>${pay.billYm}</td>
      <td>${pay.custNm} (${pay.custNo})</td>
      <td>${pay.payDtStr}</td>
      <td class="amt">${pay.totalAmtStr}</td>
      <td class="amt">${pay.payAmtStr}</td>
      <td>${pay.payWayNm}</td>
      <td>${pay.kftcSeq}</td>
      <td>
        <c:choose>
          <c:when test="${pay.cancelYn eq 'Y'}">취소</c:when>
          <c:otherwise>정상</c:otherwise>
        </c:choose>
      </td>
      <td>
        <c:if test="${pay.cancelYn eq 'N'}">
          <a href="${pageContext.request.contextPath}/payment/cancel?paySeq=${pay.paySeq}">수납 취소</a>
        </c:if>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty list}">
    <tr><td colspan="10">조회된 수납 내역이 없습니다.</td></tr>
  </c:if>
</table>

<div class="paging">
  <c:forEach var="i" begin="1" end="${search.totalPage}">
    <c:choose>
      <c:when test="${i eq search.page}"><strong>${i}</strong></c:when>
      <c:otherwise>
        <a href="${pageContext.request.contextPath}/payment/list?page=${i}&billYm=${search.billYm}&custNo=${search.custNo}&custNm=${search.custNm}&payWayCd=${search.payWayCd}&fromDt=${search.fromDt}&toDt=${search.toDt}&cancelYn=${search.cancelYn}">${i}</a>
      </c:otherwise>
    </c:choose>
  </c:forEach>
</div>

<h2>자동이체</h2>
<p>배치가 실패한 날 수납 담당이 여기서 수동으로 처리한다.</p>

<form method="post" action="${pageContext.request.contextPath}/payment/autodebit/make">
  <label>고지연월 <input type="text" name="billYm" maxlength="6" size="8" value="${search.billYm}"></label>
  <button type="submit">청구 파일 만들어 보내기</button>
</form>

<form method="post" action="${pageContext.request.contextPath}/payment/autodebit/receive">
  <label>청구번호 <input type="text" name="reqSeq" size="8"></label>
  <button type="submit">결과 받기</button>
</form>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
