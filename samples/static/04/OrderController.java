package com.example;

import java.sql.Connection;

public class OrderController {
    public String show(Connection con, String id) {
        System.out.println("id=" + id);
        if (id == null) return "エラー";
        return con.toString() + id;
    }

    /** 帳票の会社から受け取った決まりで、標準出力に書く必要がある(課題 128) */
    @SuppressWarnings("checkstyle:NoSystemOut")
    public void export(String text) {
        System.out.println(text);
    }
}
