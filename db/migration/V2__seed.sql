-- 상수도 요금관리 시스템 시드 데이터
--
-- 01-schema.sql 다음에 그대로 실행한다.
--   psql -h localhost -p 15432 -U waterbill -d waterbill -f 01-schema.sql
--   psql -h localhost -p 15432 -U waterbill -d waterbill -f 02-seed.sql
--
-- 원래 운영 데이터를 뽑아 쓰던 파일이다. 개인정보가 들어 있어 2019년에 한 번 걸렸고,
-- 그 뒤로 이름·주소·연락처를 SQL 안에서 만들어 쓴다. 오라클에서 쓰던
-- CONNECT BY LEVEL 을 PostgreSQL 로 옮기면서 generate_series 로 바꿨다.
--
-- 규모
--   수용가 3,000명 · 계량기 3,000개 · 급수구역 8곳 · 직원 6명
--   검침 24개월(2024년 8월 ~ 2026년 7월) · 고지 24개월
--   수납 90퍼센트 · 미납 10퍼센트 · 감면 대상 120명 · 자동이체 1,400명
--
-- 옮기면서 바뀐 줄 위에는 원래 오라클 문장을 주석으로 남겼다. 1장에서 그 차이를 다룬다.

-- ── 재적재 ──────────────────────────────────────────────────────
-- 다시 넣을 때 쓰던 것이다. 스키마를 새로 만든 직후라면 아무 일도 하지 않는다.
-- 오라클: TRUNCATE TABLE tb_xxx DROP STORAGE;  (오라클에는 RESTART IDENTITY 가 없다)

TRUNCATE TABLE
    tb_sms_log, tb_arrear_notice, tb_arrear_interest, tb_arrear,
    tb_auto_debit_res, tb_auto_debit_req, tb_auto_debit,
    tb_payment_cancel, tb_payment,
    tb_bill_notice, tb_bill_adjust, tb_bill_step, tb_bill_detail, tb_bill,
    tb_reading_error, tb_reading_photo, tb_reading, tb_reading_plan,
    tb_discount, tb_tariff_step, tb_tariff,
    tb_meter_hist, tb_meter, tb_use_type, tb_cust, tb_area,
    tb_user, tb_code
RESTART IDENTITY;


-- ── 공통코드 ────────────────────────────────────────────────────
-- 화면의 선택 목록은 전부 여기서 읽는다. 조회한 코드는 CodeService 의 프로세스 안 맵에
-- 담기므로, 이 표를 고친 뒤에는 서버를 다시 실행해야 화면에 반영된다.

INSERT INTO tb_code (grp_cd, cd, cd_nm, sort_no, use_yn) VALUES
-- 용도
('USETYPE',  '10', '가정용',            1, 'Y'),
('USETYPE',  '20', '일반용',            2, 'Y'),
('USETYPE',  '30', '영업용',            3, 'Y'),
('USETYPE',  '40', '욕탕용',            4, 'Y'),
-- 검침구분
('READTYPE', '10', '정상',              1, 'Y'),
('READTYPE', '20', '추정',              2, 'Y'),
('READTYPE', '30', '불능',              3, 'Y'),
-- 이상검침
('READERR',  '10', '누수 의심',         1, 'Y'),
('READERR',  '20', '역주행',            2, 'Y'),
('READERR',  '30', '급증',              3, 'Y'),
('READERR',  '40', '급감',              4, 'Y'),
-- 고지 항목
('BILLITEM', '10', '기본료',            1, 'Y'),
('BILLITEM', '20', '사용료',            2, 'Y'),
('BILLITEM', '30', '하수도료',          3, 'Y'),
('BILLITEM', '40', '물이용부담금',      4, 'Y'),
-- 수납상태
('PAYSTAT',  '10', '미납',              1, 'Y'),
('PAYSTAT',  '20', '수납',              2, 'Y'),
('PAYSTAT',  '30', '취소',              3, 'Y'),
-- 수납방법
('PAYWAY',   '10', '자동이체',          1, 'Y'),
('PAYWAY',   '20', '가상계좌',          2, 'Y'),
('PAYWAY',   '30', '카드',              3, 'Y'),
('PAYWAY',   '40', '창구',              4, 'Y'),
-- 수납 취소 사유
('PAYCANC',  '10', '이중 납부',         1, 'Y'),
('PAYCANC',  '20', '착오 납부',         2, 'Y'),
('PAYCANC',  '30', '금액 오류',         3, 'Y'),
('PAYCANC',  '40', '연계 오류',         4, 'Y'),
-- 요금 조정
('ADJUST',   '10', '감액',              1, 'Y'),
('ADJUST',   '20', '증액',              2, 'Y'),
('ADJUST',   '30', '소급',              3, 'Y'),
-- 감면구분
('DISCOUNT', '10', '다자녀',            1, 'Y'),
('DISCOUNT', '20', '기초생활수급',      2, 'Y'),
('DISCOUNT', '30', '차상위계층',        3, 'Y'),
('DISCOUNT', '40', '국가유공자',        4, 'Y'),
('DISCOUNT', '50', '사회복지시설',      5, 'Y'),
-- 미납상태
('ARREAR',   '10', '미납',              1, 'Y'),
('ARREAR',   '20', '분납',              2, 'Y'),
('ARREAR',   '30', '결손',              3, 'Y'),
('ARREAR',   '40', '완납',              4, 'Y'),
-- 독촉구분
('NOTICE',   '10', '1차 독촉',          1, 'Y'),
('NOTICE',   '20', '2차 독촉',          2, 'Y'),
('NOTICE',   '30', '단수 예고',         3, 'Y'),
-- 발송구분
('SENDTYPE', '10', '우편',              1, 'Y'),
('SENDTYPE', '20', '문자',              2, 'Y'),
('SENDTYPE', '30', '이메일',            3, 'Y'),
-- 발송상태
('SENDSTAT', '10', '대기',              1, 'Y'),
('SENDSTAT', '20', '발송',              2, 'Y'),
('SENDSTAT', '30', '실패',              3, 'Y'),
-- 자동이체 결과
('DEBITRES', '10', '정상',              1, 'Y'),
('DEBITRES', '20', '잔액부족',          2, 'Y'),
('DEBITRES', '30', '계좌오류',          3, 'Y'),
('DEBITRES', '40', '해지계좌',          4, 'Y'),
-- 문자 발송 결과
('SMSRES',   '10', '성공',              1, 'Y'),
('SMSRES',   '20', '실패',              2, 'Y'),
('SMSRES',   '30', '대기',              3, 'Y'),
-- 계량기 교체 사유
('METERCHG', '10', '노후',              1, 'Y'),
('METERCHG', '20', '고장',              2, 'Y'),
('METERCHG', '30', '동파',              3, 'Y'),
('METERCHG', '40', '구경 변경',         4, 'Y'),
-- 역할
('ROLE',     '10', '관리자',            1, 'Y'),
('ROLE',     '20', '부과담당',          2, 'Y'),
('ROLE',     '30', '수납담당',          3, 'Y'),
('ROLE',     '40', '검침원',            4, 'Y'),
-- 부서
('DEPT',     '10', '수도과',            1, 'Y'),
('DEPT',     '20', '징수과',            2, 'Y'),
('DEPT',     '30', '시설관리과',        3, 'Y'),
-- 은행. 금융결제원 코드 세 자리를 그대로 쓴다
('BANK',     '003', '기업은행',         1, 'Y'),
('BANK',     '004', '국민은행',         2, 'Y'),
('BANK',     '011', '농협은행',         3, 'Y'),
('BANK',     '020', '우리은행',         4, 'Y'),
('BANK',     '081', '하나은행',         5, 'Y'),
('BANK',     '088', '신한은행',         6, 'Y'),
-- 계량기 구경
('CALIBER',  '15', '15밀리미터',        1, 'Y'),
('CALIBER',  '20', '20밀리미터',        2, 'Y'),
('CALIBER',  '25', '25밀리미터',        3, 'Y'),
('CALIBER',  '40', '40밀리미터',        4, 'Y'),
('CALIBER',  '50', '50밀리미터',        5, 'Y'),
-- 예 · 아니오
('YN',       'Y',  '예',                1, 'Y'),
('YN',       'N',  '아니오',            2, 'Y'),
-- 2016년에 없앤 코드다. 지운 적이 없어서 use_yn 만 'N' 으로 남아 있다
('PAYWAY',   '90', '지로(폐지)',        9, 'N');


