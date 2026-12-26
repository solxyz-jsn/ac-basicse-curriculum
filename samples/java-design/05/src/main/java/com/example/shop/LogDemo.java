package com.example.shop;

import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

public class LogDemo {
    private static final Logger log = LoggerFactory.getLogger(LogDemo.class);
    static int toStringCount = 0;

    /** 文字にするのに時間がかかるもの、のつもり */
    static class Heavy {
        @Override public String toString() {
            toStringCount++;
            return "重い中身";
        }
    }

    // #region levels
    static void accept(String orderNo, int quantity, int stock) {
        log.debug("在庫を調べた order={} stock={}", orderNo, stock);
        if (stock < quantity) {
            log.warn("在庫が足りない order={} quantity={} stock={}", orderNo, quantity, stock);
            return;
        }
        log.info("受注を登録した order={} quantity={}", orderNo, quantity);
    }
    // #endregion levels

    // #region exception
    static void send(String orderNo) {
        try {
            throw new IllegalStateException("接続が切れた");
        } catch (IllegalStateException e) {
            log.error("会計への送信に失敗 order=" + orderNo + " " + e.getMessage());   // 場所が残らない
            log.error("会計への送信に失敗 order={}", orderNo, e);                       // 例外は、最後に渡す
        }
    }
    // #endregion exception

    // #region mdc
    /** 1 つのリクエストの間、どのログにも同じ番号を付ける */
    static void request(String rid, Runnable work) {
        MDC.put("rid", rid);
        try {
            work.run();
        } finally {
            MDC.remove("rid");    // スレッドは使い回される。消さないと、次の人に付く
        }
    }

    /** 別のスレッドには、番号が付いていかない。写して渡す */
    static <T> Callable<T> withMdc(Callable<T> work) {
        var copy = MDC.getCopyOfContextMap();
        return () -> {
            if (copy != null) MDC.setContextMap(copy);
            try {
                return work.call();
            } finally {
                MDC.clear();
            }
        };
    }
    // #endregion mdc

    public static void main(String[] args) throws Exception {
        System.out.println("# 1 2 人の受注");
        request("r-101", () -> accept("A001", 3, 10));
        request("r-102", () -> accept("A002", 5, 2));

        System.out.println("# 2 例外の残し方");
        request("r-103", () -> send("A001"));

        System.out.println("# 3 出さないログの手間");
        log.debug("中身: " + new Heavy());
        System.out.println("つなぐ形: 文字にした回数 " + toStringCount);
        toStringCount = 0;
        log.debug("中身: {}", new Heavy());
        System.out.println("{} の形: 文字にした回数 " + toStringCount);

        System.out.println("# 4 別のスレッド");
        try (var pool = Executors.newSingleThreadExecutor()) {
            MDC.put("rid", "r-104");
            pool.submit(() -> { log.info("そのまま渡した"); return null; }).get();
            pool.submit(withMdc(() -> { log.info("写して渡した"); return null; })).get();
            MDC.clear();
        }

        System.out.println("# 5 改行を入れた得意先名");
        String name = "青葉商事\nERROR [r-999] LogDemo - 偽の行";
        log.info("得意先を登録した name={}", name);
        log.info("得意先を登録した name={}", name.replaceAll("\\R", "_"));
    }
}
