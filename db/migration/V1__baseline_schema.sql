-- 상수도 요금관리 시스템 스키마
--
-- 원래 오라클 11g 로 만들었다. 노트북 실습을 위해 PostgreSQL 16 으로 옮겼고,
-- 옮기면서 바뀐 부분은 주석에 원래 문장을 남겼다. 1장에서 그 차이를 다룬다.
--
-- 테이블 28개다. 그중 tb_cust · tb_code · tb_bill · tb_user 4개가 나머지 거의 전부와
-- 조인된다. 13장에서 경계를 그을 때 이 4개가 문제가 된다.

-- ── 기준정보 ────────────────────────────────────────────────────

-- 급수구역. 검침원이 도는 단위다.
CREATE TABLE tb_area (
    area_cd      VARCHAR(6)   NOT NULL,
    area_nm      VARCHAR(60)  NOT NULL,
    reader_id    VARCHAR(20),
    read_day     SMALLINT     NOT NULL,   -- 매월 검침하는 날
    use_yn       CHAR(1)      DEFAULT 'Y' NOT NULL,
    CONSTRAINT pk_area PRIMARY KEY (area_cd)
);
COMMENT ON TABLE tb_area IS '급수구역';

-- 수용가. 개인정보가 들어 있다. 성명·주소·연락처·계좌.
CREATE TABLE tb_cust (
    cust_no      VARCHAR(12)  NOT NULL,
    cust_nm      VARCHAR(60)  NOT NULL,
    area_cd      VARCHAR(6)   NOT NULL,
    addr         VARCHAR(200) NOT NULL,
    addr_detail  VARCHAR(100),
    tel_no       VARCHAR(20),
    mobile_no    VARCHAR(20),
    use_type_cd  VARCHAR(4)   NOT NULL,
    family_cnt   SMALLINT     DEFAULT 1 NOT NULL,
    bank_cd      VARCHAR(3),
    account_no   VARCHAR(30),               -- 자동이체 계좌. 암호화하지 않았다
    open_dt      DATE         NOT NULL,
    close_dt     DATE,
    use_yn       CHAR(1)      DEFAULT 'Y' NOT NULL,
    reg_dt       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,  -- 오라클: SYSDATE
    upd_dt       TIMESTAMP,
    CONSTRAINT pk_cust PRIMARY KEY (cust_no)
);
COMMENT ON TABLE tb_cust IS '수용가';
CREATE INDEX ix_cust_area ON tb_cust (area_cd);
CREATE INDEX ix_cust_nm ON tb_cust (cust_nm);

CREATE TABLE tb_use_type (
    use_type_cd  VARCHAR(4)   NOT NULL,
    use_type_nm  VARCHAR(40)  NOT NULL,
    sort_no      SMALLINT     NOT NULL,
    CONSTRAINT pk_use_type PRIMARY KEY (use_type_cd)
);
COMMENT ON TABLE tb_use_type IS '용도 (가정용·일반용·영업용·욕탕용)';

CREATE TABLE tb_meter (
    meter_no     VARCHAR(16)  NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    caliber      SMALLINT     NOT NULL,   -- 구경 (밀리미터)
    install_dt   DATE         NOT NULL,
    remove_dt    DATE,
    last_idx     NUMERIC(10)  DEFAULT 0 NOT NULL,  -- 마지막 지침
    use_yn       CHAR(1)      DEFAULT 'Y' NOT NULL,
    CONSTRAINT pk_meter PRIMARY KEY (meter_no)
);
COMMENT ON TABLE tb_meter IS '계량기';
CREATE INDEX ix_meter_cust ON tb_meter (cust_no);

CREATE TABLE tb_meter_hist (
    hist_seq     BIGSERIAL    NOT NULL,   -- 오라클: SEQ_METER_HIST.NEXTVAL
    meter_no     VARCHAR(16)  NOT NULL,
    old_meter_no VARCHAR(16),
    change_dt    DATE         NOT NULL,
    old_idx      NUMERIC(10)  NOT NULL,
    new_idx      NUMERIC(10)  NOT NULL,
    reason_cd    VARCHAR(4)   NOT NULL,
    reg_id       VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_meter_hist PRIMARY KEY (hist_seq)
);
COMMENT ON TABLE tb_meter_hist IS '계량기 교체 이력';

