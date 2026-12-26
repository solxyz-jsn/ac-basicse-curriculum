/** キャッシュを入れる前に、効き目と、止まったときの影響を計算する */
public class Main {
    static final double CACHE_MS = 1, DB_MS = 50;
    static final int DB_LIMIT = 400;   // DB が 1 秒に受けられる回数

    public static void main(String[] args) {
        System.out.println("== 当たる割合と、効き目(1 秒に 1,000 回の読み取り)");
        for (int hit : new int[]{0, 50, 90, 99}) effect(1000, hit);
        System.out.println("== もともと DB で足りているとき(1 秒に 20 回)");
        for (int hit : new int[]{0, 90}) effect(20, hit);
    }

    // #region effect
    static void effect(int perSecond, int hit) {
        double toDb = perSecond * (100 - hit) / 100.0;
        double average = CACHE_MS + DB_MS * (100 - hit) / 100;   // まずキャッシュを見て、なければ DB へ
        if (hit == 0) average = DB_MS;                            // キャッシュを使わない
        System.out.printf("当たり %2d%%: DB へ %4.0f 回 / 秒(%s)、平均 %4.1f ミリ秒。キャッシュが止まると、DB へ %d 回 / 秒(%s)%n",
                hit, toDb, toDb <= DB_LIMIT ? "足りる" : "あふれる", average, perSecond, perSecond <= DB_LIMIT ? "足りる" : "あふれる");
    }
    // #endregion effect
}
