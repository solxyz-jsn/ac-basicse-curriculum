import java.util.List;

/** ECS のサービスが、動かす数を決める範囲(minimumHealthyPercent と maximumPercent)をまねる。AWS にはつながない */
public class Main {
    // #region range
    /** 入れ替えの間に、少なくとも動いている数(切り上げ)と、多くても動いている数(切り捨て) */
    static int least(int want, int minPercent) { return (want * minPercent + 99) / 100; }
    static int most(int want, int maxPercent) { return want * maxPercent / 100; }

    /** 古いものを新しいものに、範囲の中で入れ替えていく */
    static String roll(int want, int minPercent, int maxPercent) {
        int low = least(want, minPercent), high = most(want, maxPercent), old = want, fresh = 0;
        var log = new StringBuilder("古 " + old + " 新 " + fresh);
        while (old > 0 || fresh < want) {
            int start = Math.min(want - fresh, high - old - fresh);   // 上限まで、新しいものを足す
            int stop = Math.min(old, old + fresh - low);              // 下限まで、古いものを止める
            if (start > 0) fresh += start;
            else if (stop > 0) old -= stop;
            else return log + " → 進めない(足す余地も、止める余地もない)";
            log.append(" → 古 ").append(old).append(" 新 ").append(fresh);
        }
        return log.toString();
    }
    // #endregion range

    public static void main(String[] args) {
        for (int[] p : List.of(new int[] {100, 200}, new int[] {50, 100}, new int[] {100, 150}, new int[] {100, 100})) {
            System.out.println("2 台、最少 " + p[0] + "%、最多 " + p[1] + "%: 動く数は " + least(2, p[0]) + " から " + most(2, p[1]));
            System.out.println("    " + roll(2, p[0], p[1]));
        }
    }
}
