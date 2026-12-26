/** ALB の生き死にの確認と、DNS の切り替えにかかる時間を、1 秒ずつ進めて数える。AWS の決まりをまねたもの */
public class Main {
    // #region check
    /** 確認した直後(61 秒)に AP が止まった。外されるまでの秒数を返す */
    static int untilUnhealthy(int interval, int unhealthyCount) {
        int down = 61, fail = 0;
        for (int t = 0; ; t++) {
            if (t == 0 || t % interval != 0) continue;       // 確認する時刻ではない
            fail = t >= down ? fail + 1 : 0;                 // 続けて失敗した回数
            if (fail == unhealthyCount) return t - down;
        }
    }
    /** 確認した直後(61 秒)に AP が戻った。また送られるまでの秒数を返す */
    static int untilHealthy(int interval, int healthyCount) {
        int up = 61, ok = 0;
        for (int t = 0; ; t++) {
            if (t == 0 || t % interval != 0) continue;
            ok = t >= up ? ok + 1 : 0;
            if (ok == healthyCount) return t - up;
        }
    }
    // #endregion check

    public static void main(String[] args) {
        System.out.println("# 1 2 台のうち、1 台が、確認の直後に止まった(1 秒に 10 件、半分ずつ送る)");
        int[][] settings = {{30, 2, 5}, {10, 2, 2}, {5, 2, 2}};
        for (int[] s : settings) {
            int out = untilUnhealthy(s[0], s[1]);
            System.out.println("  " + s[0] + " 秒おき、" + s[1] + " 回失敗で外す: " + out + " 秒で外れる。失敗 " + out * 5
                    + " 件。戻るときは " + s[2] + " 回成功で " + untilHealthy(s[0], s[2]) + " 秒");
        }
        System.out.println("# 2 DNS の行き先を変えた。前の答えを覚えている人は、いつまで古い所へ行くか");
        for (int ttl : new int[] {300, 60}) {
            StringBuilder b = new StringBuilder();
            for (int asked : new int[] {290, 150, 10}) {     // 変える何秒前に調べたか
                b.append(" ").append(asked).append(" 秒前に調べた人は ").append(Math.max(0, ttl - asked)).append(" 秒後まで。");
            }
            System.out.println("  TTL " + ttl + " 秒:" + b);
        }
    }
}