-- ── 직원 계정 ───────────────────────────────────────────────────
-- 비밀번호는 평문 waterbill1 을 SHA-256 으로 한 번 돌린 값이다.
-- 소금(salt)도 반복도 없다. 2013년에 만든 그대로다. 9장에서 이 이야기를 다룬다.
--   waterbill1 -> a1ca27e2868e07af9eb82f994a86127a60457bdaa376e0f50947fe903574b27c

INSERT INTO tb_user (user_id, user_nm, passwd, dept_cd, role_cd, area_cd, use_yn, last_login) VALUES
('admin',  '시스템관리자', 'a1ca27e2868e07af9eb82f994a86127a60457bdaa376e0f50947fe903574b27c', '10', '10', NULL,  'Y', TIMESTAMP '2026-07-31 09:12:44'),
('kimjh',  '김정훈',       'a1ca27e2868e07af9eb82f994a86127a60457bdaa376e0f50947fe903574b27c', '10', '20', NULL,  'Y', TIMESTAMP '2026-07-31 08:41:02'),
('parksy', '박선영',       'a1ca27e2868e07af9eb82f994a86127a60457bdaa376e0f50947fe903574b27c', '20', '30', NULL,  'Y', TIMESTAMP '2026-07-30 17:55:19'),
('leemj',  '이민재',       'a1ca27e2868e07af9eb82f994a86127a60457bdaa376e0f50947fe903574b27c', '10', '40', 'A01', 'Y', TIMESTAMP '2026-07-22 16:03:37'),
('choidh', '최동현',       'a1ca27e2868e07af9eb82f994a86127a60457bdaa376e0f50947fe903574b27c', '10', '40', 'A04', 'Y', TIMESTAMP '2026-07-21 15:47:08'),
('jungsw', '정수원',       'a1ca27e2868e07af9eb82f994a86127a60457bdaa376e0f50947fe903574b27c', '10', '40', 'A07', 'Y', TIMESTAMP '2026-07-23 14:20:51');


-- ── 급수구역 ────────────────────────────────────────────────────
-- 검침원 세 명이 여덟 구역을 나눠 돈다. read_day 는 매월 검침하는 날이다.

INSERT INTO tb_area (area_cd, area_nm, reader_id, read_day, use_yn) VALUES
('A01', '중앙동', 'leemj',   5, 'Y'),
('A02', '신흥동', 'leemj',   7, 'Y'),
('A03', '대현동', 'leemj',  10, 'Y'),
('A04', '오류동', 'choidh', 12, 'Y'),
('A05', '백석동', 'choidh', 15, 'Y'),
('A06', '송정동', 'choidh', 17, 'Y'),
('A07', '가락동', 'jungsw', 20, 'Y'),
('A08', '학산동', 'jungsw', 22, 'Y');


-- ── 용도 ────────────────────────────────────────────────────────

INSERT INTO tb_use_type (use_type_cd, use_type_nm, sort_no) VALUES
('10', '가정용', 1),
('20', '일반용', 2),
('30', '영업용', 3),
('40', '욕탕용', 4);


-- ── 단가표 ──────────────────────────────────────────────────────
-- 24개월치다. 2024년 11월 고지분부터 조례 개정으로 한 번 올랐다.
-- 그래서 2024년 8월 ~ 10월 석 달이 옛 단가, 2024년 11월 ~ 2026년 7월이 새 단가다.
-- 요금 산정은 부과 연월의 단가를 읽는다. 지난 달 요금을 다시 계산해도 값이 같아야 한다.

-- 옛 단가 (2024년 8월 ~ 10월)
-- 오라클: SELECT ... FROM dual CONNECT BY LEVEL <= 3  (ADD_MONTHS 로 월을 늘렸다)
INSERT INTO tb_tariff (tariff_ym, use_type_cd, base_fee, sewer_rate, water_fund)
SELECT to_char(g.d, 'YYYYMM'), v.use_type_cd, v.base_fee, v.sewer_rate, v.water_fund
  FROM generate_series(DATE '2024-08-01', DATE '2024-10-01', INTERVAL '1 month') AS g(d)
 CROSS JOIN (VALUES
     ('10', 1000, 0.400, 170),
     ('20', 2000, 0.500, 170),
     ('30', 3000, 0.600, 170),
     ('40', 5000, 0.700, 170)
 ) AS v(use_type_cd, base_fee, sewer_rate, water_fund);

-- 새 단가 (2024년 11월 ~ 2026년 7월)
INSERT INTO tb_tariff (tariff_ym, use_type_cd, base_fee, sewer_rate, water_fund)
SELECT to_char(g.d, 'YYYYMM'), v.use_type_cd, v.base_fee, v.sewer_rate, v.water_fund
  FROM generate_series(DATE '2024-11-01', DATE '2026-07-01', INTERVAL '1 month') AS g(d)
 CROSS JOIN (VALUES
     ('10', 1200, 0.450, 180),
     ('20', 2400, 0.550, 180),
     ('30', 3600, 0.650, 180),
     ('40', 6000, 0.750, 180)
 ) AS v(use_type_cd, base_fee, sewer_rate, water_fund);

