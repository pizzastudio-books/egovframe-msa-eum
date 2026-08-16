<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
  왼쪽 메뉴. header.jsp 다음에 가져다 쓴다.

  가져다 쓰는 화면이 앞에서 정한 menu 값과 같은 항목에 불이 들어온다.
  값은 cust · reading · billing · payment · arrear · notice · batch 7개다.

  권한별로 메뉴를 감추는데, 감추기만 하고 서버에서 다시 확인하지 않는다.
  주소를 직접 넣으면 검침원도 부과 화면이 열린다. 2016년 점검에서 지적받았고
  그때 메뉴를 감추는 것으로 답했다.

  마지막에 <div id="content"> 를 열어 둔다. 닫는 것은 footer.jsp 다.
--%>
<c:set var="role" value="${loginUser.roleCd}"/>
  <div id="lnb">

    <p class="lnb-title">업무</p>
    <ul>
      <li class="${menu eq 'cust' ? 'on' : ''}">
        <a href="${ctx}/cust/list">수용가</a>
      </li>
      <c:if test="${role eq '10' or role eq '20' or role eq '40'}">
        <li class="${menu eq 'reading' ? 'on' : ''}">
          <a href="${ctx}/reading/list">검침</a>
        </li>
      </c:if>
      <c:if test="${role eq '10' or role eq '20'}">
        <li class="${menu eq 'billing' ? 'on' : ''}">
          <a href="${ctx}/billing/list">부과</a>
        </li>
      </c:if>
      <c:if test="${role eq '10' or role eq '30'}">
        <li class="${menu eq 'payment' ? 'on' : ''}">
          <a href="${ctx}/payment/list">수납</a>
        </li>
        <li class="${menu eq 'arrear' ? 'on' : ''}">
          <a href="${ctx}/arrear/list">미납</a>
        </li>
      </c:if>
      <c:if test="${role eq '10' or role eq '20' or role eq '30'}">
        <li class="${menu eq 'notice' ? 'on' : ''}">
          <a href="${ctx}/notice/list">고지서</a>
        </li>
      </c:if>
      <c:if test="${role eq '10'}">
        <li class="${menu eq 'batch' ? 'on' : ''}">
          <a href="${ctx}/batch/run">배치</a>
        </li>
      </c:if>
    </ul>

    <p class="lnb-title">알림</p>
    <div class="lnb-notice">
      검침 마감은 매월 25일입니다.<br>
      부과 확정 뒤에는 검침값을 고칠 수 없습니다.<br>
      문의: 요금관리팀 (내선 2314)
    </div>

  </div>

  <div id="content">
