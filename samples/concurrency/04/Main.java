import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) throws Exception {
        hiddenState();
        System.out.println("8 本のスレッドで、日付の変換を 80,000 回");
        System.out.println("  SimpleDateFormat を共有: おかしな結果が" + (brokenWithOldFormat() ? "出た" : "出なかった"));
        System.out.println("  DateTimeFormatter を共有: おかしな結果が" + (brokenWithNewFormat() ? "出た" : "出なかった"));
        singletonField();
        concurrentMap();
    }

    /** 読むだけのつもりの format が、部品の中の日付を書き換えている */
    static void hiddenState() throws ParseException {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        format.setTimeZone(TimeZone.getTimeZone("Asia/Tokyo"));
        format.parse("2025-01-31");
        System.out.println("parse の後の、部品の中の月: " + (format.getCalendar().get(java.util.Calendar.MONTH) + 1));
        format.format(new java.util.Date(0));  // 1970-01-01
        System.out.println("format の後の、部品の中の年: " + format.getCalendar().get(java.util.Calendar.YEAR));
    }

    static boolean brokenWithOldFormat() {
        SimpleDateFormat shared = new SimpleDateFormat("yyyy-MM-dd");
        return manyTimes(text -> shared.format(shared.parse(text)));
    }

    static boolean brokenWithNewFormat() {
        DateTimeFormatter shared = DateTimeFormatter.ofPattern("uuuu-MM-dd");
        return manyTimes(text -> LocalDate.parse(text, shared).format(shared));
    }

    interface RoundTrip { String apply(String text) throws Exception; }

    /** 文字列 → 日付 → 文字列 と変換し、元に戻らないか、例外が出たものを数える */
    static boolean manyTimes(RoundTrip roundTrip) {
        AtomicInteger broken = new AtomicInteger();
        try (var pool = Executors.newFixedThreadPool(8)) {
            for (int t = 0; t < 8; t++) {
                String text = "2025-0" + (t + 1) + "-15";
                pool.submit(() -> {
                    for (int i = 0; i < 10_000; i++) {
                        try {
                            if (!roundTrip.apply(text).equals(text)) broken.incrementAndGet();
                        } catch (Exception e) {
                            broken.incrementAndGet();
                        }
                    }
                });
            }
        }
        System.err.println("  おかしな結果 " + broken + " 件");
        return broken.get() > 0;
    }

    /** Spring の @Service は、全員で 1 つ。フィールドに利用者ごとの値を置くと混ざる */
    static class OrderService {
        private String loginUser;

        String order(String user, CountDownLatch mine, CountDownLatch other) {
            loginUser = user;
            mine.countDown();
            await(other);  // DB を呼んでいる間に、もう 1 人が来た
            return user + " の注文の登録者: " + loginUser;
        }
    }

    static void singletonField() throws Exception {
        OrderService service = new OrderService();
        CountDownLatch satoIn = new CountDownLatch(1);
        CountDownLatch suzukiIn = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var sato = pool.submit(() -> service.order("佐藤", satoIn, suzukiIn));
            var suzuki = pool.submit(() -> {
                await(satoIn);
                return service.order("鈴木", suzukiIn, satoIn);
            });
            System.out.println(sato.get());
            System.out.println(suzuki.get());
        }
    }

    /** スレッドセーフな Map でも、「見てから入れる」を 2 回に分けると漏れる */
    static void concurrentMap() throws Exception {
        Map<String, Integer> split = new ConcurrentHashMap<>();
        Map<String, Integer> merged = new ConcurrentHashMap<>();
        CountDownLatch bothRead = new CountDownLatch(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (int i = 0; i < 2; i++) {
                pool.submit(() -> {
                    int before = split.getOrDefault("P001", 0);
                    bothRead.countDown();
                    await(bothRead);  // 2 人とも 0 を読んだところ
                    split.put("P001", before + 1);
                    merged.merge("P001", 1, Integer::sum);
                });
            }
        }
        System.out.println("get と put に分けた件数: " + split.get("P001"));
        System.out.println("merge で足した件数: " + merged.get("P001"));
    }

    static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