-- 누진 구간.
-- 가정용만 세 구간이고 나머지는 단일 단가다.
-- from_ton · to_ton 은 고지서에 그대로 찍히는 표기값이라 0~20, 21~30, 31~ 으로 적었다.
-- 계산은 '20톤 초과 30톤 이하' 로 한다. from_ton 이 0 이 아니면 1을 빼고 셈한다.
-- 이 규칙이 요금 계산 코드와 어긋나면 16장 옛것과 새것 대조에서 바로 드러난다.

-- 옛 구간 (2024년 8월 ~ 10월)
INSERT INTO tb_tariff_step (tariff_ym, use_type_cd, step_no, from_ton, to_ton, unit_price)
SELECT to_char(g.d, 'YYYYMM'), v.use_type_cd, v.step_no, v.from_ton, v.to_ton, v.unit_price
  FROM generate_series(DATE '2024-08-01', DATE '2024-10-01', INTERVAL '1 month') AS g(d)
 CROSS JOIN (VALUES
     ('10', 1,  0,   20::numeric,  470),
     ('10', 2, 21,   30::numeric,  690),
     ('10', 3, 31, NULL::numeric, 1010),
     ('20', 1,  0, NULL::numeric,  920),
     ('30', 1,  0, NULL::numeric, 1180),
     ('40', 1,  0, NULL::numeric,  800)
 ) AS v(use_type_cd, step_no, from_ton, to_ton, unit_price);

-- 새 구간 (2024년 11월 ~ 2026년 7월)
INSERT INTO tb_tariff_step (tariff_ym, use_type_cd, step_no, from_ton, to_ton, unit_price)
SELECT to_char(g.d, 'YYYYMM'), v.use_type_cd, v.step_no, v.from_ton, v.to_ton, v.unit_price
  FROM generate_series(DATE '2024-11-01', DATE '2026-07-01', INTERVAL '1 month') AS g(d)
 CROSS JOIN (VALUES
     ('10', 1,  0,   20::numeric,  560),
     ('10', 2, 21,   30::numeric,  820),
     ('10', 3, 31, NULL::numeric, 1210),
     ('20', 1,  0, NULL::numeric, 1090),
     ('30', 1,  0, NULL::numeric, 1400),
     ('40', 1,  0, NULL::numeric,  950)
 ) AS v(use_type_cd, step_no, from_ton, to_ton, unit_price);


-- ── 수용가 3,000명 ──────────────────────────────────────────────
-- 이름·주소·연락처는 배열에서 골라 만든다. 실제 사람의 정보가 아니다.
-- 수용가번호는 구역 두 자리 + 일련번호 여덟 자리다. 2013년에 정한 규칙이라 못 바꾼다.
--
-- 오라클: SELECT LEVEL n FROM dual CONNECT BY LEVEL <= 3000
--         (구버전에서는 SELECT ROWNUM FROM all_objects WHERE ROWNUM <= 3000 을 썼다)

INSERT INTO tb_cust (cust_no, cust_nm, area_cd, addr, addr_detail, tel_no, mobile_no,
                     use_type_cd, family_cnt, bank_cd, account_no,
                     open_dt, close_dt, use_yn, reg_dt, upd_dt)
SELECT
    LPAD((mod(g.n - 1, 8) + 1)::text, 2, '0') || LPAD(g.n::text, 8, '0'),
    -- 이름은 md5 로 흩어 놓는다. g.n 에 그냥 비례시키면 수용가 번호가 일정하게
    -- 건너뛰는 목록에서 끝 글자가 안 바뀌어 사람 이름으로 안 보인다.
    (ARRAY['김','이','박','최','정','강','조','윤','장','임',
           '한','오','서','신','권','황','안','송','류','전'])
      [(('x' || substr(md5(g.n::text), 1, 4))::bit(16)::int % 20) + 1]
      || (ARRAY['민','서','지','현','준','예','도','수','하','유','시','재','성','영','태','은'])
           [(('x' || substr(md5(g.n::text), 5, 4))::bit(16)::int % 16) + 1]
      || (ARRAY['준','영','호','아','우','현','석','희','진','환','규','연','수','미','철','경'])
           [(('x' || substr(md5(g.n::text), 9, 4))::bit(16)::int % 16) + 1],
    a.area_cd,
    -- 오라클에서는 숫자를 그냥 이어 써도 문자로 바뀌었다. PostgreSQL 은 ::text 를 적어야 한다
    -- 오라클: '한빛시 ' || a.area_nm || ' ' || road || ' ' || (MOD(n * 7, 320) + 1)
    '한빛시 ' || a.area_nm || ' ' || substr(a.area_nm, 1, 2)
      || (ARRAY['로','대로','1길','2길','3길','4길','5길','6길','7길','8길'])[mod(g.n, 10) + 1]
      || ' ' || (mod(g.n * 7, 320) + 1)::text,
    CASE WHEN mod(g.n, 5) < 2
         THEN (ARRAY['한빛','푸른','새터','강변'])[mod(g.n, 4) + 1] || '아파트 '
              || (mod(g.n, 15) + 101)::text || '동 '
              || ((mod(g.n, 15) + 1) * 100 + mod(g.n, 8) + 1)::text || '호'
         ELSE NULL END,
    '031-' || LPAD((mod(g.n * 13, 900) + 100)::text, 3, '0')
           || '-' || LPAD((mod(g.n * 77, 9000) + 1000)::text, 4, '0'),
    CASE WHEN mod(g.n, 17) = 0 THEN NULL
         ELSE '010-' || LPAD((mod(g.n * 31, 9000) + 1000)::text, 4, '0')
                     || '-' || LPAD((mod(g.n * 57, 9000) + 1000)::text, 4, '0') END,
    -- 오라클: DECODE 를 여러 번 썼다. 옮기면서 CASE 로 폈다
    CASE WHEN mod(g.n, 50) < 39 THEN '10'
         WHEN mod(g.n, 50) < 45 THEN '20'
         WHEN mod(g.n, 50) < 49 THEN '30'
         ELSE '40' END,
    mod(g.n, 6) + 1,
    -- 자동이체 신청자만 계좌를 갖는다. 계좌번호를 암호화하지 않았다. 9장에서 다룬다
    CASE WHEN mod(g.n, 15) < 7
         THEN (ARRAY['004','011','020','088','081','003'])[mod(g.n, 6) + 1] ELSE NULL END,
    CASE WHEN mod(g.n, 15) < 7
         THEN LPAD((mod(g.n * 7919, 900000) + 100000)::text, 6, '0')
              || '-' || LPAD((mod(g.n * 131, 90) + 10)::text, 2, '0')
              || '-' || LPAD((mod(g.n * 37, 900000) + 100000)::text, 6, '0')
         ELSE NULL END,
    DATE '2013-01-01' + mod(g.n * 211, 4200),
    CASE WHEN mod(g.n, 250) = 7 THEN DATE '2026-05-31' ELSE NULL END,
    CASE WHEN mod(g.n, 250) = 7 THEN 'N' ELSE 'Y' END,
    -- 오라클: SYSDATE
    (DATE '2013-01-01' + mod(g.n * 211, 4200))::timestamp + INTERVAL '9 hour',
    CASE WHEN mod(g.n, 7) = 0 THEN TIMESTAMP '2025-11-14 15:22:00' ELSE NULL END
  FROM generate_series(1, 3000) AS g(n)
  JOIN tb_area a ON a.area_cd = 'A' || LPAD((mod(g.n - 1, 8) + 1)::text, 2, '0');


