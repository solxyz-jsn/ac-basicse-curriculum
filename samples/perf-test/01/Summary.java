import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** JMeter の結果(1 回 1 行の CSV)を読み、目標と比べる。使い方: java Summary.java result.jtl */
public class Summary {
    public static void main(String[] args) throws Exception {
        List<String> lines = Files.readAllLines(Path.of(args[0]));
        List<String> head = List.of(lines.get(0).split(","));
        int elapsed = head.indexOf("elapsed"), success = head.indexOf("success"), code = head.indexOf("responseCode");
        List<String[]> rows = lines.stream().skip(1).map(line -> line.split(",", -1)).toList();

        int[] times = rows.stream().mapToInt(r -> Integer.parseInt(r[elapsed])).sorted().toArray();
        double average = java.util.Arrays.stream(times).average().orElseThrow();
        int p95 = times[(int) Math.ceil(times.length * 0.95) - 1];
        long failed = rows.stream().filter(r -> r[success].equals("false")).count();
        long not200 = rows.stream().filter(r -> !r[code].equals("200")).count();

        System.out.println("回数: " + rows.size());
        System.out.println("平均が 300 ミリ秒以内: " + (average <= 300 ? "○" : "×"));
        System.out.println("95% が 300 ミリ秒以内: " + (p95 <= 300 ? "○" : "×"));
        System.out.println("200 以外の返事: " + not200 + " 回");
        System.out.println("中身がおかしい返事: " + failed + " 回(" + failed * 100 / rows.size() + "%)");
        System.err.printf("平均 %.0f ミリ秒、95%% は %d ミリ秒以内、最大 %d ミリ秒%n", average, p95, times[times.length - 1]);
    }
}
