package com.example;

/** 送料。5,000 円以上は無料。離島は 500 円を足す */
public class ShippingFee {
    public int calc(int amount, String area) {
        int fee = amount >= 5_000 ? 0 : 600;
        if (area.equals("離島")) fee += 500;
        return fee;
    }
}
