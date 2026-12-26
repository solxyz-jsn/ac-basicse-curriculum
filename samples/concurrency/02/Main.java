import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Main {
    static final List<String> CUSTOMERS = List.of("C001", "C002", "C003", "C004", "C005", "C006");

    public static void main(String[] args) throws InterruptedException {
        System.out.println("== 1. submit して、結果を見ない");
        fireAndForget();
        System.out.println("== 2. Future の結果を、1 件ずつ受け取る");
        collectResults();
        System.out.println("== 3. 商品画面: 3 つの問い合わせを同時に出す");
        productPage();
    }

    /** 請求書を 1 件作る。C003 だけ、締め日が登録されていない */
    static String createInvoice(String customer) {
        pause(50);
        if (customer.equals("C003")) {
            throw new IllegalStateException("締め日が未登録: " + customer);
        }
        return customer + ".pdf";
    }

    static void fireAndForget() {
        try (ExecutorService pool = Executors.newFixedThreadPool(3)) {
            for (String customer : CUSTOMERS) {
                pool.submit(() -> createInvoice(customer));  // 例外は Future の中に入ったまま
            }
        }  // すべて終わるまで、ここで待つ
        System.out.println("正常終了");
    }

    static void collectResults() throws InterruptedException {
        List<String> created = new ArrayList<>();
        List<String> failed = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(3)) {
            Map<String, Future<String>> futures = new LinkedHashMap<>();
            for (String customer : CUSTOMERS) {
                futures.put(customer, pool.submit(() -> createInvoice(customer)));
            }
            for (var entry : futures.entrySet()) {
                try {
                    created.add(entry.getValue().get());
                } catch (ExecutionException e) {  // 元の例外は getCause に入っている
                    failed.add(entry.getKey() + "(" + e.getCause().getMessage() + ")");
                }
            }
        }
        System.out.println("作成 " + created.size() + " 件 / 失敗 " + failed.size() + " 件 " + failed);
        System.out.println(failed.isEmpty() ? "正常終了" : "異常終了(終了コード 1 にする)");
    }

    static void productPage() {
        long start = System.nanoTime();
        try (ExecutorService pool = Executors.newFixedThreadPool(3)) {
            CompletableFuture<String> name = CompletableFuture.supplyAsync(() -> fetch("ノート PC", 300), pool);
            CompletableFuture<String> stock = CompletableFuture.supplyAsync(() -> fetch("在庫 12", 300), pool);
            // おすすめは、遅い。0.5 秒で打ち切り、空のまま画面を出す
            CompletableFuture<String> recommend = CompletableFuture.supplyAsync(() -> fetch("マウス", 1000), pool)
                    .completeOnTimeout("(おすすめなし)", 500, TimeUnit.MILLISECONDS);

            String page = name.thenCombine(stock, (n, s) -> n + " / " + s)
                    .thenCombine(recommend, (ns, r) -> ns + " / " + r)
                    .join();
            long millis = (System.nanoTime() - start) / 1_000_000;
            System.out.println(page);
            System.out.println("順番に呼べば 1.6 秒。0.9 秒以内に返せたか: " + (millis < 900));
            System.err.println("  " + millis + " ミリ秒");
        }
    }

    static String fetch(String result, long millis) {
        pause(millis);
        return result;
    }

    static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
