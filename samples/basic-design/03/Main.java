import java.util.List;

/** 非機能の「数字」を、業務の言葉から計算する */
public class Main {
    public static void main(String[] args) {
        // #region availability
        System.out.println("# 稼働率と、1 年で止まってよい時間");
        for (double rate : List.of(99.0, 99.5, 99.9, 99.99)) {
            double minutes = (100 - rate) / 100 * 365 * 24 * 60;
            System.out.printf("%.2f%%: %s(1 か月なら %s)%n", rate, time(minutes), time(minutes / 12));
        }
        // #endregion availability

        // #region series
        System.out.println("# 部品を並べると");
        double web = 0.995;
        double ap = 0.995;
        double db = 0.995;
        System.out.printf("1 台ずつ直列: %.2f%%%n", web * ap * db * 100);
        double two = 1 - (1 - 0.995) * (1 - 0.995);
        System.out.printf("それぞれ 2 台にする: %.4f%%%n", two * two * two * 100);
        System.out.printf("DB だけ 1 台のまま: %.2f%%%n", two * two * db * 100);
        // #endregion series

        // #region peak
        System.out.println("# 1 秒に何件来るか");
        int ordersPerDay = 10_000;
        double perSecond = ordersPerDay / (8.0 * 3600);
        System.out.printf("8 時間で平均すると: 毎秒 %.2f 件%n", perSecond);
        double peak = ordersPerDay * 0.3 / 3600;
        System.out.printf("締め切り前の 1 時間に 3 割が来ると: 毎秒 %.2f 件%n", peak);
        System.out.printf("1 件の登録で 5 回呼び出すと: 毎秒 %.1f 回%n", peak * 5);
        // #endregion peak

        // #region volume
        System.out.println("# 5 年分のデータ");
        long rows = ordersPerDay * 245L * 5;
        System.out.printf("受注 %,d 件、明細(1 件に 3 行) %,d 件%n", rows, rows * 3);
        // #endregion volume
    }

    static String time(double minutes) {
        if (minutes < 60) {
            return String.format("%.0f 分", minutes);
        }
        return String.format("%.1f 時間", minutes / 60);
    }
}
