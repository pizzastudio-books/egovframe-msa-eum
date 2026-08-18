/* ------------------------------------------------------------------
 * 상수도 요금관리 시스템 공통 스크립트
 *
 * 2013-04 개통 때 만들고 화면이 늘 때마다 덧붙였다. jQuery 1.11.3 을 먼저
 * 부른 뒤에 이 파일을 부른다(header.jsp 참고).
 *
 * 여기 있는 함수는 이름이 전역이다. 화면에서 onclick 으로 바로 부른다.
 * ------------------------------------------------------------------ */

/* 컨텍스트 경로. war 이름이 waterbill 이라 이 값이다.
   운영 서버는 ROOT 로 배포해서 배포할 때마다 이 값을 손으로 고친다. */
var CTX = "/waterbill";

/* 행정정보 주소 검색 팝업. 업무망 안 주소다.
   개발망은 10.10.30.55, 운영망은 10.20.30.55 라 배포할 때마다 고친다. */
var ADDR_POPUP_URL = "http://10.10.30.55:8080/juso/popup.do";

/* 달력이 값을 넣을 입력칸 이름. 화면에 달력이 하나만 열린다고 보고 전역에 담는다. */
var CAL_TARGET_ID = null;
var CAL_YEAR = 0;
var CAL_MONTH = 0;

/* ── 공통 초기화 ─────────────────────────────────────────────── */

$(document).ready(function () {

    // 달력을 그릴 부분을 문서 끝에 만들어 둔다.
    if ($("#wbCalendar").length === 0) {
        $("body").append('<div id="wbCalendar" class="calendar"></div>');
    }
    $(document).on("click", function (e) {
        if ($(e.target).closest("#wbCalendar").length === 0
                && $(e.target).hasClass("cal-btn") === false) {
            $("#wbCalendar").hide();
        }
    });

    // class="num-input" 인 칸은 숫자만 받는다.
    $(document).on("keyup", ".num-input", function () {
        this.value = this.value.replace(/[^0-9]/g, "");
    });

    // 조회 조건에서 엔터를 치면 조회한다. 검침원이 자꾸 엔터를 쳐서 2014년에 넣었다.
    $(document).on("keypress", "table.search input[type=text]", function (e) {
        if (e.which === 13) {
            e.preventDefault();
            if (typeof fnSearch === "function") {
                fnSearch();
            } else {
                $(this).closest("form").submit();
            }
        }
    });

    // 목록 표에 줄 색을 번갈아 넣는다.
    $("table.grid tbody tr:odd").addClass("odd");

    /* 통신 오류가 나면 로그에만 남기고 화면에는 아무 말도 하지 않는다.
       금융결제원 연계가 느릴 때 오류창이 계속 떠서 2017년에 이렇게 바꿨다.
       화면은 조용한데 실제로는 처리가 안 된 경우가 여기서 묻힌다. */
    $(document).ajaxError(function (event, jqxhr, settings) {
        if (window.console) {
            console.log("[ajax 오류] " + settings.url + " status=" + jqxhr.status);
        }
    });
});

/* ── 쪽 이동 ─────────────────────────────────────────────────── */

/* 목록 화면의 쪽 이동. 화면마다 id="searchForm" 인 폼과
   name="page" 인 감춘 입력칸이 있어야 한다. */
function goPage(page) {
    var form = document.getElementById("searchForm");
    if (form === null) {
        alert("조회 폼이 없습니다.");
        return;
    }
    form.page.value = page;
    form.submit();
}

function goList(url) {
    location.href = CTX + url;
}

/* ── 숫자 ────────────────────────────────────────────────────── */

/* 1234567 → 1,234,567 */
function comma(value) {
    if (value === null || value === undefined || value === "") {
        return "";
    }
    var text = String(value);
    var minus = "";
    if (text.charAt(0) === "-") {
        minus = "-";
        text = text.substring(1);
    }
    var dot = "";
    var pos = text.indexOf(".");
    if (pos > -1) {
        dot = text.substring(pos);
        text = text.substring(0, pos);
    }
    var result = "";
    var count = 0;
    for (var i = text.length - 1; i >= 0; i--) {
        result = text.charAt(i) + result;
        count++;
        if (count % 3 === 0 && i > 0) {
            result = "," + result;
        }
    }
    return minus + result + dot;
}