-- 단가표. 연월마다 새 행이 생긴다. 요금 산정은 부과 연월의 단가를 쓴다.
CREATE TABLE tb_tariff (
    tariff_ym    VARCHAR(6)   NOT NULL,
    use_type_cd  VARCHAR(4)   NOT NULL,
    base_fee     NUMERIC(10)  NOT NULL,   -- 기본료
    sewer_rate   NUMERIC(6,3) NOT NULL,   -- 하수도 요율
    water_fund   NUMERIC(10)  NOT NULL,   -- 물이용부담금 단가
    CONSTRAINT pk_tariff PRIMARY KEY (tariff_ym, use_type_cd)
);
COMMENT ON TABLE tb_tariff IS '단가표';

CREATE TABLE tb_tariff_step (
    tariff_ym    VARCHAR(6)   NOT NULL,
    use_type_cd  VARCHAR(4)   NOT NULL,
    step_no      SMALLINT     NOT NULL,
    from_ton     NUMERIC(8)   NOT NULL,
    to_ton       NUMERIC(8),              -- 마지막 구간은 NULL (상한 없음)
    unit_price   NUMERIC(10)  NOT NULL,
    CONSTRAINT pk_tariff_step PRIMARY KEY (tariff_ym, use_type_cd, step_no)
);
COMMENT ON TABLE tb_tariff_step IS '누진 구간별 단가';

CREATE TABLE tb_discount (
    cust_no      VARCHAR(12)  NOT NULL,
    discount_cd  VARCHAR(4)   NOT NULL,
    from_ym      VARCHAR(6)   NOT NULL,
    to_ym        VARCHAR(6),
    rate         NUMERIC(5,2) NOT NULL,   -- 감면율 (퍼센트)
    proof_file   VARCHAR(300),            -- 증빙 파일 경로
    reg_dt       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT pk_discount PRIMARY KEY (cust_no, discount_cd, from_ym)
);
COMMENT ON TABLE tb_discount IS '감면 대상 (다자녀·기초수급 등)';

-- ── 검침 ────────────────────────────────────────────────────────

CREATE TABLE tb_reading_plan (
    plan_ym      VARCHAR(6)   NOT NULL,
    area_cd      VARCHAR(6)   NOT NULL,
    plan_dt      DATE         NOT NULL,
    reader_id    VARCHAR(20)  NOT NULL,
    target_cnt   INTEGER      DEFAULT 0 NOT NULL,
    done_cnt     INTEGER      DEFAULT 0 NOT NULL,
    close_yn     CHAR(1)      DEFAULT 'N' NOT NULL,   -- 검침 마감 여부
    close_dt     TIMESTAMP,
    CONSTRAINT pk_reading_plan PRIMARY KEY (plan_ym, area_cd)
);
COMMENT ON TABLE tb_reading_plan IS '검침 계획과 마감';

CREATE TABLE tb_reading (
    read_ym      VARCHAR(6)   NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    meter_no     VARCHAR(16)  NOT NULL,
    read_dt      DATE         NOT NULL,
    prev_idx     NUMERIC(10)  NOT NULL,
    curr_idx     NUMERIC(10)  NOT NULL,
    use_ton      NUMERIC(10)  NOT NULL,   -- curr_idx - prev_idx
    read_type_cd VARCHAR(4)   NOT NULL,   -- 정상·추정·불능
    reader_id    VARCHAR(20)  NOT NULL,
    reg_dt       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT pk_reading PRIMARY KEY (read_ym, cust_no)
);
COMMENT ON TABLE tb_reading IS '검침 실적';
CREATE INDEX ix_reading_meter ON tb_reading (meter_no);

CREATE TABLE tb_reading_photo (
    photo_seq    BIGSERIAL    NOT NULL,
    read_ym      VARCHAR(6)   NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    file_path    VARCHAR(300) NOT NULL,   -- /data/attach 아래. 서버 로컬 디스크다
    file_size    INTEGER      NOT NULL,
    reg_dt       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT pk_reading_photo PRIMARY KEY (photo_seq)
);
COMMENT ON TABLE tb_reading_photo IS '검침 사진. 대문과 번지가 찍힌다';

