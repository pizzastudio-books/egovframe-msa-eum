<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="배치 재실행"/>
<c:set var="menu" value="batch"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 배치 &gt; 배치 재실행</p>
<h2 class="page-title">배치 재실행</h2>

<p class="anon">
  야간에 실패한 배치를 다시 실행합니다. 관리자만 쓸 수 있습니다.
  앞 단계가 안 끝난 배치는 실행해도 건너뜁니다.
</p>

<c:if test="${not empty message}">
  <p class="error">${message}</p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/batch/run">
  <label>대상 연월
    <input type="text" name="targetYm" value="${targetYm}" maxlength="6" size="8">
  </label>
  <label>배치
    <select name="batchId">
      <option value="READING_CLOSE">검침 마감 (매월 25일 01시)</option>
      <option value="BILLING">요금 산정 (매월 25일 02시)</option>
      <option value="NOTICE">고지서 발송 (매월 25일 03시)</option>
      <option value="ARREAR">미납 이월 (매월 1일 04시)</option>
    </select>
  </label>
  <button type="submit">실행</button>
</form>

<p>
  대상 연월 ${targetYm} 의 고지 건수 : ${billCnt}
  &nbsp; / &nbsp; 가장 최근 부과 연월 : ${latestBillYm}
</p>

<h2>배치별 마지막 실행</h2>
<table border="1">
  <tr>
    <th>배치</th><th>대상 연월</th><th>실행자</th>
    <th>시작</th><th>종료</th><th>건수</th><th>결과</th><th>내용</th>
  </tr>
  <c:forEach var="row" items="${lastList}">
    <tr>
      <td>${row.batchNm}</td>
      <td>${row.targetYm}</td>
      <td>${row.runBy}</td>
      <td>${row.startDtText}</td>
      <td>${row.endDtText}</td>
      <td>${row.procCnt}</td>
      <td>${row.resultNm}</td>
      <td>${row.message}</td>
    </tr>
  </c:forEach>
  <c:if test="${empty lastList}">
    <tr><td colspan="8">이 프로세스에서 실행한 배치가 없습니다.</td></tr>
  </c:if>
</table>

<h2>최근 실행 이력</h2>
<p class="anon">
  이력은 프로세스 메모리에 있습니다. 톰캣을 다시 실행하면 사라지고, 50건이 넘으면
  오래된 것부터 없어집니다. 남은 기록은 /var/log/waterbill/waterbill.log 에 있습니다.
</p>
<table border="1">
  <tr>
    <th>배치</th><th>대상 연월</th><th>실행자</th>
    <th>시작</th><th>소요(초)</th><th>건수</th><th>결과</th><th>내용</th>
  </tr>
  <c:forEach var="row" items="${historyList}">
    <tr>
      <td>${row.batchNm}</td>
      <td>${row.targetYm}</td>
      <td>${row.runBy}</td>
      <td>${row.startDtText}</td>
      <td>${row.elapsedSec}</td>
      <td>${row.procCnt}</td>
      <td>${row.resultNm}</td>
      <td>${row.message}</td>
    </tr>
  </c:forEach>
</table>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
