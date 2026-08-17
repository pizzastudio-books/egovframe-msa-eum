package kr.go.waterbill.billing.calc;

import java.math.BigDecimal;

/**
 * 누진 구간별 단가. tb_tariff_step.
 *
 * 마지막 구간은 to_ton 이 비어 있다. 상한이 없다는 뜻이다.
 */
public class TariffStepVO {

    private String tariffYm;
    private String useTypeCd;
    private int stepNo;
    private BigDecimal fromTon;
    private BigDecimal toTon;
    private BigDecimal unitPrice;

    public String getTariffYm() { return tariffYm; }
    public void setTariffYm(String tariffYm) { this.tariffYm = tariffYm; }
    public String getUseTypeCd() { return useTypeCd; }
    public void setUseTypeCd(String useTypeCd) { this.useTypeCd = useTypeCd; }
    public int getStepNo() { return stepNo; }
    public void setStepNo(int stepNo) { this.stepNo = stepNo; }
    public BigDecimal getFromTon() { return fromTon; }
    public void setFromTon(BigDecimal fromTon) { this.fromTon = fromTon; }
    public BigDecimal getToTon() { return toTon; }
    public void setToTon(BigDecimal toTon) { this.toTon = toTon; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
}
