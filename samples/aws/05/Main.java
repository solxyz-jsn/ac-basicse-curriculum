import java.util.Arrays;
import java.util.List;

/** CloudWatch のアラームの「M 個 / N 個」と、データがないときの扱いをまねる。AWS にはつながない */
public class Main {
    // #region alarm
    /** 直近 n 個のうち、m 個以上が超えていたら「アラーム」。null は、データが届いていない */
    static String state(List<Integer> values, int limit, int m, int n, String missing, String before) {
        List<Integer> last = values.subList(values.size() - n, values.size());
        if (last.stream().allMatch(v -> v == null)) {
            return switch (missing) {
                case "breaching" -> "アラーム";
                case "notBreaching" -> "OK";
                case "ignore" -> before;                     // 前の状態のまま
                default -> "データ不足";                      // missing(はじめの値)
            };
        }
        long over = last.stream().filter(v -> v != null && v > limit).count();
        return over >= m ? "アラーム" : "OK";
    }
    // #endregion alarm

    public static void main(String[] args) {
        var spike = Arrays.asList(30, 35, 95, 32, 30, 31);
        var long1 = Arrays.asList(30, 35, 92, 95, 96, 97);
        var wave = Arrays.asList(30, 92, 95, 60, 94, 96);
        var dead = Arrays.asList(30, 35, null, null, null, null);
        System.out.println("# 1 CPU 80% を超えたら知らせる(1 分に 1 個)");
        for (int[] mn : new int[][] {{1, 1}, {3, 3}, {3, 5}}) {
            System.out.println("  " + mn[1] + " 個のうち " + mn[0] + " 個: 一瞬だけ=" + ever(spike, mn) + "、続いている="
                    + ever(long1, mn) + "、上がったり下がったり=" + ever(wave, mn));
        }
        System.out.println("# 2 サーバーごと止まり、データが届かなくなった(3 個のうち 3 個)");
        for (String missing : List.of("missing", "ignore", "notBreaching", "breaching")) {
            System.out.println("  " + missing + ": " + state(dead, 80, 3, 3, missing, "OK"));
        }
    }

    /** 6 分の間に、1 回でもアラームになったか */
    static String ever(List<Integer> v, int[] mn) {
        for (int end = mn[1]; end <= v.size(); end++) {
            if (state(v.subList(0, end), 80, mn[0], mn[1], "missing", "OK").equals("アラーム")) return "鳴る";
        }
        return "鳴らない";
    }
}
