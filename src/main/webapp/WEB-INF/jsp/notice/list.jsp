<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="고지서 발송"/>
<c:set var="menu" value="notice"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<h2 class="page-title">고지서 발송</h2>

<c:if test="${not empty message}">
  <p class="error">${message}</p>
</c:if>

<form class="search" method="get" action="${ctx}/notice/list">
  <label>부과 연월 <input type="text" name="billYm" value="${cond.billYm}" size="8"></label>
  <label>성명 <input type="text" name="searchCustNm" value="${cond.searchCustNm}"></label>
  <label>발송 상태
    <select name="searchSendStatCd">
      <option value="">전체</option>
      <c:forEach var="code" items="${sendStatList}">
        <option value="${code.cd}"
          <c:if test="${cond.searchSendStatCd eq code.cd}">selected</c:if>>${code.cdNm}</option>
      </c:forEach>
    </select>
  </label>
  <input type="hidden" name="sortColumn" value="${cond.sortColumn}">
  <input type="hidden" name="sortOrder" value="${cond.sortOrder}">
  <button type="submit">조회</button>
  <a class="btn" href="${ctx}/notice/send?billYm=${cond.billYm}">일괄 작업</a>
</form>

<p>모두 ${paging.totalCount} 건 (${paging.page} / ${paging.totalPage} 쪽)</p>

<table border="1">
  <tr>
    <%-- 표 머리를 누르면 정렬 컬럼 이름이 그대로 넘어간다 --%>
    <th><a href="${ctx}/notice/list?billYm=${cond.billYm}&sortColumn=b.cust_no&sortOrder=ASC">수용가번호</a></th>
    <th><a href="${ctx}/notice/list?billYm=${cond.billYm}&sortColumn=c.cust_nm&sortOrder=ASC">성명</a></th>
    <th>주소</th>
    <th>사용량</th>
    <th><a href="${ctx}/notice/list?billYm=${cond.billYm}&sortColumn=b.total_amt&sortOrder=DESC">고지금액</a></th>
    <th>납부마감일</th>
    <th>발송상태</th>
    <th>발송일시</th>
    <th>서명</th>
    <th>고지서</th>
  </tr>
  <c:forEach var="notice" items="${noticeList}">
    <tr>
      <td>${notice.custNo}</td>
      <td>${notice.custNm}</td>
      <td>${notice.addr} ${notice.addrDetail}</td>
      <td>${notice.useTon}</td>
      <td>${notice.amtText}</td>
      <td>${notice.dueDtText}</td>
      <td>
        <c:choose>
          <c:when test="${notice.sendStatCd eq '00'}">만들지 않음</c:when>
          <c:when test="${notice.sendStatCd eq '10'}">발송 대기</c:when>
          <c:when test="${notice.sendStatCd eq '20'}">발송</c:when>
          <c:when test="${notice.sendStatCd eq '30'}">발송 실패</c:when>
          <c:otherwise>${notice.sendStatCd}</c:otherwise>
        </c:choose>
      </td>
      <td>${notice.sendDtText}</td>
      <%-- 서명 모듈이 없는 서버에서 만든 고지서는 이 칸이 빈다 --%>
      <td><c:if test="${empty notice.signValue}">없음</c:if><c:if test="${not empty notice.signValue}">있음</c:if></td>
      <td>
        <c:choose>
          <c:when test="${empty notice.pdfPath}">
            <form method="post" action="${ctx}/notice/make">
              <input type="hidden" name="billYm" value="${notice.billYm}">
              <input type="hidden" name="custNo" value="${notice.custNo}">
              <button type="submit">만들기</button>
            </form>
          </c:when>
          <c:otherwise>
            <a href="${ctx}/notice/download?billYm=${notice.billYm}&custNo=${notice.custNo}">내려받기</a>
          </c:otherwise>
        </c:choose>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty noticeList}">
    <tr><td colspan="10">조회된 고지 내역이 없습니다.</td></tr>
  </c:if>
</table>

<div class="paging">
  <c:forEach var="i" begin="1" end="${paging.totalPage}">
    <c:if test="${i eq paging.page}"><strong>${i}</strong></c:if>
    <c:if test="${i ne paging.page}">
      <a href="${ctx}/notice/list?page=${i}&billYm=${cond.billYm}&searchCustNm=${cond.searchCustNm}&searchSendStatCd=${cond.searchSendStatCd}&sortColumn=${cond.sortColumn}&sortOrder=${cond.sortOrder}">${i}</a>
    </c:if>
  </c:forEach>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
