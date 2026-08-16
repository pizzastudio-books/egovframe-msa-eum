<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="수납 취소"/>
<c:set var="menu" value="payment"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 수납 &gt; 수납 취소</p>
<h2 class="page-title">수납 취소</h2>


<c:if test="${not empty message}">
  <p class="msg">${message}</p>
</c:if>

<c:if test="${not empty payment}">
  <table class="view">
    <tr>
      <th>수납번호</th><td>${payment.paySeq}</td>
      <th>고지연월</th><td>${payment.billYm}</td>
    </tr>
    <tr>
      <th>수용가</th><td>${payment.custNm} (${payment.custNo})</td>
      <th>수납일</th><td>${payment.payDtStr}</td>
    </tr>
    <tr>
      <th>수납금액</th><td class="amt">${payment.payAmtStr}</td>
      <th>수납방법</th><td>${payment.payWayNm}</td>
    </tr>
    <tr>
      <th>납부 마감일</th><td>${payment.dueDtStr}</td>
      <th>취소 여부</th><td>${payment.cancelYn}</td>
    </tr>
  </table>

  <c:choose>
    <c:when test="${payment.cancelYn eq 'Y'}">
      <p class="msg">이미 취소된 수납입니다.</p>
    </c:when>
    <c:otherwise>
      <form method="post" action="${pageContext.request.contextPath}/payment/cancel">
        <input type="hidden" name="paySeq" value="${payment.paySeq}">
        <table class="view">
          <tr>
            <th>취소금액</th>
            <td><input type="text" name="cancelAmt" value="${payment.payAmt}" size="14"></td>
          </tr>
          <tr>
            <th>취소사유</th>
            <td>
              <select name="reasonCd">
                <c:forEach var="code" items="${reasonList}">
                  <option value="${code.cd}">${code.cdNm}</option>
                </c:forEach>
              </select>
            </td>
          </tr>
        </table>
        <p class="note">
          취소하면 고지가 미납으로 돌아가고 미납 내역이 되살아난다.
          납부 마감일이 지난 건은 가산금이 다시 계산된다.
        </p>
        <button type="submit">취소 처리</button>
      </form>
    </c:otherwise>
  </c:choose>
</c:if>

<p><a href="${pageContext.request.contextPath}/payment/list">수납 목록</a></p>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
