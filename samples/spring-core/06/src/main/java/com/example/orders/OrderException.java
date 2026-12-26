package com.example.orders;

import org.springframework.http.HttpStatus;

/** 業務の決まりで断るとき。設計書のエラー番号を持つ */
public class OrderException extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    public OrderException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus status() {
        return status;
    }

    public String code() {
        return code;
    }
}
