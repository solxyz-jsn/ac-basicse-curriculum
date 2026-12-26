package com.example.order.batch;

import com.example.order.core.Tax;

/** 月次の請求バッチ */
public class BillingBatch {
    public static void main(String[] args) {
        System.out.println("請求額 " + Tax.withTax(1980) + " 円");
    }
}