CREATE TABLE tb_reading_error (
    read_ym      VARCHAR(6)   NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    error_cd     VARCHAR(4)   NOT NULL,   -- 누수 의심·역주행·급증·급감
    prev_avg     NUMERIC(10),
    curr_ton     NUMERIC(10),
    confirm_yn   CHAR(1)      DEFAULT 'N' NOT NULL,
    confirm_id   VARCHAR(20),
    CONSTRAINT pk_reading_error PRIMARY KEY (read_ym, cust_no, error_cd)
);
COMMENT ON TABLE tb_reading_error IS '이상 검침';

-- ── 부과 ────────────────────────────────────────────────────────

CREATE TABLE tb_bill (
    bill_ym      VARCHAR(6)   NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    use_ton      NUMERIC(10)  NOT NULL,
    water_fee    NUMERIC(12)  NOT NULL,   -- 상수도료
    sewer_fee    NUMERIC(12)  NOT NULL,   -- 하수도료
    fund_fee     NUMERIC(12)  NOT NULL,   -- 물이용부담금
    discount_amt NUMERIC(12)  DEFAULT 0 NOT NULL,
    total_amt    NUMERIC(12)  NOT NULL,
    due_dt       DATE         NOT NULL,   -- 납부 마감일
    pay_stat_cd  VARCHAR(4)   DEFAULT '10' NOT NULL,  -- 10 미납 · 20 수납 · 30 취소
    calc_dt      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT pk_bill PRIMARY KEY (bill_ym, cust_no)
);
COMMENT ON TABLE tb_bill IS '고지 (부과)';
CREATE INDEX ix_bill_stat ON tb_bill (pay_stat_cd, due_dt);

CREATE TABLE tb_bill_detail (
    bill_ym      VARCHAR(6)   NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    item_cd      VARCHAR(4)   NOT NULL,   -- 기본료·사용료·하수도료·물이용부담금
    amt          NUMERIC(12)  NOT NULL,
    CONSTRAINT pk_bill_detail PRIMARY KEY (bill_ym, cust_no, item_cd)
);
COMMENT ON TABLE tb_bill_detail IS '고지 상세';

CREATE TABLE tb_bill_step (
    bill_ym      VARCHAR(6)   NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    step_no      SMALLINT     NOT NULL,
    step_ton     NUMERIC(8)   NOT NULL,
    unit_price   NUMERIC(10)  NOT NULL,
    step_amt     NUMERIC(12)  NOT NULL,
    CONSTRAINT pk_bill_step PRIMARY KEY (bill_ym, cust_no, step_no)
);
COMMENT ON TABLE tb_bill_step IS '누진 구간별 산정 내역. 16장 옛것과 새것 대조에 쓴다';

CREATE TABLE tb_bill_adjust (
    adjust_seq   BIGSERIAL    NOT NULL,
    bill_ym      VARCHAR(6)   NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    adjust_cd    VARCHAR(4)   NOT NULL,   -- 감액·증액·소급
    adjust_amt   NUMERIC(12)  NOT NULL,
    reason       VARCHAR(300),
    reg_id       VARCHAR(20)  NOT NULL,
    reg_dt       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT pk_bill_adjust PRIMARY KEY (adjust_seq)
);
COMMENT ON TABLE tb_bill_adjust IS '요금 조정';

CREATE TABLE tb_bill_notice (
    bill_ym      VARCHAR(6)   NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    pdf_path     VARCHAR(300),            -- 고지서 PDF. /data/attach 아래
    sign_value   VARCHAR(500),            -- 전자서명 값. JNI 모듈이 만든다
    send_type_cd VARCHAR(4)   NOT NULL,   -- 우편·문자·이메일
    send_dt      TIMESTAMP,
    send_stat_cd VARCHAR(4)   DEFAULT '10' NOT NULL,
    CONSTRAINT pk_bill_notice PRIMARY KEY (bill_ym, cust_no)
);
COMMENT ON TABLE tb_bill_notice IS '고지서 발송';

-- ── 수납 ────────────────────────────────────────────────────────

