import java.util.ArrayList;
import java.util.List;

/** 帳票ツールの考え方をまねる。様式(ひな形)とデータを分け、ページの切れ目をツールが決める */
public class Main {
    record Item(String name, int price, int qty) { int amount() { return price * qty; } }

    // #region template
    /** 様式。どこに何を出すかだけを書く。データの件数は知らない */
    static final String HEADER = "請 求 書   {customer} 御中                 {page} / {pages}";
    static final String TITLE = "  品名          単価   数量      金額";
    static final String DETAIL = "  {name}{price}{qty}{amount}";
    static final String CARRY = "  次のページへ                      {sum}";
    static final String TOTAL = "  合計                              {sum}";
    static final int ROWS = 5;        // 1 ページに入る明細の数
    // #endregion template

    // #region pages
    static int pages(int count, int rows) {
        return Math.max(1, (count + rows - 1) / rows);     // 0 件でも、1 ページは出す
    }

    static List<String> print(String customer, List<Item> items) {
        var out = new ArrayList<String>();
        int pages = pages(items.size(), ROWS), sum = 0;
        for (int p = 1; p <= pages; p++) {
            out.add(HEADER.replace("{customer}", customer).replace("{page}", "" + p).replace("{pages}", "" + pages));
            out.add(TITLE);                                 // 見出しは、毎ページ出す
            for (var i : items.subList((p - 1) * ROWS, Math.min(p * ROWS, items.size()))) {
                sum += i.amount();
                out.add(DETAIL.replace("{name}", pad(i.name(), 12)).replace("{price}", String.format("%,8d", i.price()))
                        .replace("{qty}", String.format("%,6d", i.qty())).replace("{amount}", String.format("%,10d", i.amount())));
            }
            out.add((p < pages ? CARRY : TOTAL).replace("{sum}", String.format("%,6d", sum)));
            out.add("-".repeat(46));
        }
        return out;
    }
    // #endregion pages

    /** 全角を 2、半角を 1 として、幅をそろえる */
    static String pad(String s, int width) {
        int w = s.chars().map(c -> c < 256 ? 1 : 2).sum();
        return s + " ".repeat(Math.max(0, width - w));
    }

    public static void main(String[] args) {
        System.out.println("# 明細の件数と、ページの数(1 ページ 5 件)");
        for (int n : new int[] {0, 1, 5, 6, 10, 11}) System.out.println("  " + n + " 件 → " + pages(n, ROWS) + " ページ");
        var items = new ArrayList<Item>();
        for (int i = 1; i <= 6; i++) items.add(new Item("商品" + i, 1000 * i, 2));
        System.out.println("# 6 件の請求書");
        print("青葉商事", items).forEach(System.out::println);
    }
}
