<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="검침 입력"/>
<c:set var="menu" value="reading"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

<p class="path">홈 &gt; 검침 &gt; 검침 입력</p>
<h2 class="page-title">검침 입력</h2>

<p>
  ${loginUser.userNm} 님 |
  <a href="${pageContext.request.contextPath}/reading/list?readYm=${reading.readYm}&amp;areaCd=${reading.areaCd}">목록</a>
</p>

<c:if test="${empty reading}">
  <p class="error">수용가를 찾지 못했습니다.</p>
</c:if>

<c:if test="${not empty reading}">
<form method="post" action="${pageContext.request.contextPath}/reading/save"
      enctype="multipart/form-data">

  <input type="hidden" name="readYm" value="${reading.readYm}">
  <input type="hidden" name="custNo" value="${reading.custNo}">
  <input type="hidden" name="areaCd" value="${reading.areaCd}">
  <input type="hidden" name="meterNo" value="${reading.meterNo}">

  <table class="form">
    <tr>
      <th>검침 연월</th>
      <td>${reading.readYm}</td>
    </tr>
    <tr>
      <th>수용가</th>
      <td>${reading.custNo} ${reading.custNm}</td>
    </tr>
    <tr>
      <th>주소</th>
      <td>${reading.addr}</td>
    </tr>
    <tr>
      <th>구역</th>
      <td>${reading.areaCd} ${reading.areaNm}</td>
    </tr>
    <tr>
      <th>계량기</th>
      <td>${reading.meterNo}</td>
    </tr>
    <tr>
      <th>지난 지침</th>
      <td>${reading.prevIdx}</td>
    </tr>
    <tr>
      <th>이번 지침</th>
      <td><input type="text" name="currIdx" value="${reading.currIdx}" required></td>
    </tr>
    <tr>
      <th>검침일</th>
      <td><input type="date" name="readDt" value="${reading.readDtValue}"></td>
    </tr>
    <tr>
      <th>검침 구분</th>
      <td>
        <select name="readTypeCd">
          <c:forEach var="code" items="${readTypeList}">
            <option value="${code.cd}"
              <c:if test="${reading.readTypeCd eq code.cd}">selected</c:if>>${code.cdNm}</option>
          </c:forEach>
        </select>
      </td>
    </tr>
    <tr>
      <th>검침 사진</th>
      <td>
        <input type="file" name="photo" accept="image/*">
        <input type="file" name="photo" accept="image/*">
        <input type="file" name="photo" accept="image/*">
        <span class="note">계량기와 대문 번지가 함께 나오게 찍습니다. 3장까지 올립니다.</span>
      </td>
    </tr>
  </table>

  <button type="submit">저장</button>
</form>

<h2>올린 사진</h2>
<ul class="photo">
  <c:forEach var="photo" items="${photoList}">
    <li>
      <a href="${pageContext.request.contextPath}/reading/photo?photoSeq=${photo.photoSeq}">
        ${photo.regDtText}
      </a>
      (${photo.fileSize} 바이트)
    </li>
  </c:forEach>
  <c:if test="${empty photoList}">
    <li>올린 사진이 없습니다.</li>
  </c:if>
</ul>

<p class="note">
  사용량은 이번 지침에서 지난 지침을 뺀 값입니다. 계량기를 교체한 달은 교체 이력으로 계산합니다.
  지난 6개월 평균과 크게 다르면 이상 검침 목록에 올라갑니다.
</p>
</c:if>

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
