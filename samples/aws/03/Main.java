import java.util.function.IntPredicate;

/** 使っていない検証環境で、どれだけの時間が課金の対象になるかを数える(金額ではなく、時間) */
public class Main {
    // #region count
    /** 14 日 × 24 時間のうち、動いている時間を数える */
    static int hours(IntPredicate running) {
        int n = 0;
        for (int h = 0; h < 14 * 24; h++) if (running.test(h)) n++;
        return n;
    }
    // #endregion count

    static void show(String name, IntPredicate running) {
        int h = hours(running);
        System.out.println("  " + name + ": " + h + " 時間(" + Math.round(h * 100.0 / (14 * 24)) + "%)");
    }

    public static void main(String[] args) {
        System.out.println("# 1 2 週間(336 時間)のうち、動いている時間");
        show("動かしっぱなし", h -> true);
        // 月曜の 0 時から始まるとして、平日の 9 時から 19 時
        show("平日の 9 時から 19 時だけ", h -> h / 24 % 7 < 5 && h % 24 >= 9 && h % 24 < 19);

        System.out.println("# 2 2 週間使わないので、初日の 0 時に全部「停止」した");
        show("EC2 の利用料", h -> false);
        show("EC2 のディスク(EBS)", h -> true);
        // #region rds
        // RDS は、続けて 7 日止まっていると、自動で起動する
        show("RDS の利用料", h -> h >= 7 * 24);
        // #endregion rds
        show("RDS のディスク", h -> true);
        show("NAT ゲートウェイ(停止はない。消すまで続く)", h -> true);
        show("ALB(停止はない。消すまで続く)", h -> true);
    }
}
