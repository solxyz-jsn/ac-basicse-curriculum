package report;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

/** できた PDF から、文字と位置(ミリ)を取り出して、設計書と比べる */
public class Check {
    record Text(int page, double left, double right, double y, String s) {}

    static List<Text> read(String file) throws Exception {
        var out = new ArrayList<Text>();
        try (var doc = Loader.loadPDF(new File(file))) {
            var s = new PDFTextStripper() {
                @Override protected void writeString(String text, List<TextPosition> ps) {
                    int from = 0;
                    for (int i = 1; i <= ps.size(); i++) {          // 離れた文字は、別のまとまりにする
                        if (i < ps.size() && ps.get(i).getX() - ps.get(i - 1).getX() - ps.get(i - 1).getWidth() < 8) continue;
                        var a = ps.get(from);
                        var b = ps.get(i - 1);
                        var sb = new StringBuilder();
                        ps.subList(from, i).forEach(p -> sb.append(p.getUnicode()));
                        double mm = 25.4 / 72;
                        out.add(new Text(getCurrentPageNo(), a.getX() * mm, (b.getX() + b.getWidth()) * mm, a.getY() * mm, sb.toString().strip()));
                        from = i;
                    }
                }
            };
            s.setSortByPosition(true);
            s.getText(doc);
        }
        return out;
    }

    static List<Text> make(String name, String customer, int rows) {
        String file = "target/out/note-" + name + ".pdf";
        try {
            DeliveryNote.write(file, customer, IntStream.rangeClosed(1, rows).mapToObj(i -> "商品" + i).toList(),
                    IntStream.rangeClosed(1, rows).mapToObj(i -> i * i * 100).toList());
            return read(file);
        } catch (Exception e) {
            return List.of();
        }
    }
    static boolean near(double a, double b) { return Math.abs(a - b) < 0.6; }
    static void ok(boolean b, String s) { System.out.println((b ? "○ " : "× ") + s); }
    static int pages(List<Text> t) { return t.stream().mapToInt(Text::page).max().orElse(0); }

    public static void main(String[] args) {
        var wide = make("long", "一般社団法人 全国業務改善推進協議会 関東支部 物流部会", 3);
        ok(wide.stream().anyMatch(t -> t.s().endsWith("御中") && near(t.left(), 20) && t.right() <= 110.6), "長い宛先が、幅 90 に入っている");
        var many = make("many", "青葉商事", 25);
        ok(many.stream().filter(t -> t.s().matches("[0-9,]+") ).allMatch(t -> near(t.right(), 188)) && !many.isEmpty(), "金額の右端が 188 でそろっている");
        ok(pages(make("20", "青葉商事", 20)) == 1 && pages(many) == 2 && pages(make("0", "青葉商事", 0)) == 1, "0 件と 20 件は 1 ページ、25 件は 2 ページ");
        ok(many.stream().filter(t -> t.s().equals("青葉商事 御中") && near(t.y(), 30)).count() == 2, "2 ページとも、宛先がある");
        ok(many.stream().anyMatch(t -> t.page() == 2 && t.s().equals("552,500") && near(t.y(), 100)), "合計が、最後のページの、最後の明細の次にある");
        ok(make("yoshi", "𠮷田商店", 1).stream().anyMatch(t -> t.s().equals("〓田商店 御中")), "出せない文字を 〓 にして、続けられる");
    }
}
