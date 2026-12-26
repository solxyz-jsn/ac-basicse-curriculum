import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** 2 つの方法で見積もる。過去の案件の数字は、教材用に作ったもの */
public class Main {
    // #region fp
    enum Kind {
        EI("外部入力", 3, 4, 6), EO("外部出力", 4, 5, 7), EQ("外部照会", 3, 4, 6),
        ILF("内部論理ファイル", 7, 10, 15), EIF("外部インタフェースファイル", 5, 7, 10);

        final String label;
        final int[] weight;   // 複雑さが、低、中、高のときの点数

        Kind(String label, int... weight) { this.label = label; this.weight = weight; }
    }

    record Function(String name, Kind kind, int level) {}

    static final List<Function> FUNCTIONS = List.of(
            new Function("受注の登録", Kind.EI, 2), new Function("受注の変更", Kind.EI, 1), new Function("受注の取消", Kind.EI, 0),
            new Function("受注の一覧", Kind.EQ, 1), new Function("受注の詳細", Kind.EQ, 0),
            new Function("月次の売上集計表", Kind.EO, 2), new Function("納品書", Kind.EO, 1),
            new Function("受注", Kind.ILF, 1), new Function("顧客", Kind.ILF, 0),
            new Function("商品(他システムが管理)", Kind.EIF, 0));
    // #endregion fp

    public static void main(String[] args) {
        System.out.println("== 機能の数から(FP 法)");
        int total = 0;
        for (Function f : FUNCTIONS) {
            int point = f.kind().weight[f.level()];
            total += point;
            System.out.println(f.name() + ": " + f.kind().label + "・" + List.of("低", "中", "高").get(f.level()) + " = " + point);
        }
        System.out.println("合計 " + total + " FP");
        // 自分たちの過去の案件: 1 人月で作れた FP
        Map<String, Double> past = new java.util.TreeMap<>(Map.of("案件 1(似た業務)", 11.0, "案件 2(初めての技術)", 7.0, "案件 3(似た業務)", 12.5));
        for (var p : past.entrySet()) {
            System.out.printf("%s は 1 人月で %.1f FP → %.1f 人月%n", p.getKey(), p.getValue(), total / p.getValue());
        }

        System.out.println("== 作業を積み上げて(幅で見積もる。人日)");
        simulate();
    }

    // #region range
    record Work(String name, int best, int likely, int worst) {}

    static final List<Work> WORKS = List.of(
            new Work("画面", 20, 25, 50), new Work("DB", 8, 10, 20), new Work("帳票", 10, 15, 40),
            new Work("他システムとの連携", 10, 20, 60), new Work("テスト", 25, 30, 55));

    /** 作業ごとに、幅の中からくじを引いて足す。10 万回くり返し、合計の散らばりを見る */
    static void simulate() {
        Random random = new Random(1);
        double[] totals = new double[100_000];
        for (int i = 0; i < totals.length; i++) {
            for (Work w : WORKS) totals[i] += draw(w, random.nextDouble());
        }
        Arrays.sort(totals);
        int best = WORKS.stream().mapToInt(Work::best).sum();
        int likely = WORKS.stream().mapToInt(Work::likely).sum();
        int worst = WORKS.stream().mapToInt(Work::worst).sum();
        System.out.println("全部うまくいけば " + best + "、全部だめなら " + worst);
        System.out.println("「いちばんありそうな値」を足すと " + likely + "。収まる見込みは " + chance(totals, likely) + "%");
        for (int percent : new int[]{50, 80, 95}) {
            System.out.printf("%d%% の見込みで収まる: %.0f%n", percent, totals[totals.length * percent / 100]);
        }
    }

    /** 三角の形の分布。いちばんありそうな値の近くが、よく出る */
    static double draw(Work w, double u) {
        double width = w.worst() - w.best(), left = w.likely() - w.best(), right = w.worst() - w.likely();
        return u < left / width ? w.best() + Math.sqrt(u * width * left) : w.worst() - Math.sqrt((1 - u) * width * right);
    }
    // #endregion range

    static long chance(double[] sorted, double limit) {
        return Math.round(100.0 * Arrays.stream(sorted).filter(t -> t <= limit).count() / sorted.length);
    }
}
