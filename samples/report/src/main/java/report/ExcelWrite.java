package report;

import java.io.FileOutputStream;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** 大きな Excel を書く:ExcelWrite 書き方 行数 */
public class ExcelWrite {
    public static void main(String[] args) throws Exception {
        int rows = Integer.parseInt(args[1]);
        // #region stream
        // XSSF は全部の行をメモリーに持つ。SXSSF は、100 行だけを持ち、残りはディスクへ出す
        try (Workbook book = args[0].equals("SXSSF") ? new SXSSFWorkbook(100) : new XSSFWorkbook();
             var out = new FileOutputStream("target/out/big.xlsx")) {
            var sheet = book.createSheet("明細");
            for (int r = 0; r < rows; r++) {
                var row = sheet.createRow(r);
                for (int c = 0; c < 10; c++) row.createCell(c).setCellValue("項目" + r + "-" + c);
            }
            book.write(out);
        }
        // #endregion stream
        System.out.println(args[0] + " " + rows + " 行: 書けた");
    }
}
