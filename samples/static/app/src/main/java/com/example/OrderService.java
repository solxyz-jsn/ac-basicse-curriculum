package com.example;

import java.util.List;

/** 直した後の、受注の計算 */
public class OrderService {
    /** 消費税 10% を足す。1 円未満は切り捨てる */
    public long total(List<Integer> amounts, String area) {
        long sum = 0;
        for (int amount : amounts) {
            sum += amount;
        }
        if ("離島".equals(area)) {
            sum += 500;
        }
        return sum * 110 / 100;
    }

    public int parse(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("数量が数字ではない: " + text, e);
        }
    }
}
