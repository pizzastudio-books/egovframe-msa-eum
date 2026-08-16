<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
  <title>수용가 등록·수정</title>
  <meta charset="UTF-8">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<h1>
  <c:if test="${empty cust}">수용가 등록</c:if>
  <c:if test="${not empty cust}">수용가 수정</c:if>
</h1>

<form method="post" action="${pageContext.request.contextPath}/cust/save">
  <input type="hidden" name="custNo" value="${cust.custNo}">
  <table border="1">
    <tr>
      <th>수용가번호</th>
      <td>
        <c:if test="${empty cust}">등록할 때 자동으로 딴다</c:if>
        <c:if test="${not empty cust}">${cust.custNo}</c:if>
      </td>
      <th>급수개시일</th>
      <td>${cust.openDtStr}</td>
    </tr>
    <tr>
      <th>성명</th>
      <td><input type="text" name="custNm" value="${cust.custNm}" size="20"></td>
      <th>급수구역</th>
      <td>
        <select name="areaCd">
          <c:forEach var="area" items="${areaList}">
            <option value="${area.areaCd}"
              <c:if test="${cust.areaCd eq area.areaCd}">selected</c:if>>${area.areaNm}</option>
          </c:forEach>
        </select>
      </td>
    </tr>
    <tr>
      <th>주소</th>
      <td colspan="3">
        <input type="text" name="addr" value="${cust.addr}" size="50">
        <input type="text" name="addrDetail" value="${cust.addrDetail}" size="20">
      </td>
    </tr>
    <tr>
      <th>용도</th>
      <td>
        <select name="useTypeCd">
          <c:forEach var="type" items="${useTypeList}">
            <option value="${type.useTypeCd}"
              <c:if test="${cust.useTypeCd eq type.useTypeCd}">selected</c:if>>${type.useTypeNm}</option>
          </c:forEach>
        </select>
      </td>
      <th>세대원 수</th>
      <td>
        <input type="text" name="familyCnt" value="${cust.familyCnt}" size="4">
        <span class="note">등록할 때 행정정보 공동이용으로 확인한다</span>
      </td>
    </tr>
    <tr>
      <th>은행</th>
      <td><input type="text" name="bankCd" value="${cust.bankCd}" size="4"> ${cust.bankNm}</td>
      <th>자동이체 계좌번호</th>
      <td><input type="text" name="accountNo" value="${cust.accountNo}" size="24"></td>
    </tr>
  </table>
  <button type="submit">저장</button>
  <a href="${pageContext.request.contextPath}/cust/list">목록</a>
</form>

<c:if test="${not empty cust}">
  <%--
    연락처만 고치는 자리다. 2019년에 이 화면 하나를 JPA 로 새로 만들고 멈췄다.
    저장한 뒤 다시 조회하면 예전 값이 나온다는 민원이 해마다 두어 건 들어온다.
    CustService.updateContact 의 주석을 볼 것.
  --%>
  <h2>연락처 수정</h2>
  <form method="post" action="${pageContext.request.contextPath}/cust/saveContact">
    <input type="hidden" name="custNo" value="${cust.custNo}">
    <label>전화번호 <input type="text" name="telNo" value="${cust.telNo}"></label>
    <label>휴대폰 <input type="text" name="mobileNo" value="${cust.mobileNo}"></label>
    <button type="submit">연락처 저장</button>
  </form>

  <h2>계량기</h2>
  <p>
    <c:if test="${empty cust.meterNo}">달려 있는 계량기가 없습니다.</c:if>
    <c:if test="${not empty cust.meterNo}">
      ${cust.meterNo} (마지막 지침 ${cust.lastIdx})
      <a href="${pageContext.request.contextPath}/meter/change?meterNo=${cust.meterNo}">교체</a>
    </c:if>
  </p>

  <h2>최근 검침</h2>
  <table border="1">
    <tr>
      <th>검침 연월</th><th>계량기번호</th><th>검침일</th>
      <th>이전 지침</th><th>이번 지침</th><th>사용량</th><th>구분</th>
    </tr>
    <c:forEach var="read" items="${readingList}">
      <tr>
        <td>${read.readYm}</td>
        <td>${read.meterNo}</td>
        <td>${read.readDtStr}</td>
        <td>${read.prevIdx}</td>
        <td>${read.currIdx}</td>
        <td>${read.useTon}</td>
        <td>${read.readTypeNm}</td>
      </tr>
    </c:forEach>
    <c:if test="${empty readingList}">
      <tr><td colspan="7">검침 이력이 없습니다.</td></tr>
    </c:if>
  </table>

  <h2>폐전</h2>
  <form method="post" action="${pageContext.request.contextPath}/cust/close">
    <input type="hidden" name="custNo" value="${cust.custNo}">
    <label>폐전일 <input type="text" name="closeDt" value="${cust.closeDtStr}" placeholder="yyyy-MM-dd"></label>
    <button type="submit">폐전 처리</button>
  </form>
</c:if>

<p><a href="${pageContext.request.contextPath}/main">업무 메뉴</a></p>
</body>
</html>
