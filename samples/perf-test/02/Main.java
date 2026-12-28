import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 目標値の計算と、平均・95 パーセンタイル、負荷のかけ方の違い。時計は計算の中で進めるので、結果は毎回同じ */
public class Main {
    public static void main(String[] args) {
        System.out.println("== 業務の量から、目標を決める");
        // 1 日 12,000 件の受注。締め切り前の 1 時間に 25% が集まる。1 件で画面を 6 回開く
        double perSecond = 12_000 * 0.25 / 3600;
        double requests = perSecond * 6;
        System.out.printf("受注 %.2f 件 / 秒 → 要求 %.1f 回 / 秒。2 倍の余裕で %.0f 回 / 秒%n", perSecond, requests, requests * 2);
        System.out.printf("必要な利用者の数: %.0f 人(応答 1 秒 + 考える時間 14 秒)%n", users(requests * 2, 1, 14));
        System.out.printf("考える時間を 0 にすると: %.0f 人で同じ量になる(実際の使われ方と違う)%n", users(requests * 2, 1, 0));

        System.out.println("== 平均と 95 パーセンタイル");
        int[] times = new int[100];
        for (int i = 0; i < 100; i++) times[i] = i < 92 ? 400 : 9000;   // 100 回のうち 8 回だけ 9 秒
        show("100 回のうち 8 回が 9 秒", times);

        System.out.println("== サーバーが 10 秒止まったとき");
        show("返事を待ってから次を送る(1 人)", closed());
        show("1 秒に 1 回、必ず送る", open());
    }

    // #region users
    /** 同時に使う人数 = 1 秒あたりの回数 ×(応答時間 + 考える時間)。リトルの法則 */
    static double users(double perSecond, double response, double think) {
        return Math.ceil(perSecond * (response + think));
    }

    /** 小さい順に並べて、p% 目の値 */
    static int percentile(int[] times, int p) {
        int[] sorted = times.clone();
        Arrays.sort(sorted);
        return sorted[(int) Math.ceil(sorted.length * p / 100.0) - 1];
    }
    // #endregion users

    // #region model
    /** サーバーは 0.2 秒で返す。ただし、20 秒目から 30 秒目まで止まり、来た要求は 30 秒目まで待つ */
    static int respond(int at) {
        int start = at >= 20_000 && at < 30_000 ? 30_000 : at;
        return start + 200 - at;
    }

    /** 1 人が、返事を受け取って 0.8 秒休んでから、次を送る。止まっている間は、送るのも止まる */
    static int[] closed() {
        List<Integer> times = new ArrayList<>();
        for (int at = 0; at < 60_000; at += times.getLast() + 800) times.add(respond(at));
        return times.stream().mapToInt(i -> i).toArray();
    }

    /** 利用者は、サーバーの都合を知らない。止まっていても、1 秒ごとに来る */
    static int[] open() {
        List<Integer> times = new ArrayList<>();
        for (int at = 0; at < 60_000; at += 1000) times.add(respond(at));
        return times.stream().mapToInt(i -> i).toArray();
    }
    // #endregion model

    static void show(String name, int[] times) {
        System.out.printf("%s: %d 回。平均 %.0f ミリ秒、95%% は %d ミリ秒以内、最大 %d ミリ秒%n", name, times.length,
                Arrays.stream(times).average().orElseThrow(), percentile(times, 95), Arrays.stream(times).max().orElseThrow());
    }
}
