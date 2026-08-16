package kr.go.waterbill.billing;

import java.math.BigDecimal;

/**
 * 부과 대상 한 건.
 *
 * 검침 실적과 수용가, 감면을 한 번에 읽어 온 것이다. 검침 화면 쪽에도 비슷한 조회가
 * 있지만 여기서는 요금 산정에 필요한 항목만 뽑는다. 16장에서 요금 산정을 분리할 때
 * 이 모양이 새 서비스로 넘어가는 입력이 된다.
 */
public class BillTargetVO {

    private String billYm;
    private String custNo;
    private String custNm;
    private String areaCd;
    private String useTypeCd;
    private BigDecimal useTon;
    private BigDecimal discountRate;

    public String getBillYm() { return billYm; }
    public void setBillYm(String billYm) { this.billYm = billYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getUseTypeCd() { return useTypeCd; }
    public void setUseTypeCd(String useTypeCd) { this.useTypeCd = useTypeCd; }
    public BigDecimal getUseTon() { return useTon; }
    public void setUseTon(BigDecimal useTon) { this.useTon = useTon; }
    public BigDecimal getDiscountRate() { return discountRate; }
    public void setDiscountRate(BigDecimal discountRate) { this.discountRate = discountRate; }
}