-- ── 계량기 3,000개 ──────────────────────────────────────────────
-- 수용가 하나에 계량기 하나다. 구경은 용도를 따라간다.

INSERT INTO tb_meter (meter_no, cust_no, caliber, install_dt, remove_dt, last_idx, use_yn)
SELECT 'M' || LPAD(substr(c.cust_no, 3, 8)::int::text, 7, '0'),
       c.cust_no,
       CASE c.use_type_cd
         WHEN '10' THEN CASE WHEN mod(substr(c.cust_no, 3, 8)::int, 3) = 0 THEN 20 ELSE 15 END
         WHEN '20' THEN 25
         WHEN '30' THEN 40
         ELSE 50
       END,
       c.open_dt,
       c.close_dt,
       0,
       c.use_yn
  FROM tb_cust c;

-- 계량기 교체 이력. 17명에 한 명꼴로 한 번 갈았다.
-- 교체 시점은 모두 2024년 5월 이전이다. 검침 24개월 창 안에서 지침이 0으로 돌아가면
-- 사용량이 음수가 되므로, 옛 데이터를 뽑을 때 그 앞 구간만 남겼다.
INSERT INTO tb_meter_hist (meter_no, old_meter_no, change_dt, old_idx, new_idx, reason_cd, reg_id)
SELECT m.meter_no,
       'O' || LPAD(substr(m.cust_no, 3, 8)::int::text, 7, '0'),
       DATE '2014-01-01' + mod(substr(m.cust_no, 3, 8)::int * 29, 3700),
       mod(substr(m.cust_no, 3, 8)::int * 137, 8000) + 500,
       0,
       (ARRAY['10','20','30','40'])[mod(substr(m.cust_no, 3, 8)::int, 4) + 1],
       (ARRAY['leemj','choidh','jungsw'])[mod(substr(m.cust_no, 3, 8)::int, 3) + 1]
  FROM tb_meter m
 WHERE mod(substr(m.cust_no, 3, 8)::int, 17) = 5;


-- ── 감면 대상 120명 ─────────────────────────────────────────────
-- 증빙 파일은 서버 로컬 디스크의 /data/attach 아래에 있다. 3장과 10장에서 걸린다.

INSERT INTO tb_discount (cust_no, discount_cd, from_ym, to_ym, rate, proof_file, reg_dt)
SELECT c.cust_no,
       d.discount_cd,
       to_char(DATE '2023-01-01' + mod(substr(c.cust_no, 3, 8)::int * 7, 900), 'YYYYMM'),
       -- 열일곱 명은 감면 기간이 2026년 3월에 끝났다
       CASE WHEN mod(substr(c.cust_no, 3, 8)::int / 25, 7) = 3 THEN '202603' ELSE NULL END,
       d.rate,
       '/data/attach/discount/'
         || to_char(DATE '2023-01-01' + mod(substr(c.cust_no, 3, 8)::int * 7, 900), 'YYYYMM')
         || '/' || c.cust_no || '.pdf',
       (DATE '2023-01-01' + mod(substr(c.cust_no, 3, 8)::int * 7, 900))::timestamp + INTERVAL '11 hour'
  FROM tb_cust c
 CROSS JOIN LATERAL (
     SELECT (ARRAY['10','20','30','40','50'])[mod(substr(c.cust_no, 3, 8)::int / 25, 5) + 1] AS discount_cd,
            (ARRAY[30.00, 50.00, 40.00, 35.00, 25.00])[mod(substr(c.cust_no, 3, 8)::int / 25, 5) + 1] AS rate
 ) d
 WHERE mod(substr(c.cust_no, 3, 8)::int, 25) = 3;


-- ── 자동이체 신청 1,400명 ───────────────────────────────────────
-- 57명은 뒤에 해지했다. use_yn 이 'N' 이면 청구 대상에서 빠진다.

INSERT INTO tb_auto_debit (cust_no, bank_cd, account_no, holder_nm, apply_dt, cancel_dt, use_yn)
SELECT c.cust_no, c.bank_cd, c.account_no, c.cust_nm,
       DATE '2014-03-01' + mod(substr(c.cust_no, 3, 8)::int * 173, 4000),
       CASE WHEN mod(substr(c.cust_no, 3, 8)::int, 35) = 11 THEN DATE '2025-09-30' ELSE NULL END,
       CASE WHEN mod(substr(c.cust_no, 3, 8)::int, 35) = 11 THEN 'N' ELSE 'Y' END
  FROM tb_cust c
 WHERE c.bank_cd IS NOT NULL;


-- ── 검침 계획 ───────────────────────────────────────────────────
-- 구역마다 달마다 한 행이다. 24개월 × 8구역 = 192행.

INSERT INTO tb_reading_plan (plan_ym, area_cd, plan_dt, reader_id, target_cnt, done_cnt, close_yn, close_dt)
SELECT to_char(g.d, 'YYYYMM'),
       a.area_cd,
       g.d::date + (a.read_day - 1),
       a.reader_id,
       (SELECT COUNT(*) FROM tb_cust c WHERE c.area_cd = a.area_cd),
       0,
       'N',
       NULL
  FROM generate_series(DATE '2024-08-01', DATE '2026-07-01', INTERVAL '1 month') AS g(d)
 CROSS JOIN tb_area a;


-- ── 검침 실적 24개월 ────────────────────────────────────────────
-- 사용량은 용도와 가구원 수로 잡고, 수용가번호와 월로 흔든다. 같은 파일을 다시 넣어도
-- 값이 같아야 하므로 random() 을 쓰지 않는다.
-- 지침(prev_idx · curr_idx)은 사용량을 누적해서 만든다.
-- 해지한 수용가는 해지월까지만 검침한다.

INSERT INTO tb_reading (read_ym, cust_no, meter_no, read_dt, prev_idx, curr_idx, use_ton,
                        read_type_cd, reader_id, reg_dt)
