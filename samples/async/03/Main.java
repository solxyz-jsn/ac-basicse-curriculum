import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

/** 相手が 10 秒止まった。1,000 件の再送のしかたで、立ち直れるかがどう変わるかを調べる */
public class Main {
    static final int CLIENTS = 1000, DOWN = 10;
    static final int CAPACITY = 150;   // 相手が 1 秒に処理できる数
    static final int COLLAPSE = 300;   // 1 秒にこれを超えて届くと、どれも時間切れになる
    static final int LIMIT = 120;      // 120 秒たっても終わらなければ、あきらめる

    interface Wait { double seconds(int attempt, Random random); }

    public static void main(String[] args) {
        run("1 秒ごとに再送", (n, r) -> 1);
        run("待つ時間を倍にする(1、2、4、8 秒 …)", (n, r) -> Math.pow(2, n - 1));
        run("倍にして、さらにばらけさせる", (n, r) -> Math.pow(2, n - 1) * (1 + r.nextDouble()));
    }

    record Try(double at, int attempt) {}

    // #region run
    static void run(String name, Wait wait) {
        Random random = new Random(1);   // 種を決めて、毎回同じ結果にする
        PriorityQueue<Try> tries = new PriorityQueue<>((a, b) -> Double.compare(a.at(), b.at()));
        for (int i = 0; i < CLIENTS; i++) tries.add(new Try(0, 1));
        int[] arrived = new int[LIMIT];
        int last = 0, total = 0, done = 0;
        while (!tries.isEmpty()) {
            // 同じ 1 秒の間に届いたものを、まとめて見る
            int second = (int) tries.peek().at();
            if (second >= LIMIT) break;
            List<Try> batch = new ArrayList<>();
            while (!tries.isEmpty() && (int) tries.peek().at() == second) batch.add(tries.poll());
            arrived[second] = batch.size();
            total += batch.size();
            int ok = second < DOWN || batch.size() > COLLAPSE ? 0 : Math.min(batch.size(), CAPACITY);
            if (ok > 0) last = second + 1;
            done += ok;
            for (Try t : batch.subList(ok, batch.size())) {   // 失敗したものは、待ってから再送する
                tries.add(new Try(t.at() + wait.seconds(t.attempt(), random), t.attempt() + 1));
            }
        }
        // #endregion run
        int peak = Arrays.stream(arrived, DOWN, arrived.length).max().orElseThrow();
        System.out.println(name + ": 送った回数 " + total + "、復旧した後に 1 秒に届いた最大 " + peak + "、"
                + (done == CLIENTS ? last + " 秒で全部終わった" : LIMIT + " 秒たっても " + (CLIENTS - done) + " 件が残った"));
        System.err.println(Arrays.toString(Arrays.copyOf(arrived, 40)));
    }
}
