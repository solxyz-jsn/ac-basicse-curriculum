import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    interface Stock {
        void reserve(int quantity);
        int remaining();
    }

    /** 鍵なし。読んでから書くまでの間に、別のスレッドが割り込める */
    static class NoLock implements Stock {
        private int remaining = 10;

        public void reserve(int quantity) {
            int before = remaining;           // 1. 読む
            slowCheck();                      // 2. 与信の確認など
            remaining = before - quantity;    // 3. 書く
        }

        public int remaining() { return remaining; }
    }

    /** 鍵はあるが、呼び出すたびに別の鍵を作っている */
    static class WrongLock implements Stock {
        private int remaining = 10;

        public void reserve(int quantity) {
            Object lock = new Object();
            synchronized (lock) {
                int before = remaining;
                slowCheck();
                remaining = before - quantity;
            }
        }

        public int remaining() { return remaining; }
    }

    /** 全員が同じ鍵を使う。読むほうも、同じ鍵で守る */
    static class SharedLock implements Stock {
        private final Object lock = new Object();
        private int remaining = 10;

        public void reserve(int quantity) {
            synchronized (lock) {
                int before = remaining;
                slowCheck();
                remaining = before - quantity;
            }
        }

        public int remaining() {
            synchronized (lock) { return remaining; }
        }
    }

    /** 1 つの数を足し引きするだけなら、鍵の代わりに AtomicInteger が使える */
    static class Atomic implements Stock {
        private final AtomicInteger remaining = new AtomicInteger(10);

        public void reserve(int quantity) {
            slowCheck();
            remaining.addAndGet(-quantity);
        }

        public int remaining() { return remaining.get(); }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("在庫 10 個に、3 個と 2 個の注文が同時に来る。正しい残りは 5 個");
        reserveTogether("鍵なし", new NoLock());
        reserveTogether("毎回違う鍵", new WrongLock());
        reserveTogether("同じ鍵", new SharedLock());
        reserveTogether("AtomicInteger", new Atomic());
    }

    static void reserveTogether(String name, Stock stock) throws InterruptedException {
        CountDownLatch start = new CountDownLatch(1);
        Thread a = Thread.ofPlatform().start(() -> { await(start); stock.reserve(3); });
        Thread b = Thread.ofPlatform().start(() -> { await(start); stock.reserve(2); });
        start.countDown();  // 2 本のスレッドを、いっせいに動かす
        a.join();
        b.join();
        int rest = stock.remaining();
        System.out.println(name + ": " + (rest == 5 ? "残り 5 個" : "合わない(片方の注文が消えた)"));
        System.err.println("  残り " + rest + " 個");  // 3 と 2 のどちらが消えるかは、毎回変わる
    }

    /** 時間のかかる確認のまね。割り込まれるすき間を広げて、不具合を起きやすくしている */
    static void slowCheck() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
