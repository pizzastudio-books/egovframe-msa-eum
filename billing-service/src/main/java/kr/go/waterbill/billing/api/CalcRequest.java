package kr.go.waterbill.billing.api;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import kr.go.waterbill.billing.calc.TariffStepVO;
import kr.go.waterbill.billing.calc.TariffVO;

/**
 * 계산 요청.
 *
 * 단가표까지 요청에 담는다. 이 서비스가 데이터베이스를 안 보게 하려는 것이다.
 * 단가표를 이쪽이 들고 있으면 본체와 이쪽이 서로 다른 단가표를 볼 수 있고,
 * 그러면 같은 검침값에 다른 요금이 나온다.
 */
public class CalcRequest {

    @NotBlank
    private String useTypeCd;

    @NotNull
    private BigDecimal useTon;

    @NotNull
    private TariffVO tariff;

    @NotNull
    private List<TariffStepVO> stepList;

    private BigDecimal discountRate;

    public String getUseTypeCd() { return useTypeCd; }
    public void setUseTypeCd(String useTypeCd) { this.useTypeCd = useTypeCd; }

    public BigDecimal getUseTon() { return useTon; }
    public void setUseTon(BigDecimal useTon) { this.useTon = useTon; }

    public TariffVO getTariff() { return tariff; }
    public void setTariff(TariffVO tariff) { this.tariff = tariff; }

    public List<TariffStepVO> getStepList() { return stepList; }
    public void setStepList(List<TariffStepVO> stepList) { this.stepList = stepList; }

    public BigDecimal getDiscountRate() { return discountRate; }
    public void setDiscountRate(BigDecimal discountRate) { this.discountRate = discountRate; }
}
