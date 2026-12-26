import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** 請求の夜間バッチ。1 件ずつの処理が遅いので、前任者がスレッドで並列にした */
public class Main {
    record Slip(int no, String customer, String date, int amount) {}

    static final SimpleDateFormat DATE = new SimpleDateFormat("yyyy-MM-dd");
    static final Map<String, Integer> totals = new HashMap<>();
    static final List<Integer> errors = new ArrayList<>();
    static int processed;

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newCachedThreadPool();
        for (Slip slip : slips()) {
            pool.submit(() -> process(slip));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.SECONDS);

        System.out.println("処理した伝票: " + processed + " 件");
        System.out.println("エラーの伝票: " + errors);
        System.out.println("4 月の請求の合計: " + totals.values().stream().mapToInt(Integer::intValue).sum() + " 円");
        System.out.println("得意先の数: " + totals.size());
        System.out.println("正常終了");
    }

    static void process(Slip slip) {
        pause(5);  // DB の読み書きのまね
        String month;
        try {
            month = DATE.format(DATE.parse(slip.date())).substring(0, 7);
        } catch (java.text.ParseException e) {
            errors.add(slip.no());
            return;
        }
        if (slip.amount() < 0) {
            throw new IllegalArgumentException("金額が負: " + slip.no());
        }
        if (month.equals("2025-04")) {
            totals.put(slip.customer(), totals.getOrDefault(slip.customer(), 0) + slip.amount());
        }
        processed++;
    }

    /** 伝票 2,000 件。日付が読めないもの 2 件と、金額が負のもの 1 件が混ざっている */
    static List<Slip> slips() {
        List<Slip> slips = new ArrayList<>();
        for (int no = 1; no <= 2000; no++) {
            String customer = "C%03d".formatted(no % 40 + 1);
            String date = no % 4 == 0 ? "2025-03-31" : "2025-04-%02d".formatted(no % 28 + 1);
            int amount = 1000 + no % 7 * 100;
            if (no == 500 || no == 1500) date = "未定";
            if (no == 777) amount = -1000;
            slips.add(new Slip(no, customer, date, amount));
        }
        return slips;
    }

    static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
