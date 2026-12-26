package com.example.orders;

import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** すべての Controller の例外を、ここで受ける。Spring が投げる例外(404、405 など)の形は、親クラスがそろえる */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /** 業務の決まりで断った。利用者が直せるので、理由を返す */
    @ExceptionHandler
    ProblemDetail handle(OrderException e) {
        log.info("{} {}", e.code(), e.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(e.status(), e.getMessage());
        problem.setProperty("code", e.code());
        return problem;
    }

    /** 予想していない失敗。詳しいことはログだけに出し、利用者には問い合わせの番号を返す */
    @ExceptionHandler
    ProblemDetail handle(Exception e) {
        String inquiry = UUID.randomUUID().toString();
        log.error("問い合わせ番号 {}", inquiry, e);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "システムエラーが発生しました");
        problem.setProperty("code", "E999");
        problem.setProperty("inquiry", inquiry);
        return problem;
    }

    /** 入力の誤り。項目ごとの理由を足す */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<String> errors = e.getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage()).sorted().toList();
        e.getBody().setDetail("入力に誤りがあります");
        e.getBody().setProperty("code", "E001");
        e.getBody().setProperty("errors", errors);
        return handleExceptionInternal(e, null, headers, status, request);
    }
}
