package kr.go.waterbill.payment.outbox;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * 발신 보관함. 19.3절.
 *
 * 사건을 바로 브로커로 보내지 않고 이 표에 넣는다. 업무 데이터와 같은 트랜잭션이라
 * 수납이 되돌아가면 사건도 같이 되돌아간다. 반대로 수납이 커밋되면 사건도 남는다.
 */
@Repository
public class OutboxStore {

    private final JdbcTemplate jdbc;

    public OutboxStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** 사건 식별자를 만든다. 이 값이 받는 쪽의 중복 방지 키가 된다. */
    public String newEventId() {
        return UUID.randomUUID().toString();
    }

    /**
     * 사건을 넣는다. 부르는 쪽 트랜잭션에 참여한다.
     *
     * 전송을 몇 번 다시 해도 사건 식별자는 그대로다. 받는 쪽은 그 값으로 두 번째를
     * 버린다.
     */
    public void append(String eventId, String eventType, String bizKey, String payload) {
        // 이 사건을 만든 요청의 식별자를 같이 남긴다. 사건이 어느 요청에서
        // 시작됐는지 데이터베이스에도 남는다(20.3절)
        jdbc.update("insert into tb_outbox"
                  + " (event_id, occurred_dt, event_type, biz_key, payload, try_cnt, req_id)"
                  + " values (?, current_timestamp, ?, ?, ?, 0, ?)",
                eventId, eventType, bizKey, payload, org.slf4j.MDC.get("reqId"));
    }

    /**
     * 안 보낸 사건을 발생 순서로 가져온다.
     *
     * 잠금을 걸고 읽는다. 전송 프로세스가 2개가 되어도 같은 행을 같이 가져가지 않는다.
     * 잠긴 행은 기다리지 않고 건너뛴다. 뒤 회차에서 가져가면 된다.
     */
    public List<Map<String, Object>> pickUnsent(int limit) {
        return jdbc.queryForList(
                "select event_id, event_type, biz_key, payload, try_cnt, req_id"
              + "  from tb_outbox where sent_dt is null and gave_up_dt is null"
              + " order by occurred_dt limit ?"
              + " for update skip locked", Integer.valueOf(limit));
    }

    /**
     * 재시도 상한을 넘은 사건을 포기한 것으로 표시하고 점검 목록에 올린다. 19.4절.
     *
     * 상한 없이 다시 보내면 브로커에 같은 사건이 쌓이고 받는 쪽 로그도 그 사건으로
     * 찬다. 자동으로 할 수 있는 데까지만 하고 나머지는 사람에게 넘긴다.
     */
    public void giveUp(String eventId, String eventType, String bizKey, int tryCnt) {
        jdbc.update("update tb_outbox set gave_up_dt = current_timestamp"
                  + " where event_id = ?", eventId);
        String billYm = bizKey.length() >= 6 ? bizKey.substring(0, 6) : null;
        String custNo = bizKey.length() > 7 ? bizKey.substring(7) : null;
        jdbc.update("insert into tb_check_item"
                  + " (check_ymd, check_type, bill_ym, cust_no, detail, fix_kind, reg_dt)"
                  + " values (to_char(current_date, 'YYYYMMDD'), 'EVENT_GAVE_UP',"
                  + "         ?, ?, ?, 'MANUAL', current_timestamp)",
                billYm, custNo,
                eventType + " 사건을 " + tryCnt + "번 보내다 포기했다. 사건=" + eventId);
    }

    public void markSent(String eventId) {
        jdbc.update("update tb_outbox set sent_dt = current_timestamp where event_id = ?",
                eventId);
    }

    public void markFailed(String eventId, String message) {
        jdbc.update("update tb_outbox set try_cnt = try_cnt + 1, last_error = ?"
                  + " where event_id = ?",
                message == null ? "" : message.substring(0, Math.min(500, message.length())),
                eventId);
    }

    /** 아직 안 나간 사건 수. 19.5절 점검 목록과 20.4절 지표에 쓴다. */
    public int countUnsent() {
        Integer count = jdbc.queryForObject(
                "select count(*) from tb_outbox where sent_dt is null", Integer.class);
        return count == null ? 0 : count.intValue();
    }
}
