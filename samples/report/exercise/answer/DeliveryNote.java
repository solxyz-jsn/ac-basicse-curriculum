package report;

import java.io.IOException;
import java.util.List;

public class DeliveryNote {
    static final int ROWS = 20;

    static void write(String file, String customer, List<String> names, List<Integer> amounts) throws IOException {
        try (var pdf = new Pdf()) {
            int pages = Math.max(1, (names.size() + ROWS - 1) / ROWS);       // 切り上げ。0 件でも 1 ページ
            String to = printable(pdf, customer) + " 御中";
            float size = 12;
            while (pdf.width(size, to) > 90 && size > 7) size -= 0.5f;
            int total = 0;
            for (int p = 0; p < pages; p++) {
                pdf.page();
                pdf.text(20, 30, size, to);
                pdf.right(190, 30, 10, "2026年12月26日");
                int row = 0;
                for (int i = p * ROWS; i < Math.min((p + 1) * ROWS, names.size()); i++, row++) {
                    pdf.text(22, 60 + row * 8, 10, printable(pdf, names.get(i)));
                    pdf.right(188, 60 + row * 8, 10, String.format("%,d", amounts.get(i)));
                    total += amounts.get(i);
                }
                if (p == pages - 1) {
                    pdf.text(22, 60 + row * 8, 10, "合計");
                    pdf.right(188, 60 + row * 8, 10, String.format("%,d", total));
                }
                pdf.right(190, 285, 9, (p + 1) + "/" + pages);
            }
            pdf.save(file);
        }
    }

    /** 出せない文字を 〓 にする。𠮷 のように char 2 つで 1 文字のものがあるので、codePoints で回す */
    static String printable(Pdf pdf, String s) throws IOException {
        var out = new StringBuilder();
        for (int cp : s.codePoints().toArray()) {
            String ch = Character.toString(cp);
            try {
                pdf.width(10, ch);
                out.append(ch);
            } catch (IllegalArgumentException e) {
                System.out.println("  出せない文字: " + ch + "(" + s + ")");
                out.append("〓");
            }
        }
        return out.toString();
    }
}
