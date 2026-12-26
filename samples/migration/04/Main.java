import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** 切り戻しの判断の期限を逆算し、時刻ごとに、戻すと何が失われるかを計算する */
public class Main {
    static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("M/d HH:mm");
    static final LocalDateTime OPEN = LocalDateTime.of(2026, 9, 6, 9, 0);   // 業務を始める時刻

    // #region deadline
    /** 戻す作業の時間と余りを引いて、「この時刻までに決める」を求める */
    static LocalDateTime deadline(int restoreMinutes, int checkMinutes, int spareMinutes) {
        return OPEN.minusMinutes(restoreMinutes + checkMinutes + spareMinutes);
    }

    /** 開放した後に戻すと、新しいシステムに入った注文を、旧に入れ直すことになる */
    static String cost(LocalDateTime at, boolean reverseSync) {
        long minutes = Math.max(0, java.time.Duration.between(OPEN, at).toMinutes());
        long orders = minutes * 40 / 60;        // 1 時間に 40 件
        if (orders == 0) return "失うものなし";
        if (reverseSync) return orders + " 件は、旧へ書き戻し済み。差がないかを確かめる";
        return orders + " 件を手で入れ直す(1 件 4 分で " + orders * 4 / 60 + " 時間)";
    }
    // #endregion deadline

    public static void main(String[] args) {
        LocalDateTime limit = deadline(90, 30, 60);
        System.out.println("判断の期限: " + limit.format(CLOCK) + "(戻す 90 分 + 確認 30 分 + 余り 60 分)");
        List<LocalDateTime> times = List.of(limit, OPEN, OPEN.plusHours(3), OPEN.plusHours(8));
        for (boolean sync : List.of(false, true)) {
            System.out.println("== 旧への書き戻し" + (sync ? "あり" : "なし"));
            for (LocalDateTime at : times) System.out.println(at.format(CLOCK) + " に戻すと: " + cost(at, sync));
        }
    }
}
