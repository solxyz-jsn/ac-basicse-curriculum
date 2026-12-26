package com.example.api;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** 支払いの登録。同じ依頼が 2 回届いたときに、どうなるか */
@RestController
public class PaymentController {
    record PaymentRequest(int orderId, int amount) {
    }

    record Payment(int id, int orderId, int amount) {
    }

    private record Done(PaymentRequest request, Payment result) {
    }

    private final List<Payment> payments = new CopyOnWriteArrayList<>();
    private final Map<String, Done> done = new ConcurrentHashMap<>();

    @GetMapping("/payments")
    List<Payment> all() {
        return payments;
    }

    // #region key
    @PostMapping("/payments")
    Payment pay(@RequestBody PaymentRequest request,
            @RequestHeader(name = "Idempotency-Key", required = false) String key) {
        if (key == null) {
            return register(request);
        }
        // 初めての番号なら登録し、2 回目からは、前の結果を返す
        Done result = done.computeIfAbsent(key, k -> new Done(request, register(request)));
        if (!result.request().equals(request)) {
            throw new ApiException(422, "KEY_REUSED", "同じ Idempotency-Key で、違う内容が送られました");
        }
        return result.result();
    }
    // #endregion key

    private synchronized Payment register(PaymentRequest request) {
        Payment payment = new Payment(payments.size() + 1, request.orderId(), request.amount());
        payments.add(payment);
        return payment;
    }
}
