package kr.go.waterbill.notice;

import java.math.BigDecimal;

/** 고지서에 찍는 요금 내역 한 개 (tb_bill_detail). 항목 이름은 tb_code 에서 가져온다. */
public class NoticeItemVO {

    private String billYm;
    private String custNo;
    private String itemCd;
    private String itemNm;
    private BigDecimal amt;

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getItemCd() { return itemCd; }
    public void setItemCd(String itemCd) { this.itemCd = itemCd; }
    public String getItemNm() { return itemNm; }
    public void setItemNm(String itemNm) { this.itemNm = itemNm; }
    public BigDecimal getAmt() { return amt; }
    public void setAmt(BigDecimal amt) { this.amt = amt; }
}
