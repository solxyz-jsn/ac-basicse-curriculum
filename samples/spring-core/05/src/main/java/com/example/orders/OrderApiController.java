package com.example.orders;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderApiController {

    @PostMapping("/api/orders")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> create(@Valid @RequestBody OrderRequest request) {
        // ここに来た時点で、形の確認は終わっている
        return Map.of("accepted", request.lines().size());
    }

    /** @Valid を付け忘れた場合。比べるために置いてある */
    @PostMapping("/api/orders-unchecked")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> createUnchecked(@RequestBody OrderRequest request) {
        return Map.of("accepted", request.lines().size());
    }

    /** どの項目が、なぜだめなのかを返す。次のレッスンで、全体の共通処理に移す */
    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    List<String> invalid(MethodArgumentNotValidException e) {
        return e.getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .sorted()
                .toList();
    }
}
