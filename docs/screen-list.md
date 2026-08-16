# 화면 목록

상수도 요금관리 시스템의 화면 목록입니다. 2013-04 개통 때 12개로 시작했고 지금은
24개입니다. JSP 22개와 타임리프 2개입니다.

뷰 이름은 컨트롤러가 돌려주는 값입니다. `th/` 로 시작하면 타임리프가 받고, 나머지는
`/WEB-INF/jsp/<뷰 이름>.jsp` 를 찾습니다(`servlet-context.xml`).

## 기준정보 화면

| 화면 이름 | 주소 | 뷰 이름 | 권한 | 쓰는 테이블 |
| --- | --- | --- | --- | --- |
| 로그인 | `/login` | `sys/login` | 없음 | tb_user |
| 업무 메뉴 | `/main` | `sys/main` | 전원 | 없음 |
| 수용가 목록 | `/cust/list` | `cust/list` | 전원 | tb_cust · tb_area · tb_use_type |
| 수용가 등록·수정 | `/cust/form` | `cust/form` | 관리자 · 부과담당 | tb_cust · tb_meter · tb_reading · tb_auto_debit |
| 수용가 상세 | 연결 안 됨 | `th/custView` | 전원 | tb_cust · tb_meter · tb_reading |
| 계량기 목록 | `/meter/list` | `meter/list` | 관리자 · 부과담당 | tb_meter · tb_cust · tb_area |
| 계량기 교체 | `/meter/change` | `meter/change` | 관리자 · 부과담당 | tb_meter · tb_meter_hist |

## 검침 화면

| 화면 이름 | 주소 | 뷰 이름 | 권한 | 쓰는 테이블 |
| --- | --- | --- | --- | --- |
| 검침 계획·마감 | `/reading/plan` | `reading/plan` | 관리자 · 부과담당 | tb_reading_plan · tb_area |
| 검침 목록 | `/reading/list` | `reading/list` | 관리자 · 부과담당 · 검침원 | tb_reading · tb_cust · tb_meter |
| 검침 입력 | `/reading/form` | `reading/form` | 관리자 · 부과담당 · 검침원 | tb_reading · tb_meter · tb_reading_photo |
| 이상 검침 확인 | `/reading/error` | `reading/error` | 관리자 · 부과담당 | tb_reading_error · tb_reading · tb_cust |

## 부과·고지서 화면

| 화면 이름 | 주소 | 뷰 이름 | 권한 | 쓰는 테이블 |
| --- | --- | --- | --- | --- |
| 부과 목록 | `/billing/list` | `billing/list` | 관리자 · 부과담당 | tb_bill · tb_cust · tb_code |
| 고지 상세 | `/billing/detail` | `billing/detail` | 관리자 · 부과담당 | tb_bill · tb_bill_step · tb_bill_detail · tb_bill_adjust |
| 고지 상세 (타임리프) | 연결 안 됨 | `th/billView` | 관리자 · 부과담당 | tb_bill · tb_bill_step · tb_bill_detail |
| 요금 조정 | `/billing/adjust` | `billing/adjust` | 관리자 · 부과담당 | tb_bill_adjust · tb_bill |
| 고지서 목록 | `/notice/list` | `notice/list` | 관리자 · 부과담당 · 수납담당 | tb_bill_notice · tb_bill · tb_cust |
| 고지서 발송 | `/notice/send` | `notice/send` | 관리자 · 부과담당 · 수납담당 | tb_bill_notice · tb_sms_log |
| 익명 요금 조회 | `/bill/inquiry` | `billing/inquiry` | 없음 | tb_bill · tb_cust |

## 수납·미납 화면

| 화면 이름 | 주소 | 뷰 이름 | 권한 | 쓰는 테이블 |
| --- | --- | --- | --- | --- |
| 수납 목록 | `/payment/list` | `payment/list` | 관리자 · 수납담당 | tb_payment · tb_bill · tb_cust |
| 창구 수납 등록 | `/payment/form` | `payment/form` | 관리자 · 수납담당 | tb_payment · tb_bill · tb_auto_debit |
| 수납 취소 | `/payment/cancel` | `payment/cancel` | 관리자 · 수납담당 | tb_payment_cancel · tb_payment · tb_bill |
| 미납 목록 | `/arrear/list` | `arrear/list` | 관리자 · 수납담당 | tb_arrear · tb_arrear_interest · tb_cust |
| 미납 독촉 | `/arrear/notice` | `arrear/notice` | 관리자 · 수납담당 | tb_arrear_notice · tb_arrear · tb_sms_log |
| 배치 실행 | `/batch/run` | `batch/run` | 관리자 | tb_reading_plan · tb_bill · tb_bill_notice · tb_arrear |

