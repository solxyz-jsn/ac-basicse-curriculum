package com.example;

import java.util.List;

public class Good {
    static final int MAX_COUNT = 10;

    int count(List<String> list) {
        if (list.isEmpty()) {
            return 0;
        }
        return Math.min(list.size(), MAX_COUNT);
    }

    // printStackTrace は、出力先を選べないので使わない
    @Override
    public boolean equals(Object o) {
        return o instanceof Good;
    }

    @Override
    public int hashCode() {
        return 1;
    }
}
