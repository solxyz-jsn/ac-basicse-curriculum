import java.util.List;

/** 返品の処理。動いているが、保守しにくい */
public class Main {
    static class Return {
        String no; String type; int price; int days;
        Return(String no, String type, int price, int days) {
            this.no = no; this.type = type; this.price = price; this.days = days;
        }
    }

    static void process(List<Return> list) {
        int total = 0;
        for (Return r : list) {
            try {
                if (r.type.equals("通常")) {
                    if (r.days > 30) r.price = 0;
                } else if (r.type.equals("不良品")) {
                    // 全額
                } else if (r.type.equals("セール")) {
                    r.price = r.price / 2;
                } else {
                    throw new Exception("type");
                }
                bank(r.no, r.price);
                total += r.price;
                System.out.println(r.no + " " + r.price + " 円を返金");
            } catch (Exception e) {
                // TODO 後で考える
            }
        }
        System.out.println("合計 " + total + " 円");
    }

    /** 本物の返金の処理、のつもり。R3 だけ、銀行が断る */
    static void bank(String no, int amount) throws Exception {
        if (no.equals("R3")) throw new Exception("口座がありません");
    }

    public static void main(String[] args) {
        process(List.of(
                new Return("R1", "通常", 3000, 10),
                new Return("R2", "通常", 5000, 40),
                new Return("R3", "不良品", 8000, 5),
                new Return("R4", "セール", 2000, 3),
                new Return("R5", "福袋", 10000, 2)));
    }
}
