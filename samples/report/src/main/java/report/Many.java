package report;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** 請求書を何枚も作る:Many 作り方 枚数。1 つの PDF か、分けるか */
public class Many {
    static void draw(Pdf pdf, int no) throws Exception {
        pdf.page();
        pdf.text(20, 30, 12, "顧客" + no + " 御中");
        for (int i = 0; i < 30; i++) {
            pdf.text(22, 60 + i * 7, 10, "商品" + i);
            pdf.right(188, 60 + i * 7, 10, String.format("%,d", (no * 31 + i) * 10));
        }
    }

    public static void main(String[] args) throws Exception {
        int count = Integer.parseInt(args[1]), per = args[0].equals("一つに") ? count : 200;
        List<File> files = new ArrayList<>();
        // #region split
        for (int from = 1; from <= count; from += per) {
            var file = new File("target/out/invoice-" + from + ".pdf");
            try (var pdf = new Pdf()) {                                  // 区切りごとに、メモリーを手放す
                for (int no = from; no < Math.min(from + per, count + 1); no++) draw(pdf, no);
                pdf.save(file.getPath());
            }
            files.add(file);
        }
        // #endregion split
        System.out.println(args[0] + " " + count + " 枚: " + files.size() + " 個のファイルにできた");
        files.forEach(File::delete);
    }
}
