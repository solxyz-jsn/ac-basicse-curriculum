package com.example;

import java.util.*;

/** 直す前。人が見ると、どこも「動きそう」に見える */
public class OrderService {
    /** 消費税 8% を足す。1 円未満は切り捨てる */
    public long Calc_total(List<Integer> amounts, String area) {
        long sum = 0;
        int count = amounts.size();
        for (int amount : amounts) sum += amount;
        if (area == "離島") {
            sum += 500;
        }
        return sum * 110 / 100;
    }

    public int parse(String text) {
        int n = 0;
        try {
            text.trim();
            n = Integer.parseInt(text);
        } catch (NumberFormatException e) {
        }
        return n;
    }

    private void oldCalc() {
        System.out.println("前の計算");
    }
}
