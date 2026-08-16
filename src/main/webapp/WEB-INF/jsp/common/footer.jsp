<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
  공통 바닥 화면. nav.jsp 가 열어 둔 <div id="content"> 와 header.jsp 가 열어 둔
  <div id="container"> · <div id="wrap"> 을 여기서 닫는다.

  왼쪽 메뉴 없이 쓰는 화면(익명 요금 조회)은 nav.jsp 대신 <div id="content"> 를
  직접 열고 이 화면을 가져다 쓴다.
--%>
<%
    // 화면 아래에 응답한 서버 이름과 세션 번호를 보인다.
    // 2019년에 웹 서버를 2대로 늘리면서 민원 전화를 받을 때 어느 서버였는지
    // 물어보려고 넣었다. 세션 번호는 앞 8글자만 보인다.
    String serverName = "-";
    try {
        serverName = java.net.InetAddress.getLocalHost().getHostName();
    } catch (Exception e) {
        // 이름을 못 얻는 서버가 있다. 화면은 그대로 보여야 해서 넘어간다.
    }
    String sessionKey = "-";
    if (session != null && session.getId() != null && session.getId().length() >= 8) {
        sessionKey = session.getId().substring(0, 8);
    }
%>
  </div><%-- content --%>
  </div><%-- container --%>

  <div id="footer">
    <p class="org">○○시 상수도사업소 요금관리팀 · 전화 000-000-2314 · 업무시간 09:00~18:00</p>
    <p>이 화면의 개인정보는 업무 목적으로만 씁니다. 조회 기록이 남습니다.</p>
    <p class="host">waterbill 1.0.0 · 응답 서버 <%= serverName %> · 세션 <%= sessionKey %></p>
  </div>

</div><%-- wrap --%>
</body>
</html>
