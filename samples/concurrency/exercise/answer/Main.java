import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** 仕事の側は値を返すだけにし、集計は受け取る側の 1 本のスレッドで行う。共有する変数がない */
public class Main {
    record Slip(int no, String customer, String date, int amount) {}

    record Billing(String customer, int amount) {}

    static final YearMonth TARGET = YearMonth.of(2025, 4);

    public static void main(String[] args) throws InterruptedException {
        Map<String, Integer> totals = new TreeMap<>();
        List<String> errors = new ArrayList<>();
        int processed = 0;

        // 本数は、DB の接続プールの大きさに合わせて決める
        try (ExecutorService pool = Executors.newFixedThreadPool(10)) {
            List<Slip> slips = slips();
            List<Future<Billing>> futures = new ArrayList<>();
            for (Slip slip : slips) {
                futures.add(pool.submit(() -> process(slip)));
            }
            for (int i = 0; i < futures.size(); i++) {
                try {
                    Billing billing = futures.get(i).get();
                    totals.merge(billing.customer(), billing.amount(), Integer::sum);
                    processed++;
                } catch (ExecutionException e) {
                    errors.add(slips.get(i).no() + "(" + e.getCause().getMessage() + ")");
                }
            }
        }

        System.out.println("処理した伝票: " + processed + " 件");
        System.out.println("エラーの伝票: " + errors);
        System.out.println("4 月の請求の合計: " + totals.values().stream().mapToInt(Integer::intValue).sum() + " 円");
        System.out.println("得意先の数: " + totals.values().stream().filter(amount -> amount > 0).count());
        System.out.println(errors.isEmpty() ? "正常終了" : "異常終了");
        // 実際のバッチでは、エラーがあれば System.exit(1) で終わり、ジョブ管理に知らせる
    }

    static Billing process(Slip slip) {
        pause(5);  // DB の読み書きのまね
        LocalDate date;
        try {
            date = LocalDate.parse(slip.date());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("日付が読めない: " + slip.date(), e);
        }
        if (slip.amount() < 0) {
            throw new IllegalArgumentException("金額が負: " + slip.amount());
        }
        return new Billing(slip.customer(), YearMonth.from(date).equals(TARGET) ? slip.amount() : 0);
    }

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
