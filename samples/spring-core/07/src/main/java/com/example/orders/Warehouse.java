package com.example.orders;

import org.springframework.stereotype.Component;

/** 倉庫システムとの接続。練習のため、切れた状態にできる */
@Component
public class Warehouse {
    private volatile boolean connected = true;

    public boolean isConnected() {
        return connected;
    }

    public void setConnected(boolean connected) {
        this.connected = connected;
    }
}