CREATE TABLE tb_payment (
    pay_seq      BIGSERIAL    NOT NULL,
    bill_ym      VARCHAR(6)   NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    pay_dt       DATE         NOT NULL,
    pay_amt      NUMERIC(12)  NOT NULL,
    pay_way_cd   VARCHAR(4)   NOT NULL,   -- 자동이체·가상계좌·카드·창구
    kftc_seq     VARCHAR(30),             -- 금융결제원 거래번호
    cancel_yn    CHAR(1)      DEFAULT 'N' NOT NULL,
    reg_dt       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT pk_payment PRIMARY KEY (pay_seq)
);
COMMENT ON TABLE tb_payment IS '수납';
CREATE INDEX ix_payment_bill ON tb_payment (bill_ym, cust_no);

CREATE TABLE tb_payment_cancel (
    cancel_seq   BIGSERIAL    NOT NULL,
    pay_seq      BIGINT       NOT NULL,
    cancel_dt    DATE         NOT NULL,
    cancel_amt   NUMERIC(12)  NOT NULL,
    reason_cd    VARCHAR(4)   NOT NULL,
    reg_id       VARCHAR(20)  NOT NULL,
    reg_dt       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT pk_payment_cancel PRIMARY KEY (cancel_seq)
);
COMMENT ON TABLE tb_payment_cancel IS '수납 취소. 19장 보상 처리의 무대다';

CREATE TABLE tb_auto_debit (
    cust_no      VARCHAR(12)  NOT NULL,
    bank_cd      VARCHAR(3)   NOT NULL,
    account_no   VARCHAR(30)  NOT NULL,
    holder_nm    VARCHAR(60)  NOT NULL,
    apply_dt     DATE         NOT NULL,
    cancel_dt    DATE,
    use_yn       CHAR(1)      DEFAULT 'Y' NOT NULL,
    CONSTRAINT pk_auto_debit PRIMARY KEY (cust_no)
);
COMMENT ON TABLE tb_auto_debit IS '자동이체 신청';

CREATE TABLE tb_auto_debit_req (
    req_seq      BIGSERIAL    NOT NULL,
    bill_ym      VARCHAR(6)   NOT NULL,
    req_dt       DATE         NOT NULL,
    req_cnt      INTEGER      NOT NULL,
    req_amt      NUMERIC(14)  NOT NULL,
    file_path    VARCHAR(300),
    send_yn      CHAR(1)      DEFAULT 'N' NOT NULL,
    CONSTRAINT pk_auto_debit_req PRIMARY KEY (req_seq)
);
COMMENT ON TABLE tb_auto_debit_req IS '자동이체 청구 파일';

CREATE TABLE tb_auto_debit_res (
    req_seq      BIGINT       NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    res_cd       VARCHAR(4)   NOT NULL,   -- 정상·잔액부족·계좌오류
    res_amt      NUMERIC(12)  NOT NULL,
    res_dt       DATE         NOT NULL,
    CONSTRAINT pk_auto_debit_res PRIMARY KEY (req_seq, cust_no)
);
COMMENT ON TABLE tb_auto_debit_res IS '자동이체 결과';

-- ── 미납 ────────────────────────────────────────────────────────

CREATE TABLE tb_arrear (
    bill_ym      VARCHAR(6)   NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    arrear_amt   NUMERIC(12)  NOT NULL,
    interest_amt NUMERIC(12)  DEFAULT 0 NOT NULL,
    over_month   SMALLINT     NOT NULL,   -- 몇 달 밀렸나
    stat_cd      VARCHAR(4)   DEFAULT '10' NOT NULL,
    upd_dt       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT pk_arrear PRIMARY KEY (bill_ym, cust_no)
);
COMMENT ON TABLE tb_arrear IS '미납';

CREATE TABLE tb_arrear_interest (
    bill_ym      VARCHAR(6)   NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    calc_ym      VARCHAR(6)   NOT NULL,
    base_amt     NUMERIC(12)  NOT NULL,
    rate         NUMERIC(5,3) NOT NULL,
    interest_amt NUMERIC(12)  NOT NULL,
    CONSTRAINT pk_arrear_interest PRIMARY KEY (bill_ym, cust_no, calc_ym)
);
COMMENT ON TABLE tb_arrear_interest IS '미납 가산금';

