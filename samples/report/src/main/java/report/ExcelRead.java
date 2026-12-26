package report;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** 人が手で作った Excel を取り込むときに起きること */
public class ExcelRead {
    // #region bad
    /** 見たままを、文字にしたつもり */
    static String bad(Cell c) { return c == null ? "null" : c.toString(); }
    // #endregion bad

    // #region good
    /** 列ごとに、何が入っているはずかを決めて読む。違えば、行と列を付けて知らせる */
    static String code(Cell c) {
        if (c != null && c.getCellType() == CellType.STRING) return c.getStringCellValue().strip();
        throw new IllegalArgumentException(at(c) + ": 商品コードは文字で入れてください(先頭の 0 が消えています)");
    }
    static long number(Cell c) {
        if (c != null && c.getCellType() == CellType.NUMERIC && !DateUtil.isCellDateFormatted(c)) return Math.round(c.getNumericCellValue());
        throw new IllegalArgumentException(at(c) + ": 数で入れてください");
    }
    static LocalDate date(Cell c) {
        if (c != null && c.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(c)) return c.getLocalDateTimeCellValue().toLocalDate();
        throw new IllegalArgumentException(at(c) + ": 日付で入れてください");
    }
    static String at(Cell c) { return c == null ? "空の欄" : c.getAddress().toString(); }
    // #endregion good

    static void make(String file) throws Exception {
        try (var book = new XSSFWorkbook(); var out = new FileOutputStream(file)) {
            var sheet = book.createSheet("取込");
            var date = book.createCellStyle();
            date.setDataFormat(book.createDataFormat().getFormat("yyyy/m/d"));
            var row = sheet.createRow(0);
            row.createCell(0).setCellValue("00123");
            row.createCell(1).setCellValue(12000);
            row.createCell(2).setCellValue(LocalDate.of(2026, 12, 1));
            row.getCell(2).setCellStyle(date);
            row = sheet.createRow(1);
            row.createCell(0).setCellValue(123);                  // 00123 と打って、数に変わった
            row.createCell(1).setCellValue("8,000");              // 文字で入っている
            row.createCell(2).setCellValue("12月3日");
            row = sheet.createRow(2);
            row.createCell(0).setCellValue("00456");
            row.createCell(1).setCellFormula("B1*2");
            row.createCell(2).setCellValue(LocalDate.of(2026, 12, 5));
            row.getCell(2).setCellStyle(date);
            book.write(out);
        }
    }

    public static void main(String[] args) throws Exception {
        String file = "target/out/import.xlsx";
        make(file);
        try (var book = WorkbookFactory.create(new FileInputStream(file))) {
            var sheet = book.getSheetAt(0);
            System.out.println("# toString() で読む");
            for (var row : sheet) System.out.println("  " + bad(row.getCell(0)) + " | " + bad(row.getCell(1)) + " | " + bad(row.getCell(2)));
            System.out.println("# 列ごとに、型を決めて読む");
            for (var row : sheet) {
                for (var read : List.<java.util.function.Supplier<Object>>of(() -> code(row.getCell(0)), () -> number(row.getCell(1)), () -> date(row.getCell(2)))) {
                    try { System.out.println("  " + read.get()); } catch (IllegalArgumentException e) { System.out.println("  × " + e.getMessage()); }
                }
            }
            System.out.println("# 式の欄");
            var cell = sheet.getRow(2).getCell(1);
            System.out.println("  保存されている値 " + cell.getNumericCellValue() + "(まだ、だれも計算していない)");
            var value = book.getCreationHelper().createFormulaEvaluator().evaluate(cell);
            System.out.println("  計算させた値 " + new DataFormatter().formatRawCellContents(value.getNumberValue(), 0, "#,##0"));
        }
    }
}
