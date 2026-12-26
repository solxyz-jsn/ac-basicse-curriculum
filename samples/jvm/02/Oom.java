import java.util.HashMap;
import java.util.Map;

/** 検索結果をキャッシュに入れ続け、OutOfMemoryError を起こす */
public class Oom {
    record SearchResult(String keyword, byte[] rows) {}

    static final Map<String, SearchResult> CACHE = new HashMap<>();

    public static void main(String[] args) {
        for (int no = 1; ; no++) {
            CACHE.put("検索" + no, new SearchResult("検索" + no, new byte[100 * 1024]));
        }
    }
}
