import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.params.SetParams;

/** 商品の価格を、DB(まね)から読み、Redis に 60 秒だけ置く */
public class Cache {
    static final RedisClient redis = RedisClient.create("127.0.0.1", 16379);
    static final Map<String, String> db = new ConcurrentHashMap<>(Map.of("P001", "1200"));
    static final AtomicInteger dbReads = new AtomicInteger();

    // #region aside
    /** あれば使う。なければ DB から読んで、期限を付けて置く */
    static String price(String id) {
        String cached = redis.get("price:" + id);
        if (cached != null) return cached;
        String value = readDb(id);
        redis.set("price:" + id, value, SetParams.setParams().ex(60));
        return value;
    }

    /** 価格を変えたら、キャッシュは書き換えずに消す。次に読む人が、新しい値を置く */
    static void change(String id, String value) {
        db.put(id, value);
        redis.del("price:" + id);
    }
    // #endregion aside

    // #region lock
    /** なかったとき、DB を読みに行くのは 1 人だけにする。ほかの人は、置かれるのを待つ */
    static String priceOneReader(String id) {
        for (int i = 0; i < 100; i++) {
            String cached = redis.get("price:" + id);
            if (cached != null) return cached;
            // NX: まだないときだけ置ける。5 秒で自動的に消えるので、途中で落ちても残らない
            if (redis.set("lock:" + id, "1", SetParams.setParams().nx().ex(5)) != null) {
                return price(id);
            }
            sleep(50);
        }
        return readDb(id);   // 待っても置かれなければ、自分で読む
    }
    // #endregion lock

    public static void main(String[] args) throws Exception {
        System.out.println("1 回目 " + price("P001") + "、2 回目 " + price("P001") + "。DB を読んだ回数 " + dbReads);

        db.put("P001", "980");
        System.out.println("DB だけを 980 に変えた: 画面には " + price("P001"));
        change("P001", "980");
        System.out.println("キャッシュも消した: 画面には " + price("P001"));

        System.out.println("期限が切れた瞬間に、50 人が来た。DB を読んだ回数: 工夫なし " + rush(Cache::price)
                + "、1 人だけが読む " + rush(Cache::priceOneReader));
        redis.close();
    }

    static int rush(Function<String, String> read) throws Exception {
        redis.del("price:P001", "lock:P001");
        dbReads.set(0);
        CountDownLatch start = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(50)) {
            for (int i = 0; i < 50; i++) {
                pool.submit(() -> { start.await(); return read.apply("P001"); });
            }
            start.countDown();
        }
        return dbReads.get();
    }

    static String readDb(String id) {
        dbReads.incrementAndGet();
        sleep(500);   // 重い SQL のつもり
        return db.get(id);
    }

    static void sleep(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