익명 요금 조회는 수용가가 고지서에 적힌 번호로 자기 요금을 확인하는 화면입니다.
`LoginFilter` 가 로그인을 확인하지 않고 통과시킵니다. 민원 창구 부담을 줄이려고
2018년에 열었고, 측정할 때 이 길과 직원 로그인 길을 따로 잽니다.

## 화면 없이 처리만 하는 주소

| 주소 | 방식 | 하는 처리 |
| --- | --- | --- |
| `/logout` | GET | 세션 무효화 |
| `/health` | GET | 배포 확인. 데이터베이스는 보지 않습니다 |
| `/cust/save` · `/cust/saveContact` · `/cust/close` | POST | 수용가 저장과 폐전 |
| `/cust/download` | GET | 수용가 목록 파일 내려받기 |
| `/meter/changeSave` | POST | 계량기 교체 저장 |
| `/reading/save` · `/reading/close` | POST | 검침 저장과 마감 |
| `/reading/photo` | GET | 검침 사진 내려받기 |
| `/reading/error/confirm` | POST | 이상 검침 확인 처리 |
| `/billing/calc` · `/billing/recalc` | POST | 요금 산정과 재산정 |
| `/notice/make` · `/notice/makeAll` · `/notice/sendAll` | POST | 고지서 생성과 발송 |
| `/notice/progress` · `/notice/download` | GET | 발송 진행 상태와 고지서 PDF |
| `/payment/save` | POST | 창구 수납 저장 |
| `/payment/autodebit/make` · `/payment/autodebit/receive` | POST | 자동이체 청구와 결과 처리 |
| `/arrear/interest` · `/arrear/interest/calc` | GET · POST | 가산금 조회와 계산 |
| `/arrear/notice/make` · `/arrear/notice/send` | POST | 독촉 생성과 발송 |
| `/batch/run` | POST | 배치 실행 |

## 권한 코드

`tb_user.role_cd` 값입니다. 세션의 `loginUser.roleCd` 로 들어옵니다.

| 코드 | 권한 이름 | 볼 수 있는 메뉴 |
| --- | --- | --- |
| 10 | 관리자 | 전체 |
| 20 | 부과담당 | 수용가 · 검침 · 부과 · 고지서 |
| 30 | 수납담당 | 수용가 · 수납 · 미납 · 고지서 |
| 40 | 검침원 | 수용가 · 검침 |

메뉴는 `nav.jsp` 가 권한별로 감춥니다. 감추기만 하고 서버에서 다시 확인하지 않아서
주소를 직접 넣으면 열립니다. 2016년 점검에서 지적받은 내용입니다.

## 공통 조각

`/WEB-INF/jsp/common/` 아래에 3개가 있습니다.

| 파일 | 하는 일 | 알아 둘 점 |
| --- | --- | --- |
| `header.jsp` | 문서 머리, 위쪽 띠, 로그인한 직원 이름, CSS·스크립트 연결 | `ctx` 변수를 여기서 정합니다 |
| `nav.jsp` | 왼쪽 메뉴 7개, 권한별 감춤 | `menu` 값과 같은 항목에 불이 들어옵니다 |
| `footer.jsp` | 바닥 글, 응답 서버 이름과 세션 번호 | `header` · `nav` 가 연 `div` 를 여기서 닫습니다 |

가져다 쓰는 방법입니다.

```jsp
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="수용가 관리"/>
<c:set var="menu" value="cust"/>
<%@ include file="/WEB-INF/jsp/common/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/nav.jsp" %>

  <h2 class="title">수용가 관리</h2>
  ... 본문 ...

<%@ include file="/WEB-INF/jsp/common/footer.jsp" %>
```

`menu` 값은 `cust` · `reading` · `billing` · `payment` · `arrear` · `notice` · `batch`
7개입니다.

세 조각에는 `page` 지시자가 없습니다. `<%@ include %>` 는 부르는 화면과 한 파일로
합쳐지므로 `contentType` 을 두 곳에 적으면 화면이 만들어지지 않습니다. 한글 인코딩은
`web.xml` 의 `jsp-config` 가 정합니다.