/* 1,234,567 → 1234567 */
function unComma(value) {
    if (value === null || value === undefined) {
        return "";
    }
    return String(value).replace(/,/g, "");
}

/* 화면에 이미 그려진 금액 칸에 쉼표를 넣는다. 목록을 다시 그린 뒤에 부른다. */
function commaAll(selector) {
    $(selector).each(function () {
        $(this).text(comma(unComma($(this).text())));
    });
}

/* ── 입력 검사 ───────────────────────────────────────────────── */

function chkRequired(id, label) {
    var target = $("#" + id);
    if ($.trim(target.val()) === "") {
        alert(label + "은(는) 반드시 입력해야 합니다.");
        target.focus();
        return false;
    }
    return true;
}

function chkNumber(id, label) {
    var value = unComma($.trim($("#" + id).val()));
    if (value === "") {
        return true;
    }
    if (/^[0-9]+$/.test(value) === false) {
        alert(label + "은(는) 숫자만 넣을 수 있습니다.");
        $("#" + id).focus();
        return false;
    }
    return true;
}

/* 부과 연월. 201908 처럼 6글자다. */
function chkYm(id, label) {
    var value = $.trim($("#" + id).val());
    if (value === "") {
        return true;
    }
    if (/^[0-9]{6}$/.test(value) === false) {
        alert(label + "은(는) 201908 형식으로 넣어야 합니다.");
        $("#" + id).focus();
        return false;
    }
    var month = parseInt(value.substring(4, 6), 10);
    if (month < 1 || month > 12) {
        alert(label + "의 월 값이 맞지 않습니다.");
        $("#" + id).focus();
        return false;
    }
    return true;
}

/* 날짜. 2019-08-25 형식이다. */
function chkDate(id, label) {
    var value = $.trim($("#" + id).val());
    if (value === "") {
        return true;
    }
    if (/^[0-9]{4}-[0-9]{2}-[0-9]{2}$/.test(value) === false) {
        alert(label + "은(는) 2019-08-25 형식으로 넣어야 합니다.");
        $("#" + id).focus();
        return false;
    }
    return true;
}

/* 수용가 번호는 12글자다. 예전 번호가 10글자라 짧은 것도 받는다. */
function chkCustNo(id) {
    var value = $.trim($("#" + id).val());
    if (value === "") {
        return true;
    }
    if (/^[0-9]{10,12}$/.test(value) === false) {
        alert("수용가 번호는 숫자 10~12글자입니다.");
        $("#" + id).focus();
        return false;
    }
    return true;
}

function confirmSubmit(formId, message) {
    if (confirm(message) === false) {
        return false;
    }
    document.getElementById(formId).submit();
    return true;
}

/* ── 달력 ────────────────────────────────────────────────────── */

/* 입력칸 옆 단추에서 부른다. onclick="openCalendar('readDt')" */
function openCalendar(inputId) {
    CAL_TARGET_ID = inputId;

    var base = new Date();
    var value = $.trim($("#" + inputId).val());
    if (/^[0-9]{4}-[0-9]{2}-[0-9]{2}$/.test(value)) {
        base = new Date(parseInt(value.substring(0, 4), 10),
                        parseInt(value.substring(5, 7), 10) - 1, 1);
    }
    drawCalendar(base.getFullYear(), base.getMonth() + 1);

    var offset = $("#" + inputId).offset();
    $("#wbCalendar").css({ top: offset.top + 22, left: offset.left }).show();
}

function moveCalendar(gap) {
    var year = CAL_YEAR;
    var month = CAL_MONTH + gap;
    if (month < 1) { year = year - 1; month = 12; }
    if (month > 12) { year = year + 1; month = 1; }
    drawCalendar(year, month);
}

