<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="업무 메뉴"/>
<c:set var="menu" value=""/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 업무 메뉴</p>
<h2 class="page-title">업무 메뉴</h2>

<div class="main-notice">
  <p><strong>${loginUser.userNm}</strong> 님, 안녕하십니까.</p>
  <p class="sub">이번 달 검침 마감일은 25일입니다. 마감 전에 이상 검침을 확인해 주십시오.</p>
</div>

<c:set var="role" value="${loginUser.roleCd}"/>
<ul class="main-menu clear">
  <li>
    <a href="${ctx}/cust/list">
      <strong>수용가 관리</strong>
      <span>수용가와 계량기를 찾고 고칩니다</span>
    </a>
  </li>
  <c:if test="${role eq '10' or role eq '20' or role eq '40'}">
    <li>
      <a href="${ctx}/reading/list">
        <strong>검침 입력</strong>
        <span>검침값을 넣고 이상 검침을 확인합니다</span>
      </a>
    </li>
  </c:if>
  <c:if test="${role eq '10' or role eq '20'}">
    <li>
      <a href="${ctx}/billing/list">
        <strong>요금 부과</strong>
        <span>검침 마감분의 요금을 산정하고 조정합니다</span>
      </a>
    </li>
  </c:if>
  <c:if test="${role eq '10' or role eq '30'}">
    <li>
      <a href="${ctx}/payment/list">
        <strong>수납 처리</strong>
        <span>수납을 넣고 취소합니다</span>
      </a>
    </li>
    <li>
      <a href="${ctx}/arrear/list">
        <strong>미납 관리</strong>
        <span>미납과 가산금을 보고 독촉을 보냅니다</span>
      </a>
    </li>
  </c:if>
  <c:if test="${role eq '10' or role eq '20'}">
    <li>
      <a href="${ctx}/notice/list">
        <strong>고지서</strong>
        <span>고지서를 만들고 보냅니다</span>
      </a>
    </li>
  </c:if>
  <c:if test="${role eq '10'}">
    <li>
      <a href="${ctx}/batch/run">
        <strong>배치 실행</strong>
        <span>야간 배치를 수동으로 다시 실행합니다</span>
      </a>
    </li>
  </c:if>
</ul>

<div class="main-guide">
  <p class="guide">
    민원인이 고지서 번호로 요금을 조회하는 화면은
    <a href="${ctx}/bill/inquiry">여기</a>에 있습니다. 로그인하지 않아도 열립니다.
  </p>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
