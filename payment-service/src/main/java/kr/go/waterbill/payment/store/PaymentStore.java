package kr.go.waterbill.payment.store;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/**
 * 수납 표를 읽고 쓴다.
 *
 * 본체의 PaymentMapper에서 수납 자신의 표만 가져왔다. tb_bill과 tb_arrear를
 * 고치던 두 줄은 안 가져왔다. 그 표의 주인은 본체다.
 */
@Repository
public class PaymentStore {

    private final JdbcTemplate jdbc;

    public PaymentStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** 고지를 읽는다. 금액과 상태만 본다. 고치지는 않는다. */
    public Map<String, Object> selectBill(String billYm, String custNo) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "select bill_ym, cust_no, total_amt, pay_stat_cd"
              + "  from tb_bill where bill_ym = ? and cust_no = ?", billYm, custNo);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** 수납 행을 넣고 수납 번호를 돌려준다. */
    public long insertPayment(String billYm, String custNo, long payAmt,
                              String payWayCd, String regId) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var ps = connection.prepareStatement(
                    "insert into tb_payment"
                  + " (bill_ym, cust_no, pay_dt, pay_amt, pay_way_cd, kftc_seq, cancel_yn, reg_dt)"
                  + " values (?, ?, current_date, ?, ?, ?, 'N', current_timestamp)",
                    new String[] { "pay_seq" });
            ps.setString(1, billYm);
            ps.setString(2, custNo);
            ps.setLong(3, payAmt);
            ps.setString(4, payWayCd);
            ps.setString(5, regId);       // 처리자를 연계 번호 칸에 적는다. 창구 수납은 이 칸이 빈다
            return ps;
        }, keys);
        return keys.getKey().longValue();
    }

    /** 이미 수납한 고지인지 본다. 취소한 것은 안 센다. */
    public boolean paidAlready(String billYm, String custNo) {
        Integer count = jdbc.queryForObject(
                "select count(*) from tb_payment"
              + " where bill_ym = ? and cust_no = ? and cancel_yn = 'N'",
                Integer.class, billYm, custNo);
        return count != null && count.intValue() > 0;
    }

    public Map<String, Object> selectPayment(long paySeq) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "select pay_seq, bill_ym, cust_no, pay_amt, pay_way_cd, cancel_yn"
              + "  from tb_payment where pay_seq = ?", Long.valueOf(paySeq));
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** 수납 취소. 취소 이력을 남기고 수납 행에 취소 표시를 한다. */
    public void cancelPayment(long paySeq, String cancelRsnCd, String regId) {
        jdbc.update("insert into tb_payment_cancel"
                  + " (pay_seq, cancel_dt, cancel_amt, reason_cd, reg_id, reg_dt)"
                  + " select pay_seq, current_date, pay_amt, ?, ?, current_timestamp"
                  + "   from tb_payment where pay_seq = ?",
                cancelRsnCd, regId, Long.valueOf(paySeq));
        jdbc.update("update tb_payment set cancel_yn = 'Y' where pay_seq = ?",
                Long.valueOf(paySeq));
    }

    /** 19.5절 점검 배치가 쓴다. 수납은 있는데 고지가 안 바뀐 건. */
    public List<Map<String, Object>> selectMismatch(Timestamp since) {
        return jdbc.queryForList(
                "select p.pay_seq, p.bill_ym, p.cust_no, p.reg_dt, b.pay_stat_cd"
              + "  from tb_payment p"
              + "  join tb_bill b on b.bill_ym = p.bill_ym and b.cust_no = p.cust_no"
              + " where p.cancel_yn = 'N' and b.pay_stat_cd <> '20' and p.reg_dt < ?"
              + " order by p.reg_dt", since);
    }
}
