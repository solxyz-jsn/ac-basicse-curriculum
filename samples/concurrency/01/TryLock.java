import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/** 2 つの倉庫の間で、互いに逆向きの移動を同時に行う。鍵を取る順が逆になり、両方が待つ */
public class TryLock {
    record Warehouse(String name, ReentrantLock lock) {}

    static final Warehouse TOKYO = new Warehouse("東京", new ReentrantLock());
    static final Warehouse OSAKA = new Warehouse("大阪", new ReentrantLock());
    static final CountDownLatch bothHaveOne = new CountDownLatch(2);

    public static void main(String[] args) throws InterruptedException {
        Thread a = Thread.ofPlatform().start(() -> move(TOKYO, OSAKA));
        Thread b = Thread.ofPlatform().start(() -> move(OSAKA, TOKYO));
        a.join();
        b.join();
        System.out.println("終わりました");
    }

    static void move(Warehouse from, Warehouse to) {
        from.lock().lock();
        try {
            bothHaveOne.countDown();
            bothHaveOne.await();  // 2 人とも 1 つ目の鍵を持つまで進まない
            // lock() なら、ここで永久に待つ。tryLock なら、あきらめて戻れる
            if (!to.lock().tryLock(1, TimeUnit.SECONDS)) {
                System.out.println(to.name() + "の鍵が、1 秒待っても取れない");
                Thread.sleep(500);  // 相手もあきらめるのを待つ(動きを毎回同じにするため)
                return;
            }
            try {
                System.out.println(from.name() + " → " + to.name());
            } finally {
                to.lock().unlock();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            from.lock().unlock();
        }
    }
}