function drawCalendar(year, month) {
    CAL_YEAR = year;
    CAL_MONTH = month;

    var first = new Date(year, month - 1, 1);
    var last = new Date(year, month, 0);
    var today = new Date();
    var names = ["일", "월", "화", "수", "목", "금", "토"];

    var html = '<div class="cal-head">'
             + '<a href="javascript:moveCalendar(-1);">◀</a> '
             + year + "년 " + month + "월"
             + ' <a href="javascript:moveCalendar(1);">▶</a>'
             + "</div><table><tr>";
    for (var n = 0; n < 7; n++) {
        var headClass = (n === 0) ? "sun" : (n === 6 ? "sat" : "");
        html += '<th class="' + headClass + '">' + names[n] + "</th>";
    }
    html += "</tr><tr>";

    for (var blank = 0; blank < first.getDay(); blank++) {
        html += '<td class="blank"></td>';
    }
    var week = first.getDay();
    for (var day = 1; day <= last.getDate(); day++) {
        var cellClass = (week === 0) ? "sun" : (week === 6 ? "sat" : "");
        if (year === today.getFullYear() && month === today.getMonth() + 1
                && day === today.getDate()) {
            cellClass = cellClass + " today";
        }
        html += '<td class="' + cellClass + '" onclick="pickDate(' + year + ','
              + month + "," + day + ');">' + day + "</td>";
        week++;
        if (week === 7 && day < last.getDate()) {
            html += "</tr><tr>";
            week = 0;
        }
    }
    while (week > 0 && week < 7) {
        html += '<td class="blank"></td>';
        week++;
    }
    html += "</tr></table>";

    $("#wbCalendar").html(html);
}

function pickDate(year, month, day) {
    var text = year + "-" + fillZero(month, 2) + "-" + fillZero(day, 2);
    $("#" + CAL_TARGET_ID).val(text);
    $("#wbCalendar").hide();

    // 날짜를 고른 뒤 화면에서 따로 할 일이 있으면 이 함수를 만들어 둔다.
    if (typeof afterPickDate === "function") {
        afterPickDate(CAL_TARGET_ID, text);
    }
}

function fillZero(value, size) {
    var text = String(value);
    while (text.length < size) {
        text = "0" + text;
    }
    return text;
}

/* ── 팝업 ────────────────────────────────────────────────────── */

/* 행정정보 주소 검색. 넘어온 주소는 화면의 입력칸에 담긴다. */
function openAddrPopup(addrId, detailId) {
    var url = ADDR_POPUP_URL + "?addrId=" + addrId + "&detailId=" + detailId;
    window.open(url, "addrPopup",
        "width=570,height=460,scrollbars=yes,resizable=no");
}

/* 수용가 찾기. 부과·수납 화면에서 함께 쓴다. */
function openCustPopup(custNoId, custNmId) {
    var url = CTX + "/cust/popup?custNoId=" + custNoId + "&custNmId=" + custNmId;
    window.open(url, "custPopup",
        "width=680,height=520,scrollbars=yes,resizable=no");
}

/* 첨부 파일 내려받기. 검침 사진과 감면 증빙, 고지서 PDF 가 같은 길로 나온다. */
function downloadAttach(fileSeq) {
    location.href = CTX + "/common/attach/download?fileSeq=" + fileSeq;
}

/* ── 요금 미리 보기 ──────────────────────────────────────────── */

/* 검침값을 넣으면 화면에서 요금을 먼저 보여 준다. 확정 금액은 서버가 계산한 값이다.
   서버의 산정 계산을 그대로 옮겨 적은 것이고 단가는 2019년 가정용 값이다.
   단가가 바뀌면 서버와 이 함수를 함께 고쳐야 하는데 2020년 조정 때 이 함수를
   빠뜨려서 미리 보기 금액과 고지 금액이 달랐다. 16장에서 요금 산정을 분리할 때
   같은 검침값으로 2개의 결과를 대조한다. */
function previewFee(useTon) {
    var ton = parseInt(unComma(useTon), 10);
    if (isNaN(ton) || ton < 0) {
        return 0;
    }

    var baseFee = 1080;          // 기본료
    var waterFee = 0;

    if (ton <= 20) {
        waterFee = ton * 470;
    } else if (ton <= 30) {
        waterFee = 20 * 470 + (ton - 20) * 800;
    } else {
        waterFee = 20 * 470 + 10 * 800 + (ton - 30) * 1090;
    }

    var sewerFee = Math.floor(waterFee * 0.4);   // 하수도 요율 40퍼센트
    var fundFee = ton * 170;                     // 물이용부담금

    var total = baseFee + waterFee + sewerFee + fundFee;
    return Math.floor(total / 10) * 10;          // 10원 아래는 버린다
}

/* 검침 입력 화면에서 부른다. */
function showPreviewFee(tonId, viewId) {
    var amount = previewFee($("#" + tonId).val());
    $("#" + viewId).text(comma(amount) + " 원");
}
