<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="수납 등록"/>
<c:set var="menu" value="payment"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 수납 &gt; 수납 등록</p>
<h2 class="page-title">수납 등록</h2>


<c:if test="${not empty message}">
  <p class="msg">${message}</p>
</c:if>

<form method="get" action="${pageContext.request.contextPath}/payment/form">
  <label>고지연월 <input type="text" name="billYm" value="${billYm}" maxlength="6" size="8"></label>
  <label>수용가번호 <input type="text" name="custNo" value="${custNo}" maxlength="12" size="14"></label>
  <button type="submit">고지 조회</button>
</form>

<c:if test="${not empty bill}">
  <h2>고지 내역</h2>
  <table class="view">
    <tr>
      <th>고지연월</th><td>${bill.billYm}</td>
      <th>수용가</th><td>${bill.custNm} (${bill.custNo})</td>
    </tr>
    <tr>
      <th>고지금액</th><td class="amt">${bill.totalAmtStr}</td>
      <th>납부 마감일</th><td>${bill.dueDtStr}</td>
    </tr>
    <tr>
      <th>수납 상태</th>
      <td colspan="3">
        <c:choose>
          <c:when test="${bill.payStatCd eq '20'}">수납</c:when>
          <c:when test="${bill.payStatCd eq '30'}">취소</c:when>
          <c:otherwise>미납</c:otherwise>
        </c:choose>
      </td>
    </tr>
  </table>

  <c:if test="${bill.payStatCd ne '20'}">
    <h2>수납 처리</h2>
    <form method="post" action="${pageContext.request.contextPath}/payment/save">
      <input type="hidden" name="billYm" value="${bill.billYm}">
      <input type="hidden" name="custNo" value="${bill.custNo}">
      <table class="view">
        <tr>
          <th>수납금액</th>
          <td><input type="text" name="payAmt" value="${bill.totalAmt}" size="14"></td>
        </tr>
        <tr>
          <th>수납방법</th>
          <td>
            <select name="payWayCd">
              <c:forEach var="code" items="${payWayList}">
                <option value="${code.cd}">${code.cdNm}</option>
              </c:forEach>
            </select>
          </td>
        </tr>
        <tr>
          <th>금융결제원 거래번호</th>
          <td><input type="text" name="kftcSeq" size="30" maxlength="30"></td>
        </tr>
      </table>
      <p class="note">
        저장하면 수납 내역과 고지 상태와 미납 상태가 함께 바뀐다. 저장은 한 번만 누른다.
      </p>
      <button type="submit">저장</button>
    </form>
  </c:if>

  <h2>이 고지의 수납 이력</h2>
  <table class="list">
    <tr>
      <th>수납번호</th><th>수납일</th><th>수납금액</th><th>수납방법</th><th>취소</th>
    </tr>
    <c:forEach var="pay" items="${payList}">
      <tr>
        <td>${pay.paySeq}</td>
        <td>${pay.payDtStr}</td>
        <td class="amt">${pay.payAmtStr}</td>
        <td>${pay.payWayCd}</td>
        <td>${pay.cancelYn}</td>
      </tr>
    </c:forEach>
    <c:if test="${empty payList}">
      <tr><td colspan="5">수납 이력이 없습니다.</td></tr>
    </c:if>
  </table>
</c:if>

<p><a href="${pageContext.request.contextPath}/payment/list">수납 목록</a></p>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
