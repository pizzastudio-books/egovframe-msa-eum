-- 점검 목록에 담당자 칸을 더한다. 19.5절 화면에서 쓴다.
--
-- 칸을 더하기만 하는 변경이라 옛 파드가 이 칸을 몰라도 돈다(9.5절).
-- 오라클도 같은 구문이다. 기본값과 제약 조건 이름만 문법이 갈린다(부록 B).
ALTER TABLE tb_check_item ADD COLUMN owner_id VARCHAR(20);
COMMENT ON COLUMN tb_check_item.owner_id IS '확인할 담당자';
