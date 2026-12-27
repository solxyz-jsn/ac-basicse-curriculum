import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** オプションを変えて別の JVM を起動し、実際に決まった値を読む */
public class Main {
    /** コンテナのメモリに、ヒープ以外も含めて収まるかを見積もる(単位は MB) */
    record MemoryPlan(int container, int heapPercent, int metaspace, int codeCache, int threads) {
        int heap() { return container * heapPercent / 100; }
        int total() { return heap() + metaspace + codeCache + threads; }  // スタックは 1 本 1 MB とする
        boolean fits() { return total() <= container; }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("== メモリ 2 GB の環境で、JVM が決める値");
        show("指定なし", "-XX:MaxRAM=2g");
        show("割合を 70% に", "-XX:MaxRAM=2g", "-XX:MaxRAMPercentage=70");
        show("-Xmx も書く", "-XX:MaxRAM=2g", "-XX:MaxRAMPercentage=70", "-Xmx1g");
        show("CPU が 1 つ", "-XX:MaxRAM=2g", "-XX:ActiveProcessorCount=1");

        System.out.println("== 2 GB のコンテナに、全部が収まるか");
        for (int percent : List.of(80, 70, 60, 50)) {
            MemoryPlan plan = new MemoryPlan(2048, percent, 256, 240, 200);
            System.out.println("ヒープ " + percent + "%: " + plan.heap() + " + ほか " + (plan.total() - plan.heap())
                    + " = " + plan.total() + " MB → " + (plan.fits() ? "収まる" : "あふれることがある"));
        }
    }

    static void show(String name, String... options) throws IOException, InterruptedException {
        Map<String, String> flags = flags(options);
        String gc = flags.entrySet().stream()
                .filter(f -> f.getKey().matches("Use(G1|Serial|Parallel|Z)GC") && f.getValue().equals("true"))
                .map(f -> f.getKey().substring(3)).findFirst().orElse("?");
        long heapMb = Long.parseLong(flags.get("MaxHeapSize")) / 1024 / 1024;
        String heap = List.of(options).contains("-XX:MaxRAMPercentage=70") && !List.of(options).contains("-Xmx1g")
                ? "約 " + Math.round(heapMb / 1024.0 * 10) / 10.0 + " GB" : heapMb + " MB";
        System.out.println(name + ": ヒープの上限 " + heap + "、" + gc
                + "、OOM でダンプを残すか " + flags.get("HeapDumpOnOutOfMemoryError"));
    }

    /** java -XX:+PrintFlagsFinal -version の出力を読む */
    static Map<String, String> flags(String... options) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>(List.of(System.getProperty("java.home") + "/bin/java"));
        command.addAll(List.of(options));
        command.addAll(List.of("-XX:+PrintFlagsFinal", "-version"));
        Process process = new ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.DISCARD).start();
        Map<String, String> flags = new TreeMap<>();
        for (String line : process.inputReader().lines().toList()) {
            String[] parts = line.trim().split("\\s+");
            if (parts.length >= 4 && parts[2].equals("=")) flags.put(parts[1], parts[3]);
        }
        process.waitFor();
        return flags;
    }
}