WITH ym AS (
    SELECT to_char(g.d, 'YYYYMM') AS ym,
           g.d::date AS ym_dt,
           (row_number() OVER (ORDER BY g.d))::int AS midx
      FROM generate_series(DATE '2024-08-01', DATE '2026-07-01', INTERVAL '1 month') AS g(d)
),
base AS (
    SELECT y.ym,
           y.ym_dt,
           y.midx,
           c.cust_no,
           substr(c.cust_no, 3, 8)::int AS n,
           c.use_type_cd,
           c.family_cnt,
           m.meter_no,
           a.read_day,
           a.reader_id
      FROM tb_cust c
      JOIN tb_meter m ON m.cust_no = c.cust_no
      JOIN tb_area  a ON a.area_cd = c.area_cd
     CROSS JOIN ym y
     -- 오라클: WHERE NVL(TO_CHAR(c.close_dt,'YYYYMM'), '999912') >= y.ym
     WHERE COALESCE(to_char(c.close_dt, 'YYYYMM'), '999912') >= y.ym
),
ton AS (
    SELECT b.*,
           mod(b.n * 977, 4000) + 1000 AS start_idx,
           CASE b.use_type_cd
             WHEN '10' THEN  4 + b.family_cnt * 3 + mod(b.n * 7919 + b.midx * 131, 16)
             WHEN '20' THEN 24 + mod(b.n * 7919 + b.midx * 131, 46)
             WHEN '30' THEN 55 + mod(b.n * 7919 + b.midx * 131, 130)
             ELSE            260 + mod(b.n * 7919 + b.midx * 131, 340)
           END AS use_ton,
           CASE WHEN mod(b.n * 3 + b.midx * 11, 97) = 0 THEN '30'
                WHEN mod(b.n * 3 + b.midx * 11, 41) = 0 THEN '20'
                ELSE '10' END AS read_type_cd
      FROM base b
)
SELECT t.ym,
       t.cust_no,
       t.meter_no,
       t.ym_dt + (t.read_day - 1),
       t.start_idx + SUM(t.use_ton) OVER w - t.use_ton,
       t.start_idx + SUM(t.use_ton) OVER w,
       t.use_ton,
       t.read_type_cd,
       t.reader_id,
       -- 오라클: SYSDATE
       (t.ym_dt + (t.read_day - 1))::timestamp + INTERVAL '19 hour'
  FROM ton t
WINDOW w AS (PARTITION BY t.cust_no ORDER BY t.midx ROWS UNBOUNDED PRECEDING);

-- 계량기의 마지막 지침을 검침 실적의 마지막 값으로 맞춘다.
-- 오라클: ROW_NUMBER() OVER (PARTITION BY cust_no ORDER BY read_ym DESC) = 1 로 뽑았다
UPDATE tb_meter m
   SET last_idx = r.curr_idx
  FROM (SELECT DISTINCT ON (cust_no) cust_no, curr_idx
          FROM tb_reading
         ORDER BY cust_no, read_ym DESC) r
 WHERE m.cust_no = r.cust_no;

-- 검침 계획의 실적 건수를 채우고 마감 상태로 바꾼다.
-- 오라클: MERGE INTO tb_reading_plan p
--           USING (SELECT ...) s ON (p.plan_ym = s.ym AND p.area_cd = s.area_cd)
--           WHEN MATCHED THEN UPDATE SET p.done_cnt = s.cnt, p.close_yn = 'Y', p.close_dt = SYSDATE
INSERT INTO tb_reading_plan (plan_ym, area_cd, plan_dt, reader_id, target_cnt, done_cnt, close_yn, close_dt)
SELECT r.read_ym, c.area_cd, MAX(r.read_dt), MIN(r.reader_id), COUNT(*), COUNT(*), 'Y',
       MAX(r.read_dt)::timestamp + INTERVAL '2 day' + INTERVAL '17 hour'
  FROM tb_reading r
  JOIN tb_cust c ON c.cust_no = r.cust_no
 GROUP BY r.read_ym, c.area_cd
    ON CONFLICT (plan_ym, area_cd) DO UPDATE
   SET done_cnt = EXCLUDED.done_cnt,
       close_yn = EXCLUDED.close_yn,
       close_dt = EXCLUDED.close_dt;


-- ── 이상 검침 ───────────────────────────────────────────────────
-- 지난 달보다 2.5배 넘게 늘면 급증, 5분의 2 밑으로 줄면 급감이다.

INSERT INTO tb_reading_error (read_ym, cust_no, error_cd, prev_avg, curr_ton, confirm_yn, confirm_id)
WITH r AS (
    SELECT read_ym, cust_no, use_ton,
           LAG(use_ton) OVER (PARTITION BY cust_no ORDER BY read_ym) AS prev_ton
      FROM tb_reading
)
SELECT r.read_ym,
       r.cust_no,
       CASE WHEN r.use_ton * 2 >= r.prev_ton * 5 THEN '30' ELSE '40' END,
       r.prev_ton,
       r.use_ton,
       CASE WHEN r.read_ym < '202607' THEN 'Y' ELSE 'N' END,
       CASE WHEN r.read_ym < '202607' THEN 'kimjh' ELSE NULL END
  FROM r
 WHERE r.prev_ton IS NOT NULL
   AND r.prev_ton > 0
   AND (r.use_ton * 2 >= r.prev_ton * 5 OR r.use_ton * 5 <= r.prev_ton * 2);

-- 누수 의심. 가정용인데 사용량이 36톤을 넘은 것만 골랐다.
INSERT INTO tb_reading_error (read_ym, cust_no, error_cd, prev_avg, curr_ton, confirm_yn, confirm_id)
SELECT r.read_ym, r.cust_no, '10', NULL, r.use_ton,
       CASE WHEN r.read_ym < '202607' THEN 'Y' ELSE 'N' END,
       CASE WHEN r.read_ym < '202607' THEN 'kimjh' ELSE NULL END
  FROM tb_reading r
  JOIN tb_cust c ON c.cust_no = r.cust_no
 WHERE c.use_type_cd = '10'
   AND r.use_ton >= 36
   AND mod(substr(r.cust_no, 3, 8)::int, 5) = 0;

-- 역주행. 계량기를 거꾸로 달았거나 지침을 잘못 적은 것이다. 마지막 달에만 남겼다.
INSERT INTO tb_reading_error (read_ym, cust_no, error_cd, prev_avg, curr_ton, confirm_yn, confirm_id)
SELECT r.read_ym, r.cust_no, '20', r.prev_idx, r.curr_idx, 'N', NULL
  FROM tb_reading r
 WHERE r.read_ym = '202607'
   AND mod(substr(r.cust_no, 3, 8)::int, 150) = 3;


