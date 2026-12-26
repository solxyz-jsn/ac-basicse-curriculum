package report;

import java.io.IOException;
import java.util.List;

public class DeliveryNote {
    static final int ROWS = 20;

    static void write(String file, String customer, List<String> names, List<Integer> amounts) throws IOException {
        try (var pdf = new Pdf()) {
            int pages = names.size() / ROWS + 1;
            int total = 0;
            for (int p = 0; p < pages; p++) {
                pdf.page();
                if (p == 0) pdf.text(20, 30, 12, customer + " 御中");
                pdf.right(190, 30, 10, "2026年12月26日");
                int row = 0;
                for (int i = p * ROWS; i < Math.min((p + 1) * ROWS, names.size()); i++, row++) {
                    pdf.text(22, 60 + row * 8, 10, names.get(i));
                    pdf.text(170, 60 + row * 8, 10, String.format("%,d", amounts.get(i)));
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
}
