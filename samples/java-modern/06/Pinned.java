import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/** synchronized の中で待つと、JDK 21〜23 では OS のスレッドをつかんだままになる。JDK 24 からは空ける */
public class Pinned {
    static final AtomicInteger running = new AtomicInteger();
    static final AtomicInteger peak = new AtomicInteger();

    public static void main(String[] args) {
        run("synchronized の中で待つ", () -> {
            Object lock = new Object();  // 仕事ごとに別のロック。取り合いは起きない
            synchronized (lock) {
                callApi();
            }
        });
        run("ReentrantLock の中で待つ", () -> {
            ReentrantLock lock = new ReentrantLock();
            lock.lock();
            try {
                callApi();
            } finally {
                lock.unlock();
            }
        });
    }

    static void run(String name, Runnable task) {
        peak.set(0);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 20; i++) {
                executor.submit(task);
            }
        }
        System.out.println(name + ": 同時に最大 " + peak.get() + " 件");
    }

    static void callApi() {
        peak.accumulateAndGet(running.incrementAndGet(), Math::max);
        try {
            Thread.sleep(Duration.ofMillis(100));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            running.decrementAndGet();
        }
    }
}
