import java.util.ArrayDeque;
import java.util.Deque;

/** 注文を次々に処理するアプリのまね。GC のログを見るために動かす */
public class Churn {
    public static void main(String[] args) {
        int keepMb = Integer.getInteger("keep", 20);  // ずっと持っているデータの量
        Deque<byte[]> keep = new ArrayDeque<>();
        for (int i = 0; i < keepMb * 10; i++) keep.add(new byte[100 * 1024]);
        long sum = 0;
        for (int i = 0; i < 20_000; i++) {           // 使い捨てのデータ、合計 2 GB
            byte[] request = new byte[100 * 1024];
            sum += request.length;
        }
        System.out.println("処理した量: " + sum / 1024 / 1024 + " MB、持っている量: " + keep.size() / 10 + " MB");
    }
}