-- ── 검침 사진 ───────────────────────────────────────────────────
-- 최근 석 달치만 남겼다. 대문과 번지가 같이 찍혀 있다.
-- 경로가 서버 로컬 디스크다. 파드가 여럿이면 다른 파드에서 이 파일을 못 읽는다.

INSERT INTO tb_reading_photo (read_ym, cust_no, file_path, file_size, reg_dt)
SELECT r.read_ym,
       r.cust_no,
       '/data/attach/reading/' || r.read_ym || '/' || r.cust_no || '_1.jpg',
       180000 + mod(substr(r.cust_no, 3, 8)::int * 733, 900000),
       r.reg_dt
  FROM tb_reading r
 WHERE r.read_ym >= '202605'
   AND mod(substr(r.cust_no, 3, 8)::int, 20) = 0;


-- ── 고지 24개월 ─────────────────────────────────────────────────
-- 상수도료 = 기본료 + 누진 구간별 사용료
-- 하수도료 = 상수도료 × 하수도 요율
-- 물이용부담금 = 사용량 × 단가
-- 감면액 = 상수도료 × 감면율
-- 청구액 = 위를 더한 뒤 10원 미만 절사
--
-- 부과 배치는 검침 다음 달 2일 새벽 2시 30분에 돈다. 웹과 같은 프로세스에서 @Scheduled 로
-- 도는 배치다. 11장에서 이 배치를 분리한다.
-- 납기일은 검침 다음 달 25일이다.

INSERT INTO tb_bill (bill_ym, cust_no, use_ton, water_fee, sewer_fee, fund_fee,
                     discount_amt, total_amt, due_dt, pay_stat_cd, calc_dt)
WITH fee AS (
    SELECT r.read_ym,
           r.cust_no,
           r.use_ton,
           t.base_fee,
           t.sewer_rate,
           t.water_fund,
           SUM(GREATEST(
                 -- 오라클: LEAST(r.use_ton, NVL(s.to_ton, r.use_ton))
                 LEAST(r.use_ton, COALESCE(s.to_ton, r.use_ton))
                   - CASE WHEN s.from_ton = 0 THEN 0 ELSE s.from_ton - 1 END,
                 0) * s.unit_price) AS step_fee
      FROM tb_reading r
      JOIN tb_cust c        ON c.cust_no = r.cust_no
      JOIN tb_tariff t      ON t.tariff_ym = r.read_ym AND t.use_type_cd = c.use_type_cd
      JOIN tb_tariff_step s ON s.tariff_ym = r.read_ym AND s.use_type_cd = c.use_type_cd
     GROUP BY r.read_ym, r.cust_no, r.use_ton, t.base_fee, t.sewer_rate, t.water_fund
),
amt AS (
    SELECT f.read_ym,
           f.cust_no,
           f.use_ton,
           f.base_fee + f.step_fee AS water_fee,
           FLOOR((f.base_fee + f.step_fee) * f.sewer_rate) AS sewer_fee,
           f.use_ton * f.water_fund AS fund_fee,
           COALESCE(FLOOR((f.base_fee + f.step_fee) * d.rate / 100), 0) AS discount_amt
      FROM fee f
      LEFT JOIN tb_discount d
             ON d.cust_no = f.cust_no
            AND d.from_ym <= f.read_ym
            -- 오라클: NVL(d.to_ym, '999912') >= f.read_ym
            AND COALESCE(d.to_ym, '999912') >= f.read_ym
)
SELECT a.read_ym,
       a.cust_no,
       a.use_ton,
       a.water_fee,
       a.sewer_fee,
       a.fund_fee,
       a.discount_amt,
       FLOOR((a.water_fee + a.sewer_fee + a.fund_fee - a.discount_amt) / 10) * 10,
       -- 오라클: ADD_MONTHS(TO_DATE(a.read_ym || '01','YYYYMMDD'), 1) + 24
       (to_date(a.read_ym || '01', 'YYYYMMDD') + INTERVAL '1 month' + INTERVAL '24 day')::date,
       -- 열 건에 한 건은 미납으로 남긴다. 미납은 고루 흩어지지 않는다.
       -- 최근 두 달분은 납기가 아직 안 지났거나 막 지나서 덜 걷혔고,
       -- 그 앞은 네 집에 한 집꼴인 체납 가구가 거의 다 갖는다.
       -- 체납이 시작된 달은 수용가마다 다르다. 최근에 밀리기 시작한 집이 더 많다.
       CASE WHEN a.read_ym >= '202606'
            THEN CASE WHEN mod(k.n * 7 + k.mo * 5, 12) < 4 THEN '10' ELSE '20' END
            WHEN mod(k.n, 4) = 0
             AND k.mo - (2024 * 12 + 8) >= k.start_mo
             AND mod((k.n / 4) * 7 + k.mo * 5, 4) < 3
            THEN '10'
            ELSE '20'
       END,
       to_date(a.read_ym || '01', 'YYYYMMDD')
         + INTERVAL '1 month' + INTERVAL '2 day' + INTERVAL '2 hour 30 minute'
  FROM amt a
 CROSS JOIN LATERAL (
     SELECT substr(a.cust_no, 3, 8)::int AS n,
            substr(a.read_ym, 1, 4)::int * 12 + substr(a.read_ym, 5, 2)::int AS mo,
            floor(sqrt(mod((substr(a.cust_no, 3, 8)::int / 4) * 7, 400)))::int AS start_mo
 ) k;

-- 누진 구간별 산정 내역. 16장 옛것과 새것 대조의 근거가 되는 표다.
INSERT INTO tb_bill_step (bill_ym, cust_no, step_no, step_ton, unit_price, step_amt)
SELECT b.bill_ym, b.cust_no, s.step_no, st.step_ton, s.unit_price, st.step_ton * s.unit_price
  FROM tb_bill b
  JOIN tb_cust c        ON c.cust_no = b.cust_no
  JOIN tb_tariff_step s ON s.tariff_ym = b.bill_ym AND s.use_type_cd = c.use_type_cd
 CROSS JOIN LATERAL (
     SELECT GREATEST(
              LEAST(b.use_ton, COALESCE(s.to_ton, b.use_ton))
                - CASE WHEN s.from_ton = 0 THEN 0 ELSE s.from_ton - 1 END,
              0) AS step_ton
 ) st
 WHERE st.step_ton > 0;

-- 고지 상세. 고지서에 항목별로 찍히는 금액이다.
INSERT INTO tb_bill_detail (bill_ym, cust_no, item_cd, amt)
SELECT b.bill_ym, b.cust_no, i.item_cd,
       CASE i.item_cd
         WHEN '10' THEN t.base_fee
         WHEN '20' THEN b.water_fee - t.base_fee
         WHEN '30' THEN b.sewer_fee
         ELSE b.fund_fee
       END
  FROM tb_bill b
  JOIN tb_cust c   ON c.cust_no = b.cust_no
  JOIN tb_tariff t ON t.tariff_ym = b.bill_ym AND t.use_type_cd = c.use_type_cd
 CROSS JOIN (VALUES ('10'), ('20'), ('30'), ('40')) AS i(item_cd);

