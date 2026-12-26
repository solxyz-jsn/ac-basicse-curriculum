package com.example.api;

/** 呼んだ側に伝えたい失敗。code は、呼ぶ側のプログラムが見分けるための名前 */
public class ApiException extends RuntimeException {
    private final int status;
    private final String code;

    public ApiException(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public int status() {
        return status;
    }

    public String code() {
        return code;
    }
}
