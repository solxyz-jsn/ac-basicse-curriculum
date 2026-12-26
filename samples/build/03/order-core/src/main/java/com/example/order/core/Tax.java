package com.example.order.core;

/** 画面とバッチの両方で使う税計算 */
public class Tax {
    /** 税抜金額から税込金額(税率 10%、1 円未満切り捨て)を求める */
    public static long withTax(long amount) {
        return amount + amount / 10;
    }
}