-- 요금 조정. 민원이 들어와 손으로 고친 것이다.
INSERT INTO tb_bill_adjust (bill_ym, cust_no, adjust_cd, adjust_amt, reason, reg_id, reg_dt)
SELECT b.bill_ym, b.cust_no,
       (ARRAY['10','20','30'])[mod(substr(b.cust_no, 3, 8)::int / 3, 3) + 1],
       CASE mod(substr(b.cust_no, 3, 8)::int / 3, 3)
         WHEN 0 THEN -(FLOOR(b.total_amt / 5 / 10) * 10)
         WHEN 1 THEN   FLOOR(b.total_amt / 10 / 10) * 10
         ELSE          FLOOR(b.total_amt / 4 / 10) * 10
       END,
       (ARRAY['누수 보수 확인서 접수로 사용량 조정',
              '검침 지침 오기로 재산정',
              '전월 미부과분 소급'])[mod(substr(b.cust_no, 3, 8)::int / 3, 3) + 1],
       'kimjh',
       date_trunc('day', b.calc_dt) + INTERVAL '9 day' + INTERVAL '14 hour'
  FROM tb_bill b
 WHERE mod(substr(b.cust_no, 3, 8)::int * 7
           + (substr(b.bill_ym, 1, 4)::int * 12 + substr(b.bill_ym, 5, 2)::int), 360) = 13;

-- 고지서 발송. 최근 여섯 달치만 남아 있다. 그 앞은 매년 정리한다.
-- PDF 는 /data/attach 아래에 쌓이고, 전자서명 값은 JNI 모듈이 만든다. 4장에서 다룬다.
INSERT INTO tb_bill_notice (bill_ym, cust_no, pdf_path, sign_value, send_type_cd, send_dt, send_stat_cd)
SELECT b.bill_ym,
       b.cust_no,
       '/data/attach/notice/' || b.bill_ym || '/' || b.cust_no || '.pdf',
       'SIGN-' || md5(b.bill_ym || b.cust_no),
       CASE WHEN mod(substr(b.cust_no, 3, 8)::int, 10) < 6 THEN '10'
            WHEN mod(substr(b.cust_no, 3, 8)::int, 10) < 9 THEN '20'
            ELSE '30' END,
       date_trunc('day', b.calc_dt) + INTERVAL '1 day' + INTERVAL '9 hour',
       CASE WHEN mod(substr(b.cust_no, 3, 8)::int, 97) = 0 THEN '30' ELSE '20' END
  FROM tb_bill b
 WHERE b.bill_ym >= '202602';


-- ── 수납 ────────────────────────────────────────────────────────
-- 자동이체 대상은 납기일 당일에 빠진다. 나머지는 납기 전후로 흩어진다.
-- pay_seq 값은 BIGSERIAL 에서 나온다.
-- 오라클: INSERT INTO tb_payment (pay_seq, ...) VALUES (SEQ_PAYMENT.NEXTVAL, ...)

INSERT INTO tb_payment (bill_ym, cust_no, pay_dt, pay_amt, pay_way_cd, kftc_seq, cancel_yn, reg_dt)
SELECT b.bill_ym,
       b.cust_no,
       p.pay_dt,
       b.total_amt,
       p.pay_way_cd,
       CASE p.pay_way_cd
         WHEN '10' THEN 'KFTC' || b.bill_ym || substr(b.cust_no, 3, 8)
         WHEN '20' THEN 'VA'   || b.bill_ym || substr(b.cust_no, 3, 8)
         ELSE NULL
       END,
       'N',
       p.pay_dt::timestamp + INTERVAL '10 hour'
         + (mod(substr(b.cust_no, 3, 8)::int, 480) * INTERVAL '1 minute')
  FROM tb_bill b
  LEFT JOIN tb_auto_debit ad ON ad.cust_no = b.cust_no AND ad.use_yn = 'Y'
 CROSS JOIN LATERAL (
     SELECT CASE WHEN ad.cust_no IS NOT NULL THEN '10'
                 ELSE (ARRAY['20','30','40'])[mod(substr(b.cust_no, 3, 8)::int, 3) + 1] END AS pay_way_cd,
            CASE WHEN ad.cust_no IS NOT NULL THEN b.due_dt
                 ELSE b.due_dt + (mod(substr(b.cust_no, 3, 8)::int * 13
                                      + substr(b.bill_ym, 5, 2)::int * 5, 20) - 14) END AS pay_dt
 ) p
 WHERE b.pay_stat_cd = '20';

-- 수납 취소. 이중 납부나 착오 납부로 되돌린 것이다. 19장 보상 처리의 무대다.
INSERT INTO tb_payment_cancel (pay_seq, cancel_dt, cancel_amt, reason_cd, reg_id, reg_dt)
SELECT p.pay_seq,
       p.pay_dt + 3,
       p.pay_amt,
       (ARRAY['10','20','30','40'])[mod(p.pay_seq / 2000, 4)::int + 1],
       'parksy',
       (p.pay_dt + 3)::timestamp + INTERVAL '14 hour'
  FROM tb_payment p
 WHERE mod(p.pay_seq, 2000) = 137;

UPDATE tb_payment
   SET cancel_yn = 'Y'
 WHERE mod(pay_seq, 2000) = 137;

-- 취소한 건은 고지를 다시 미납으로 되돌린다. 이 2단계 사이에서 프로세스가 죽으면
-- 수납은 취소됐는데 고지는 수납으로 남는다. 19장에서 이 상태를 재현한다.
UPDATE tb_bill b
   SET pay_stat_cd = '10'
  FROM tb_payment p
 WHERE p.bill_ym = b.bill_ym
   AND p.cust_no = b.cust_no
   AND p.cancel_yn = 'Y';


-- ── 자동이체 청구와 결과 ────────────────────────────────────────
-- 달마다 청구 파일을 하나 만들어 금융결제원에 보낸다. 파일도 /data/attach 아래에 쌓인다.

INSERT INTO tb_auto_debit_req (bill_ym, req_dt, req_cnt, req_amt, file_path, send_yn)
SELECT b.bill_ym,
       MIN(b.due_dt) - 3,
       COUNT(*),
       SUM(b.total_amt),
       '/data/attach/kftc/' || b.bill_ym || '/debit_req_' || b.bill_ym || '.txt',
       'Y'
  FROM tb_bill b
  JOIN tb_auto_debit ad ON ad.cust_no = b.cust_no AND ad.use_yn = 'Y'
 GROUP BY b.bill_ym
 ORDER BY b.bill_ym;

