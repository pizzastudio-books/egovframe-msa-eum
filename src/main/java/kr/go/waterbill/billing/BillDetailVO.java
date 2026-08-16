package kr.go.waterbill.billing;

import java.math.BigDecimal;

/**
 * 고지 상세. tb_bill_detail.
 *
 * 항목 코드는 공통코드 그룹 BILLITEM 이다.
 * 10 기본료 · 20 사용료 · 30 하수도료 · 40 물이용부담금 · 50 감면.
 * 감면은 음수로 넣는다. 그래야 상세를 다 더한 값이 tb_bill.total_amt 와 맞는다.
 */
public class BillDetailVO {

    private String billYm;
    private String custNo;
    private String itemCd;
    private BigDecimal amt;

    private String itemNm;   // 조인해 온 값

    public BillDetailVO() {
    }

    public BillDetailVO(String billYm, String custNo, String itemCd, BigDecimal amt) {
        this.billYm = billYm;
        this.custNo = custNo;
        this.itemCd = itemCd;
        this.amt = amt;
    }

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getItemCd() { return itemCd; }
    public void setItemCd(String itemCd) { this.itemCd = itemCd; }
    public BigDecimal getAmt() { return amt; }
    public void setAmt(BigDecimal amt) { this.amt = amt; }
    public String getItemNm() { return itemNm; }
    public void setItemNm(String itemNm) { this.itemNm = itemNm; }
}
