package com.example.order;

public class App {
    /** 税抜金額から税込金額(税率 10%、1 円未満切り捨て)を求める */
    static long withTax(long amount) {
        return amount + amount / 10;
    }

    public static void main(String[] args) {
        System.out.println("税込 " + withTax(1980) + " 円");
    }
}