**공통 조각을 안 쓰는 화면이 섞여 있습니다.** 화면을 급하게 만들 때 `<html><head>` 를
화면 안에 직접 적은 것이 여럿입니다. 그런 화면은 위쪽 띠도 왼쪽 메뉴도 없이 본문만
나옵니다. `style.css` 아래쪽에 이름 없는 태그용 규칙을 덧붙여 표와 제목만 비슷하게
맞춰 두었습니다.

## 정적 파일

| 파일 | 내용 |
| --- | --- |
| `static/css/style.css` | 공통 스타일. 본문 폭 1000px 고정, 파란 계열, 표 중심 |
| `static/js/common.js` | 쪽 이동, 달력, 금액 쉼표, 입력 검사, 팝업, 요금 미리 보기 |
| `static/js/jquery-1.11.3.min.js` | jQuery. 업무망이라 서버 안 파일을 부릅니다 |

숫자에 쉼표를 넣는 일은 화면에서 `comma()` 로 합니다. JSTL 은 core 만 쓰기로 해서
`fmt` 태그를 쓰지 않습니다.

`common.js` 의 주요 함수입니다.

| 함수 | 하는 일 |
| --- | --- |
| `goPage(page)` | `id="searchForm"` 폼의 `page` 값을 바꾸고 다시 조회합니다 |
| `comma(value)` · `unComma(value)` | 금액에 쉼표를 넣고 뺍니다 |
| `openCalendar(inputId)` | 입력칸 아래에 달력을 그립니다 |
| `chkRequired` · `chkNumber` · `chkYm` · `chkDate` · `chkCustNo` | 입력값 검사 |
| `openAddrPopup` · `openCustPopup` | 주소 검색과 수용가 찾기 팝업 |
| `downloadAttach(fileSeq)` | 첨부 파일 내려받기 |
| `previewFee(useTon)` | 검침 입력 화면에서 요금을 미리 보입니다 |

`openCustPopup` 은 `/cust/popup`, `downloadAttach` 는 `/common/attach/download` 를
부릅니다. 두 주소는 아직 서버에 없습니다. 화면을 만들다 남긴 함수입니다.

## 타임리프로 이전하다 중단한 화면

2021-06 에 화면을 타임리프로 옮기는 일을 시작해서 2개까지 만들고 담당자가 바뀌면서
중단했습니다. 두 화면은 `/WEB-INF/templates/th/` 아래에 있습니다.

| 파일 | 화면 | JSP 화면과 다른 점 |
| --- | --- | --- |
| `th/custView.html` | 수용가 상세 | 왼쪽 메뉴가 없습니다. 날짜가 `2019.08.25` 입니다. 계좌번호를 가리지 않습니다 |
| `th/billView.html` | 고지 상세 | 위쪽 띠 색이 다릅니다. 요금 조정과 발송 이력은 안 옮겼습니다 |

두 화면은 `header.jsp` 를 쓰지 않습니다. 타임리프 쪽에는 공통 조각을 만들지 않았습니다.

받는 모델 이름은 JSP 화면과 같습니다. `th/custView` 는 `cust` · `meterList` ·
`readingList`, `th/billView` 는 `bill` · `stepList` · `detailList` 입니다. 컨트롤러가
아직 이 뷰 이름을 돌려주지 않아서 화면으로는 안 열립니다. 이미지를 만들 때 JSP 와
타임리프가 함께 도는 상태가 그대로 들어갑니다(2장).

## 그대로 둔 곳과 다루는 장

| 내용 | 있는 곳 | 장 |
| --- | --- | --- |
| 컨텍스트 경로와 연계 서버 주소가 스크립트에 적혀 있음 | `common.js` 위쪽 | 9장 |
| 통신 오류를 화면에 알리지 않고 로그에만 남김 | `common.js` 의 `ajaxError` | 7장 |
| 요금 계산을 화면에도 옮겨 적어 서버와 값이 갈라짐 | `common.js` 의 `previewFee` | 16장 |
| 권한 확인이 메뉴 감추기로만 되어 있음 | `nav.jsp` | 13장 |
| 응답 서버 이름과 세션 번호를 바닥에 보임 | `footer.jsp` | 10장 |
| 계좌번호를 가리지 않고 보임 | `th/custView.html` | 13장 |
| 화면 폭 1000px 고정과 서버 안 jQuery 파일 | `style.css` · `header.jsp` | 2장 |
| 화면마다 머리글을 따로 적어 공통 조각을 안 씀 | 업무 화면 여럿 | 2장 |
