import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.util.ArrayList;
import java.util.List;

/** G1 で動かす(1 ファイルのプログラムは、java -XX:+UseG1GC Main.java で GC を選べる) */
public class Main {
    static final int MB = 1024 * 1024;

    public static void main(String[] args) {
        System.gc();
        long base = usedMb();

        // 1. 使い捨て: 1 件処理するごとに、データを捨てる
        for (int i = 0; i < 1000; i++) {
            byte[] row = new byte[100 * 1024];
            row[0] = 1;
        }
        System.gc();
        System.out.println("100 MB 分を使い捨てた後、残っているのは約 " + round(usedMb() - base) + " MB");

        // 2. 持ち続ける: 1,000 件をリストにためてから処理する
        List<byte[]> rows = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            rows.add(new byte[100 * 1024]);
        }
        System.gc();
        System.out.println("100 MB 分をリストにためた後、残っているのは約 " + round(usedMb() - base) + " MB");

        // 3. リストを手放す
        rows = null;
        System.gc();
        System.out.println("リストを手放した後、残っているのは約 " + round(usedMb() - base) + " MB");

        System.err.println("メモリの区画:");
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            System.err.println("  " + pool.getName() + " (" + pool.getType() + ") " + pool.getUsage().getUsed() / MB + " MB");
        }
        Runtime runtime = Runtime.getRuntime();
        System.err.println("ヒープの上限 " + runtime.maxMemory() / MB + " MB");
    }

    static long usedMb() {
        return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed() / MB;
    }

    /** 毎回少し変わるので、10 MB 単位に丸める */
    static long round(long mb) {
        return Math.round(mb / 10.0) * 10;
    }
}
