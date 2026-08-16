<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="계량기 교체"/>
<c:set var="menu" value="cust"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 수용가 &gt; 계량기 교체</p>
<h2 class="page-title">계량기 교체</h2>


<h2>지금 달려 있는 계량기</h2>
<table border="1">
  <tr>
    <th>계량기번호</th><td>${meter.meterNo}</td>
    <th>수용가</th><td>${meter.custNo} ${meter.custNm}</td>
  </tr>
  <tr>
    <th>급수구역</th><td>${meter.areaNm}</td>
    <th>주소</th><td>${meter.addr}</td>
  </tr>
  <tr>
    <th>구경(mm)</th><td>${meter.caliber}</td>
    <th>설치일</th><td>${meter.installDtStr} (${meter.usedYear}년 경과)</td>
  </tr>
  <tr>
    <th>마지막 지침</th><td colspan="3">${meter.lastIdx}</td>
  </tr>
</table>

<h2>교체 내용</h2>
<form method="post" action="${pageContext.request.contextPath}/meter/changeSave">
  <input type="hidden" name="oldMeterNo" value="${meter.meterNo}">
  <input type="hidden" name="custNo" value="${meter.custNo}">
  <table border="1">
    <tr>
      <th>새 계량기번호</th>
      <td>
        <input type="text" name="meterNo" value="${meter.meterNo}" size="18">
        <span class="note">번호를 그대로 두면 기물만 바꾼 것으로 처리한다</span>
      </td>
    </tr>
    <tr>
      <th>교체일</th>
      <td><input type="text" name="changeDt" placeholder="yyyy-MM-dd"></td>
    </tr>
    <tr>
      <th>구경(mm)</th>
      <td><input type="text" name="caliber" value="${meter.caliber}" size="4"></td>
    </tr>
    <tr>
      <th>철거 지침</th>
      <td>
        ${meter.lastIdx}
        <span class="note">지금 값을 그대로 이력에 남긴다</span>
      </td>
    </tr>
    <tr>
      <th>새 계량기 지침</th>
      <td>
        <input type="text" name="newIdx" value="0" size="10">
        <span class="note">다음 달 검침에서 이 값을 이전 지침으로 쓴다</span>
      </td>
    </tr>
    <tr>
      <th>교체 사유</th>
      <td>
        <select name="reasonCd">
          <c:forEach var="reason" items="${reasonList}">
            <option value="${reason.cd}">${reason.cdNm}</option>
          </c:forEach>
        </select>
      </td>
    </tr>
  </table>
  <button type="submit">교체 처리</button>
  <a href="${pageContext.request.contextPath}/meter/list">목록</a>
</form>

<h2>교체 이력</h2>
<table border="1">
  <tr>
    <th>교체일</th><th>철거 계량기</th><th>새 계량기</th>
    <th>철거 지침</th><th>새 지침</th><th>사유</th><th>처리자</th>
  </tr>
  <c:forEach var="hist" items="${histList}">
    <tr>
      <td>${hist.changeDtStr}</td>
      <td>${hist.oldMeterNo}</td>
      <td>${hist.meterNo}</td>
      <td>${hist.oldIdx}</td>
      <td>${hist.newIdx}</td>
      <td>${hist.reasonNm}</td>
      <td>${hist.regId}</td>
    </tr>
  </c:forEach>
  <c:if test="${empty histList}">
    <tr><td colspan="7">교체 이력이 없습니다.</td></tr>
  </c:if>
</table>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
