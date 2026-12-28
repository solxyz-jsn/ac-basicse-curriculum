import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** 同じ処理を繰り返し、GC の後に残る量を測る。増え続けるものが、メモリリーク */
public class Main {
    record GoodKey(String customer, String month) {}

    /** equals と hashCode がないキー。同じ得意先でも、毎回違うキーになる */
    static class BadKey {
        final String customer;
        final String month;
        BadKey(String customer, String month) {
            this.customer = customer;
            this.month = month;
        }
    }

    static final Map<String, byte[]> byRequest = new HashMap<>();
    static final Map<BadKey, byte[]> badKey = new HashMap<>();
    static final Map<GoodKey, byte[]> goodKey = new HashMap<>();
    static final Map<String, byte[]> limited = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, byte[]> eldest) {
            return size() > 20;  // 20 件を超えたら、使っていないものから捨てる
        }
    };

    interface Request { void handle(int no); }

    public static void main(String[] args) {
        // 要求 300 件ごとに、GC の後に残った量を測る。1 件の結果は約 100 KB、得意先は 20 社
        measure("要求の番号をキーにして、捨てない", no -> byRequest.put("R" + no, result()));
        measure("equals のないキー             ", no -> badKey.put(new BadKey("C" + no % 20, "2025-04"), result()));
        measure("得意先と月をキーにする        ", no -> goodKey.put(new GoodKey("C" + no % 20, "2025-04"), result()));
        measure("20 件までの上限を付ける       ", no -> limited.put("R" + no, result()));
        System.out.println("badKey の件数 " + badKey.size() + " / goodKey の件数 " + goodKey.size());
    }

    static byte[] result() { return new byte[100 * 1024]; }

    static void measure(String name, Request request) {
        long base = usedAfterGc();
        StringBuilder line = new StringBuilder(name);
        int no = 0;
        for (int round = 1; round <= 3; round++) {
            for (int i = 0; i < 300; i++) request.handle(no++);
            line.append(" → ").append(Math.round((usedAfterGc() - base) / 1024.0 / 1024 / 10) * 10).append(" MB");
        }
        System.out.println(line);
    }

    static long usedAfterGc() {
        System.gc();
        return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
    }
}
