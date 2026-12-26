package kr.go.waterbill.payment.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.go.waterbill.payment.api.PayService.PayResult;

/** 수납 창구. 본체의 PaymentController가 하던 두 가지만 받는다. */
@RestController
@RequestMapping("/api/payments")
public class PayController {

    private static final Logger log = LoggerFactory.getLogger(PayController.class);

    private final PayService service;

    public PayController(PayService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, Object> body) {
        try {
            PayResult result = service.register(
                    (String) body.get("billYm"),
                    (String) body.get("custNo"),
                    body.get("payWayCd") == null ? "40" : (String) body.get("payWayCd"),
                    body.get("regId") == null ? "unknown" : (String) body.get("regId"));
            Map<String, Object> res = new LinkedHashMap<String, Object>();
            res.put("paySeq", Long.valueOf(result.paySeq()));
            res.put("eventId", result.eventId());
            return ResponseEntity.ok(res);
        } catch (IllegalStateException e) {
            log.warn("수납 등록을 못 했다. 사유={}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{paySeq}/cancel")
    public ResponseEntity<Map<String, Object>> cancel(
            @org.springframework.web.bind.annotation.PathVariable long paySeq,
            @RequestBody Map<String, Object> body) {
        try {
            String eventId = service.cancel(paySeq,
                    body.get("cancelRsnCd") == null ? "20" : (String) body.get("cancelRsnCd"),
                    body.get("regId") == null ? "unknown" : (String) body.get("regId"));
            return ResponseEntity.ok(Map.of("eventId", eventId));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
