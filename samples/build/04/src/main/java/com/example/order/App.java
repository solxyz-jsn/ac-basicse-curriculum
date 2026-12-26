package com.example.order;

import org.apache.commons.lang3.StringUtils;

public class App {
    public static void main(String[] args) {
        // 受注番号を 8 桁にそろえる
        System.out.println(StringUtils.leftPad("42", 8, '0'));
    }
}