CREATE TABLE tb_arrear_notice (
    notice_seq   BIGSERIAL    NOT NULL,
    cust_no      VARCHAR(12)  NOT NULL,
    notice_dt    DATE         NOT NULL,
    notice_cd    VARCHAR(4)   NOT NULL,   -- 1차 독촉·2차 독촉·단수 예고
    total_amt    NUMERIC(12)  NOT NULL,
    send_yn      CHAR(1)      DEFAULT 'N' NOT NULL,
    CONSTRAINT pk_arrear_notice PRIMARY KEY (notice_seq)
);
COMMENT ON TABLE tb_arrear_notice IS '미납 독촉';

-- ── 공통 ────────────────────────────────────────────────────────

-- 공통코드. 거의 모든 화면이 이걸 조인한다. 13장에서 경계를 그을 때 걸린다.
CREATE TABLE tb_code (
    grp_cd       VARCHAR(8)   NOT NULL,
    cd           VARCHAR(4)   NOT NULL,
    cd_nm        VARCHAR(60)  NOT NULL,
    sort_no      SMALLINT     DEFAULT 1 NOT NULL,
    use_yn       CHAR(1)      DEFAULT 'Y' NOT NULL,
    CONSTRAINT pk_code PRIMARY KEY (grp_cd, cd)
);
COMMENT ON TABLE tb_code IS '공통코드';

CREATE TABLE tb_user (
    user_id      VARCHAR(20)  NOT NULL,
    user_nm      VARCHAR(60)  NOT NULL,
    passwd       VARCHAR(200) NOT NULL,
    dept_cd      VARCHAR(6),
    role_cd      VARCHAR(4)   NOT NULL,   -- 관리자·부과담당·수납담당·검침원
    area_cd      VARCHAR(6),
    use_yn       CHAR(1)      DEFAULT 'Y' NOT NULL,
    last_login   TIMESTAMP,
    CONSTRAINT pk_user PRIMARY KEY (user_id)
);
COMMENT ON TABLE tb_user IS '직원 계정';

CREATE TABLE tb_sms_log (
    sms_seq      BIGSERIAL    NOT NULL,
    cust_no      VARCHAR(12),
    mobile_no    VARCHAR(20)  NOT NULL,
    msg          VARCHAR(500) NOT NULL,
    send_dt      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    result_cd    VARCHAR(4),
    CONSTRAINT pk_sms_log PRIMARY KEY (sms_seq)
);
COMMENT ON TABLE tb_sms_log IS '문자 발송 이력';

-- 배치 실행 이력. 11.5절에서 넣었다.
--
-- 그 전까지 이력은 BatchLogService 안의 맵에 있었다. 프로세스가 하나일 때 만든
-- 방식이라 파드가 2개가 되면 화면을 받은 쪽의 이력만 보였다. 크론잡으로 분리한
-- 뒤에는 배치를 실행한 파드가 끝나면서 사라져 아무 데도 안 남는다.
--
-- (batch_id, target_ym, run_seq) 가 기본 키다. run_seq 는 회차다.
-- 성공으로 끝난 대상은 uk_batch_log_done 에 걸려 다시 실행되지 않는다.
-- 실패로 끝난 대상은 다음 회차를 허용한다.
CREATE TABLE tb_batch_log (
    batch_id     VARCHAR(20)  NOT NULL,   -- READING_CLOSE · BILLING · NOTICE · ARREAR
    target_ym    VARCHAR(6)   NOT NULL,   -- 대상 연월
    run_seq      INTEGER      NOT NULL,   -- 회차. 1부터
    batch_nm     VARCHAR(60)  NOT NULL,
    run_by       VARCHAR(20)  NOT NULL,   -- scheduler · cronjob · 직원 아이디
    run_host     VARCHAR(60),             -- 실행한 파드 이름
    start_dt     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    end_dt       TIMESTAMP,
    result_cd    VARCHAR(4)   DEFAULT 'RUN' NOT NULL,   -- RUN · OK · ERR · SKIP
    proc_cnt     INTEGER      DEFAULT 0 NOT NULL,
    fail_cnt     INTEGER      DEFAULT 0 NOT NULL,
    message      VARCHAR(500),
    CONSTRAINT pk_batch_log PRIMARY KEY (batch_id, target_ym, run_seq)
);
COMMENT ON TABLE tb_batch_log IS '배치 실행 이력';

