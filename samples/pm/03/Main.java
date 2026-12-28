import java.util.List;

/** 10 週間、200 人日の計画。5 週目までの進み具合を、2 つの数え方で比べる */
public class Main {
    static final int BUDGET = 200, TASK = 20;              // 全体の予算と、作業 1 件の予算(人日)
    static final int[] SPENT = {22, 45, 70, 96, 124};      // 週ごとの、実際にかかった人日(累計)
    // 作業ごとの、担当者が答えた進み具合(%)。計画では、1 週間に 1 件ずつ終わる
    static final List<int[]> REPORTED = List.of(
            new int[]{90, 100, 100, 100, 100}, new int[]{0, 80, 90, 100, 100}, new int[]{0, 0, 70, 90, 90},
            new int[]{0, 0, 0, 50, 90}, new int[]{0, 0, 0, 0, 60});

    interface Count { double done(int percent); }

    public static void main(String[] args) {
        report("担当者が答えた % で数える", p -> p);
        report("始めたら 50%、終わったら 100% と数える", p -> p == 0 ? 0 : p < 100 ? 50 : 100);
    }

    // #region evm
    static void report(String name, Count count) {
        System.out.println("== " + name);
        for (int week = 1; week <= SPENT.length; week++) {
            int w = week - 1;
            double pv = TASK * week;                                                              // 終わっているはずの量
            double ev = REPORTED.stream().mapToDouble(t -> TASK * count.done(t[w]) / 100).sum();  // 終わった量
            double ac = SPENT[w];                                                                 // かかった量
            double spi = ev / pv, cpi = ev / ac;
            System.out.printf("%d 週目: PV %.0f、EV %.0f、AC %.0f。SPI %.2f、CPI %.2f。このままなら、全部で %.0f 人日%n",
                    week, pv, ev, ac, spi, cpi, BUDGET / cpi);
        }
    }
    // #endregion evm
}