INSERT INTO tb_auto_debit_res (req_seq, cust_no, res_cd, res_amt, res_dt)
SELECT q.req_seq,
       b.cust_no,
       CASE WHEN b.pay_stat_cd = '20' THEN '10'
            WHEN mod(substr(b.cust_no, 3, 8)::int, 7) = 0 THEN '30'
            ELSE '20' END,
       CASE WHEN b.pay_stat_cd = '20' THEN b.total_amt ELSE 0 END,
       b.due_dt
  FROM tb_auto_debit_req q
  JOIN tb_bill b        ON b.bill_ym = q.bill_ym
  JOIN tb_auto_debit ad ON ad.cust_no = b.cust_no AND ad.use_yn = 'Y';


-- ── 미납 ────────────────────────────────────────────────────────
-- 미납은 고지에서 그대로 옮겨 담는다. 기준월은 2026년 7월이다.
-- 가산금은 3퍼센트를 한 번만 매긴 값이다. 실제 조례는 달마다 다시 계산하지만,
-- 2016년에 손으로 고친 뒤로 이 값 그대로 굳었다.

INSERT INTO tb_arrear (bill_ym, cust_no, arrear_amt, interest_amt, over_month, stat_cd, upd_dt)
SELECT b.bill_ym,
       b.cust_no,
       b.total_amt,
       CASE WHEN (2026 * 12 + 7)
                 - (substr(b.bill_ym, 1, 4)::int * 12 + substr(b.bill_ym, 5, 2)::int) >= 1
            THEN FLOOR(b.total_amt * 0.03)
            ELSE 0 END,
       (2026 * 12 + 7) - (substr(b.bill_ym, 1, 4)::int * 12 + substr(b.bill_ym, 5, 2)::int),
       CASE WHEN mod(substr(b.cust_no, 3, 8)::int, 20) = 0 THEN '20' ELSE '10' END,
       -- 오라클: SYSDATE
       TIMESTAMP '2026-07-31 03:10:00'
  FROM tb_bill b
 WHERE b.pay_stat_cd = '10';

INSERT INTO tb_arrear_interest (bill_ym, cust_no, calc_ym, base_amt, rate, interest_amt)
SELECT a.bill_ym, a.cust_no, '202607', a.arrear_amt, 0.030, a.interest_amt
  FROM tb_arrear a
 WHERE a.over_month >= 1;

-- 독촉. 석 달 넘게 밀린 수용가만 뽑는다. 열두 달이 넘으면 단수 예고다.
INSERT INTO tb_arrear_notice (cust_no, notice_dt, notice_cd, total_amt, send_yn)
SELECT a.cust_no,
       DATE '2026-07-10',
       CASE WHEN MAX(a.over_month) >= 12 THEN '30'
            WHEN MAX(a.over_month) >= 6  THEN '20'
            ELSE '10' END,
       SUM(a.arrear_amt + a.interest_amt),
       'Y'
  FROM tb_arrear a
 GROUP BY a.cust_no
HAVING MAX(a.over_month) >= 3;


-- ── 문자 발송 이력 ──────────────────────────────────────────────
-- 외부 문자 업체에 HttpURLConnection 으로 보낸다. 타임아웃이 없다. 17장에서 걸린다.
-- 오라클: '...' || TO_CHAR(b.total_amt, 'FM999,999,999') || '원'  (숫자가 자동으로 문자가 됐다)

INSERT INTO tb_sms_log (cust_no, mobile_no, msg, send_dt, result_cd)
SELECT c.cust_no,
       c.mobile_no,
       '[한빛시 상수도] ' || substr(b.bill_ym, 1, 4) || '년 ' || substr(b.bill_ym, 5, 2) || '월분 '
         || '수도요금 ' || to_char(b.total_amt, 'FM999,999,999') || '원, 납기 '
         || to_char(b.due_dt, 'MM월 DD일') || '입니다.',
       date_trunc('day', b.calc_dt) + INTERVAL '1 day' + INTERVAL '9 hour' + INTERVAL '30 minute',
       CASE WHEN mod(substr(c.cust_no, 3, 8)::int, 53) = 0 THEN '20' ELSE '10' END
  FROM tb_bill b
  JOIN tb_cust c ON c.cust_no = b.cust_no
 WHERE b.bill_ym = '202607'
   AND c.mobile_no IS NOT NULL
   AND mod(substr(c.cust_no, 3, 8)::int, 3) = 0;

INSERT INTO tb_sms_log (cust_no, mobile_no, msg, send_dt, result_cd)
SELECT c.cust_no,
       c.mobile_no,
       '[한빛시 상수도] 수도요금 ' || to_char(n.total_amt, 'FM999,999,999') || '원이 밀려 있습니다. '
         || '납부하지 않으시면 급수를 정지할 수 있습니다. 문의 031-770-2100',
       n.notice_dt::timestamp + INTERVAL '10 hour',
       CASE WHEN mod(substr(c.cust_no, 3, 8)::int, 47) = 0 THEN '20' ELSE '10' END
  FROM tb_arrear_notice n
  JOIN tb_cust c ON c.cust_no = n.cust_no
 WHERE c.mobile_no IS NOT NULL;


-- ── 마무리 ──────────────────────────────────────────────────────

ANALYZE;

-- 적재 결과. 숫자가 이 표와 다르면 앞의 문장 가운데 하나가 실패한 것이다.
SELECT '수용가' AS 구분, COUNT(*) AS 건수 FROM tb_cust
UNION ALL SELECT '계량기',        COUNT(*) FROM tb_meter
UNION ALL SELECT '단가표',        COUNT(*) FROM tb_tariff
UNION ALL SELECT '누진 구간',     COUNT(*) FROM tb_tariff_step
UNION ALL SELECT '감면 대상',     COUNT(*) FROM tb_discount
UNION ALL SELECT '자동이체 신청', COUNT(*) FROM tb_auto_debit
UNION ALL SELECT '검침',          COUNT(*) FROM tb_reading
UNION ALL SELECT '이상 검침',     COUNT(*) FROM tb_reading_error
UNION ALL SELECT '고지',          COUNT(*) FROM tb_bill
UNION ALL SELECT '고지 상세',     COUNT(*) FROM tb_bill_detail
UNION ALL SELECT '고지 구간',     COUNT(*) FROM tb_bill_step
UNION ALL SELECT '수납',          COUNT(*) FROM tb_payment
UNION ALL SELECT '수납 취소',     COUNT(*) FROM tb_payment_cancel
UNION ALL SELECT '미납',          COUNT(*) FROM tb_arrear
UNION ALL SELECT '독촉',          COUNT(*) FROM tb_arrear_notice;