-- 같은 대상을 두 번 성공시키지 않는다. 실행 주체가 무엇이어도 데이터베이스가 막는다.
CREATE UNIQUE INDEX uk_batch_log_done
    ON tb_batch_log (batch_id, target_ym)
 WHERE result_cd IN ('RUN', 'OK');

-- ─────────────────────────────────────────────────────────────
-- 발신 보관함. 19.3절에서 넣었다.
--
-- 업무 데이터를 고치는 트랜잭션 안에서 이 표에도 한 행을 넣는다. 두 행이 같이
-- 커밋되거나 같이 되돌아간다. 브로커로 내보내는 일은 뒤에 오는 전송 프로세스가
-- 맡는다. 커밋과 발행 사이의 틈이 여기서 없어진다.
-- ─────────────────────────────────────────────────────────────
CREATE TABLE tb_outbox (
    event_id     VARCHAR(36)  NOT NULL,   -- 받는 쪽 중복 방지 키. 재시도해도 같은 값
    occurred_dt  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    event_type   VARCHAR(30)  NOT NULL,   -- PAYMENT_DONE · PAYMENT_CANCELED
    biz_key      VARCHAR(30)  NOT NULL,   -- 고지연월-수용가번호. 파티션 키로도 쓴다
    payload      VARCHAR(2000) NOT NULL,  -- 금액·수납 방법·처리자
    sent_dt      TIMESTAMP,               -- 비어 있으면 아직 안 보냈다
    try_cnt      INTEGER      DEFAULT 0 NOT NULL,
    last_error   VARCHAR(500),
    gave_up_dt   TIMESTAMP,               -- 재시도 상한을 넘겨 손 뗀 시각(19.4절)
    req_id       VARCHAR(40),             -- 이 사건을 만든 요청의 식별자(20.3절)
    CONSTRAINT pk_outbox PRIMARY KEY (event_id)
);
COMMENT ON TABLE tb_outbox IS '발신 보관함';

-- 전송 프로세스가 안 보낸 행만 발생 순서로 읽는다.
CREATE INDEX ix_outbox_unsent ON tb_outbox (occurred_dt)
    WHERE sent_dt IS NULL AND gave_up_dt IS NULL;

-- ─────────────────────────────────────────────────────────────
-- 받은 사건. 19.3절에서 넣었다.
--
-- 이 구조가 보장하는 것은 최소 한 번 전달이다. 같은 사건이 두 번 올 수 있으므로
-- 받는 쪽이 걸러야 한다. 처리한 사건 식별자를 여기 남기고, 이미 있으면 버린다.
-- ─────────────────────────────────────────────────────────────
CREATE TABLE tb_event_seen (
    event_id     VARCHAR(36)  NOT NULL,
    seen_dt      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    event_type   VARCHAR(30)  NOT NULL,
    biz_key      VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_event_seen PRIMARY KEY (event_id)
);
COMMENT ON TABLE tb_event_seen IS '받아서 처리한 사건';

-- ─────────────────────────────────────────────────────────────
-- 점검 목록. 19.5절에서 넣었다.
--
-- 점검 배치가 찾은 어긋난 건을 여기 남긴다. 화면은 11장 배치 재실행 화면 옆에 둔다.
-- 감리에서 정합성을 어떻게 보는지 물으면 이 표의 건수와 처리 이력이 답이 된다(13.6절).
-- ─────────────────────────────────────────────────────────────
CREATE TABLE tb_check_item (
    item_seq     BIGSERIAL,
    check_ymd    VARCHAR(8)   NOT NULL,   -- 점검한 날
    check_type   VARCHAR(30)  NOT NULL,   -- 대조 종류
    bill_ym      VARCHAR(6),
    cust_no      VARCHAR(12),
    detail       VARCHAR(500) NOT NULL,   -- 무엇이 어떻게 어긋났나
    fix_kind     VARCHAR(20)  NOT NULL,   -- AUTO 자동 보정 · MANUAL 사람이 확인
    fixed_dt     TIMESTAMP,               -- 비어 있으면 아직 안 고침
    fixed_by     VARCHAR(20),
    reg_dt       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT pk_check_item PRIMARY KEY (item_seq)
);
COMMENT ON TABLE tb_check_item IS '정합성 점검 목록';

CREATE INDEX ix_check_item_ymd ON tb_check_item (check_ymd, check_type);
