package report;

import java.io.File;
import java.io.IOException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;

/** 封筒の窓に宛先が出る請求書を作り、はみ出しと、出せない文字を調べる */
public class Invoice {
    // #region fit
    /** 枠に入る大きさまで、文字を小さくする。小さくしすぎるなら、入らないと知らせる */
    static float fit(Pdf pdf, String s, double width, float size) throws IOException {
        while (pdf.width(size, s) > width) {
            size -= 0.5f;
            if (size < 7) throw new IllegalArgumentException("枠に入らない: " + s);
        }
        return size;
    }
    // #endregion fit

    public static void main(String[] args) throws Exception {
        try (var pdf = new Pdf()) {
            System.out.printf("A4 の高さ %.1f mm = %.1f ポイント。1 mm = %.3f ポイント%n", 297.0, Pdf.pt(297), Pdf.pt(1));
            System.out.println("# 宛先の枠(80 mm)に入るか。12 ポイントのとき");
            for (String s : new String[] {"青葉商事株式会社 御中", "一般社団法人 全国業務改善推進協議会 関東支部 御中"}) {
                System.out.printf("  %.1f mm %s → %.1f ポイントなら入る%n", pdf.width(12, s), s, fit(pdf, s, 80, 12));
            }
            System.out.println("# このフォントで出せる文字か");
            for (String s : new String[] {"髙橋", "﨑山", "𠮷田", "①㈱", "😀"}) {
                try {
                    pdf.width(12, s);
                    System.out.println("  " + s + " 出せる");
                } catch (IllegalArgumentException e) {
                    System.out.println("  " + s + " 出せない");
                }
            }

            // #region draw
            pdf.page();
            pdf.text(20, 30, 12, "青葉商事株式会社 御中");              // 封筒の窓の位置
            pdf.text(85, 60, 18, "請 求 書");
            pdf.line(20, 70, 190, 70);
            String[][] rows = {{"六角ねじ", "12,000"}, {"座金", "800"}, {"合計", "12,800"}};
            for (int i = 0; i < rows.length; i++) {
                pdf.text(22, 78 + i * 8, 11, rows[i][0]);
                pdf.right(188, 78 + i * 8, 11, rows[i][1]);              // 金額は、右端をそろえる
            }
            // #endregion draw
            pdf.save("target/out/invoice.pdf");
        }
        try (var doc = Loader.loadPDF(new File("target/out/invoice.pdf"))) {
            System.out.println("# できた PDF を読み直す");
            System.out.println("  " + doc.getNumberOfPages() + " ページ、文字 " + new PDFTextStripper().getText(doc).strip().replaceAll("\\s+", " "));
            for (var name : doc.getPage(0).getResources().getFontNames()) {
                var f = doc.getPage(0).getResources().getFont(name);
                System.out.println("  フォント " + f.getName().replaceFirst("^[A-Z]{6}\\+", "(一部だけ)") + "、埋め込み " + f.isEmbedded());
            }
        }
    }
}
