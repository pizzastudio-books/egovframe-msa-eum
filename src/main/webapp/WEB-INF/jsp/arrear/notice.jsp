<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="미납 독촉"/>
<c:set var="menu" value="arrear"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 미납 &gt; 미납 독촉</p>
<h2 class="page-title">미납 독촉</h2>


<c:if test="${not empty message}">
  <p class="msg">${message}</p>
</c:if>

<h2>독촉 대상 만들기</h2>
<p>1차는 3개월, 2차는 6개월, 단수 예고는 12개월 이상 밀린 수용가다.</p>
<form method="post" action="${pageContext.request.contextPath}/arrear/notice/make">
  <label>구분
    <select name="noticeCd">
      <option value="10">1차 독촉</option>
      <option value="20">2차 독촉</option>
      <option value="30">단수 예고</option>
    </select>
  </label>
  <label>밀린 달 <input type="text" name="overMonthFrom" value="3" size="4"> 개월 이상</label>
  <button type="submit">대상 만들기</button>
</form>

<h2>독촉 목록</h2>
<form method="get" action="${pageContext.request.contextPath}/arrear/notice">
  <label>수용가명 <input type="text" name="custNm" value="${search.custNm}" maxlength="30" size="10"></label>
  <label>구분
    <select name="noticeCd">
      <option value="">전체</option>
      <option value="10" <c:if test="${search.noticeCd eq '10'}">selected</c:if>>1차 독촉</option>
      <option value="20" <c:if test="${search.noticeCd eq '20'}">selected</c:if>>2차 독촉</option>
      <option value="30" <c:if test="${search.noticeCd eq '30'}">selected</c:if>>단수 예고</option>
    </select>
  </label>
  <label>발송
    <select name="sendYn">
      <option value="">전체</option>
      <option value="N" <c:if test="${search.sendYn eq 'N'}">selected</c:if>>발송 전</option>
      <option value="Y" <c:if test="${search.sendYn eq 'Y'}">selected</c:if>>발송 완료</option>
    </select>
  </label>
  <button type="submit">조회</button>
</form>

<p>모두 ${search.totalCount}건</p>

<table class="list">
  <tr>
    <th>독촉번호</th>
    <th>구분</th>
    <th>독촉일</th>
    <th>수용가</th>
    <th>휴대전화</th>
    <th>청구금액</th>
    <th>발송</th>
    <th></th>
  </tr>
  <c:forEach var="notice" items="${list}">
    <tr>
      <td>${notice.noticeSeq}</td>
      <td>${notice.noticeNm}</td>
      <td>${notice.noticeDtStr}</td>
      <td>${notice.custNm} (${notice.custNo})</td>
      <td>${notice.mobileNo}</td>
      <td class="amt">${notice.totalAmtStr}</td>
      <td>
        <c:choose>
          <c:when test="${notice.sendYn eq 'Y'}">발송 완료</c:when>
          <c:otherwise>발송 전</c:otherwise>
        </c:choose>
      </td>
      <td>
        <c:if test="${notice.sendYn eq 'N'}">
          <form method="post" action="${pageContext.request.contextPath}/arrear/notice/send">
            <input type="hidden" name="noticeSeq" value="${notice.noticeSeq}">
            <button type="submit">문자 발송</button>
          </form>
        </c:if>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty list}">
    <tr><td colspan="8">독촉 대상이 없습니다.</td></tr>
  </c:if>
</table>

<div class="paging">
  <c:forEach var="i" begin="1" end="${search.totalPage}">
    <c:choose>
      <c:when test="${i eq search.page}"><strong>${i}</strong></c:when>
      <c:otherwise>
        <a href="${pageContext.request.contextPath}/arrear/notice?page=${i}&custNm=${search.custNm}&noticeCd=${search.noticeCd}&sendYn=${search.sendYn}">${i}</a>
      </c:otherwise>
    </c:choose>
  </c:forEach>
</div>

<p class="note">
  문자 발송은 중계 서버를 그대로 부른다. 응답이 늦으면 이 화면도 함께 늦어진다.
</p>

<p>
  <a href="${pageContext.request.contextPath}/arrear/list">미납 목록</a>
  <a href="${pageContext.request.contextPath}/main">업무 메뉴</a>
</p>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
