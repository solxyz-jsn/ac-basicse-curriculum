package com.example;

import java.util.*; // 印

public class Bad {
    static final int maxCount = 10; // 印

    int sum(int a, int b, int c, int d, int e, int f) { // 印
        if (a > 0) return a; // 印
        return a + b + c + d + e + f;
    }

    String message() {
        return "とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字とても長い文字"; // 印
    }

    void run(List<String> list) {
        try {
            list.clear();
        } catch (UnsupportedOperationException e) {
            e.printStackTrace(); // 印
        }
    }

    @Override // 印
    public boolean equals(Object o) {
        return o instanceof Bad;
    }
}
