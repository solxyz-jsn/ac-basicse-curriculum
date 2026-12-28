import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 待たずに計算だけをする仕事は、仮想スレッドにしても速くならない */
public class Cpu {
    static final int TASKS = 200;
    static volatile long sink;

    public static void main(String[] args) {
        int cores = Runtime.getRuntime().availableProcessors();
        measure("準備運動", Executors.newFixedThreadPool(cores));  // JIT コンパイルを済ませる
        measure("CPU の数(" + cores + ")のプール", Executors.newFixedThreadPool(cores));
        measure("仮想スレッド", Executors.newVirtualThreadPerTaskExecutor());
    }

    static void measure(String name, ExecutorService executor) {
        long start = System.nanoTime();
        try (executor) {
            for (int i = 0; i < TASKS; i++) {
                int seed = i;
                executor.submit(() -> {
                    long x = seed;
                    for (int n = 0; n < 20_000_000; n++) x = x * 31 + n;
                    sink = x;
                });
            }
        }
        System.out.println(name + ": " + (System.nanoTime() - start) / 1_000_000 + " ミリ秒");
    }
}
