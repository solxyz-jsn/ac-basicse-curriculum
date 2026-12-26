import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 画面が返ってこなくなった受注アプリのまね。要求を受けるスレッドは 5 本 */
public class Hang {
    static final Object rateLock = new Object();

    public static void main(String[] args) throws InterruptedException {
        int[] number = {1};
        ExecutorService web = Executors.newFixedThreadPool(5, task -> {
            Thread thread = new Thread(task, "web-" + number[0]++);
            thread.setDaemon(true);
            return thread;
        });
        for (int i = 0; i < 20; i++) web.submit(Hang::showOrder);
        System.out.println("PID " + ProcessHandle.current().pid() + " で動いています。30 秒で終わります");
        Thread.sleep(30_000);
    }

    static void showOrder() {
        currentRate();
    }

    static double currentRate() {
        synchronized (rateLock) {
            return callRateApi();  // 鍵を持ったまま、外部の返事を待っている
        }
    }

    static double callRateApi() {
        try {
            Thread.sleep(60_000);  // 相手が返事をしない
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return 150.0;
    }
}
