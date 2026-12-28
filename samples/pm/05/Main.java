import java.util.List;

/** 見積もりより多くかかったとき、だれが負担するかを、契約と変更の扱いごとに計算する。単位は人日 */
public class Main {
    // #region changes
    record Change(String id, String what, int effort, int delay) {}

    static final int ESTIMATE = 400;   // 契約のときの見積もり
    static final int OVERRUN = 60;     // 見積もりが甘かった分(変更ではない)
    static final List<Change> CHANGES = List.of(
            new Change("C-01", "一覧に「担当者」の列を足す", 2, 0),
            new Change("C-02", "CSV の文字コードを選べるようにする", 3, 0),
            new Change("C-03", "承認を 1 段階から 2 段階にする", 18, 5),
            new Change("C-04", "取引先コードを 6 桁から 8 桁にする", 12, 3),
            new Change("C-05", "ボタンの色を変える", 1, 0));
    // #endregion changes

    public static void main(String[] args) {
        int extra = CHANGES.stream().mapToInt(Change::effort).sum();
        int delay = CHANGES.stream().mapToInt(Change::delay).sum();
        for (Change c : CHANGES) {
            System.out.println(c.id() + " " + c.what() + ": " + c.effort() + " 人日、納期 +" + c.delay() + " 日");
        }
        System.out.println("5 件の合計 " + extra + " 人日、納期 +" + delay + " 日(見積もりの " + extra * 100 / ESTIMATE + "%)");

        System.out.println("== だれが負担するか");
        int actual = ESTIMATE + OVERRUN + extra;
        show("請負。変更を、記録せずに受けた", ESTIMATE, actual);
        show("請負。変更を、合意してから受けた", ESTIMATE + extra, actual);
        show("準委任(働いた時間で支払う)", actual, actual);
    }

    static void show(String name, int paid, int actual) {
        System.out.println(name + ": かかった " + actual + "、支払われる " + paid + "、受けた会社の負担 " + (actual - paid)
                + "、顧客の支払いの増え方 " + (paid - ESTIMATE));
    }
}
