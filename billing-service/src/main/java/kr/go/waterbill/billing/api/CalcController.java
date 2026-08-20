package kr.go.waterbill.billing.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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

    /**
     * 이미 처리한 요청 식별자와 그때 낸 결과. 17.5절에서 넣었다.
     *
     * 파드 안에 둔다. 파드가 2 개면 각자 기억하므로 같은 식별자가 다른 파드로 가면
     * 다시 계산한다. 이 계산은 같은 입력에 같은 결과를 내므로 다시 계산해도 값이
     * 같다. 값이 달라지는 처리라면 이 기억을 파드 외부에 둬야 한다(19.3절).
     */
    private final Map<String, CalcResult> done = new ConcurrentHashMap<>();

    /** 한 건. 준비 상태 프로브도 이 창구를 쓴다. */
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
        String id = req.getRequestId();
        if (id != null && !id.isEmpty()) {
            CalcResult before = done.get(id);
            if (before != null) {
                log.info("이미 처리한 요청이다 - {}", id);
                return before;
            }
        }
        CalcResult result = calculator.calculate(req.getUseTypeCd(), req.getUseTon(),
                req.getTariff(), req.getStepList(), req.getDiscountRate());
        if (id != null && !id.isEmpty()) {
            done.put(id, result);
        }
        return result;
    }

    /** 기억한 식별자 수. 20.4절 지표로 내보낼 값이다. */
    @org.springframework.web.bind.annotation.GetMapping("/seen")
    public ResponseEntity<Integer> seen() {
        return ResponseEntity.ok(Integer.valueOf(done.size()));
    }
}
