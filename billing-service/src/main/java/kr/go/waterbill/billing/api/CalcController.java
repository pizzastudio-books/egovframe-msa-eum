package kr.go.waterbill.billing.api;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.go.waterbill.billing.calc.BillCalculator;
import kr.go.waterbill.billing.calc.CalcResult;

/**
 * 계산 창구.
 *
 * 한 건 계산과 여러 건 계산 둘 다 받는다. 여러 건을 받는 이유는 16.2절에 있다.
 * 구역 하나에 수천 건이라 건마다 망을 다녀오면 그 왕복이 그대로 쌓인다.
 */
@RestController
@RequestMapping("/api/billing")
public class CalcController {

    private static final Logger log = LoggerFactory.getLogger(CalcController.class);

    private final BillCalculator calculator = new BillCalculator();

    /** 한 건. 준비 상태 검사도 이 창구를 쓴다. */
    @PostMapping("/calc")
    public ResponseEntity<CalcResult> calc(@Valid @RequestBody CalcRequest req) {
        return ResponseEntity.ok(calculate(req));
    }

    /** 여러 건. 구역 하나를 한 번에 보낸다. */
    @PostMapping("/calc-batch")
    public ResponseEntity<List<CalcResult>> calcBatch(@RequestBody List<CalcRequest> reqList) {
        List<CalcResult> out = new ArrayList<>(reqList.size());
        for (CalcRequest req : reqList) {
            out.add(calculate(req));
        }
        log.info("일괄 계산 {}건", out.size());
        return ResponseEntity.ok(out);
    }

    private CalcResult calculate(CalcRequest req) {
        return calculator.calculate(req.getUseTypeCd(), req.getUseTon(),
                req.getTariff(), req.getStepList(), req.getDiscountRate());
    }
}
