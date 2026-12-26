import java.util.List;
import java.util.Map;

/** Strategy、Template Method、Factory */
public class Main {
    record Parcel(int weightKg, boolean remote) {}

    // #region before
    /** 会社が増えるたびに、このメソッドを直す。直すたびに、前からある会社も試し直す */
    static int feeBefore(String company, Parcel p) {
        if (company.equals("A")) {
            return 800 + p.weightKg() * 50;
        } else if (company.equals("B")) {
            return p.remote() ? 1_500 : 900;
        }
        throw new IllegalArgumentException("知らない会社: " + company);
    }
    // #endregion before

    // #region strategy
    /** 計算の仕方を、入れ替えられる部品にする */
    interface ShippingFee { int of(Parcel p); }

    static class ByWeight implements ShippingFee {
        public int of(Parcel p) { return 800 + p.weightKg() * 50; }
    }

    static class ByArea implements ShippingFee {
        public int of(Parcel p) { return p.remote() ? 1_500 : 900; }
    }
    // #endregion strategy

    // #region factory
    /** どの部品を使うかを、1 か所で決める。会社が増えたら、部品を 1 つ作り、ここに 1 行足す */
    static class ShippingFees {
        private static final Map<String, ShippingFee> BY_COMPANY = Map.of(
                "A", new ByWeight(),
                "B", new ByArea(),
                "C", p -> 1_000);

        static ShippingFee forCompany(String company) {
            ShippingFee fee = BY_COMPANY.get(company);
            if (fee == null) throw new IllegalArgumentException("知らない会社: " + company);
            return fee;
        }
    }
    // #endregion factory

    // #region template
    /** 順番は親が決め、違う所だけを子が書く */
    abstract static class Report {
        final String create(List<String> rows) {
            var text = new StringBuilder(title()).append('\n');
            for (String row : rows) text.append(line(row)).append('\n');
            return text.append("件数 ").append(rows.size()).toString();
        }

        abstract String title();
        abstract String line(String row);
    }

    static class OrderReport extends Report {
        String title() { return "受注一覧"; }
        String line(String row) { return "・" + row; }
    }
    // #endregion template

    // #region lambda
    /** 違う所が少ないなら、継承しなくても、関数を渡せば足りる */
    static String create(String title, List<String> rows, java.util.function.UnaryOperator<String> line) {
        return title + "\n" + String.join("\n", rows.stream().map(line).toList()) + "\n件数 " + rows.size();
    }
    // #endregion lambda

    public static void main(String[] args) {
        var parcel = new Parcel(4, true);
        System.out.println("# 送料(4 kg、離島)");
        System.out.println("分ける前 A: " + feeBefore("A", parcel) + " 円、B: " + feeBefore("B", parcel) + " 円");
        for (String c : List.of("A", "B", "C")) {
            System.out.println(c + ": " + ShippingFees.forCompany(c).of(parcel) + " 円");
        }
        try {
            ShippingFees.forCompany("Z");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        var rows = List.of("A001 青葉商事", "A002 みなと工業");
        System.out.println("# 帳票");
        System.out.println(new OrderReport().create(rows));
        System.out.println("継承しない形と同じか: "
                + create("受注一覧", rows, r -> "・" + r).equals(new OrderReport().create(rows)));
    }
}
