package kr.go.waterbill.billing.calc;

import java.math.BigDecimal;

/** 단가표. 연월과 용도마다 한 개다. tb_tariff. */
public class TariffVO {

    private String tariffYm;
    private String useTypeCd;
    private BigDecimal baseFee;    // 기본료
    private BigDecimal sewerRate;  // 하수도 요율
    private BigDecimal waterFund;  // 물이용부담금 단가

    public String getTariffYm() { return tariffYm; }
    public void setTariffYm(String tariffYm) { this.tariffYm = tariffYm; }
    public String getUseTypeCd() { return useTypeCd; }
    public void setUseTypeCd(String useTypeCd) { this.useTypeCd = useTypeCd; }
    public BigDecimal getBaseFee() { return baseFee; }
    public void setBaseFee(BigDecimal baseFee) { this.baseFee = baseFee; }
    public BigDecimal getSewerRate() { return sewerRate; }
    public void setSewerRate(BigDecimal sewerRate) { this.sewerRate = sewerRate; }
    public BigDecimal getWaterFund() { return waterFund; }
    public void setWaterFund(BigDecimal waterFund) { this.waterFund = waterFund; }
}
