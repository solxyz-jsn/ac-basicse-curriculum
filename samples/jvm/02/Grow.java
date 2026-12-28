import java.util.HashMap;
import java.util.Map;

/** 1 秒に 50 件ずつ、検索結果をキャッシュにためていくアプリ。別のターミナルから中を調べる */
public class Grow {
    record SearchResult(String keyword, byte[] rows) {}

    static final Map<String, SearchResult> CACHE = new HashMap<>();

    public static void main(String[] args) throws InterruptedException {
        System.out.println("PID " + ProcessHandle.current().pid() + " で動いています。60 秒で終わります");
        for (int no = 1; no <= 3000; no++) {
            CACHE.put("検索" + no, new SearchResult("検索" + no, new byte[10 * 1024]));
            Thread.sleep(20);
        }
    }
}
