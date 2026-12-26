import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        Path csv = Path.of("orders.csv");
        Files.writeString(csv, """
                商品コード,数量
                A001,3
                A002,abc
                A003
                A004,5
                """);

        ImportResult result = new OrderCsvImporter().importFile(csv);
        System.out.println("取込 " + result.lines().size() + " 件");
        result.errors().forEach(System.out::println);
        // 取込 2 件
        // 3 行目: 数量が数値ではありません: abc
        // 4 行目: 列数が 2 ではありません(1 列)
    }
}

record OrderLine(String productCode, int quantity) {}
record ImportResult(List<OrderLine> lines, List<String> errors) {}

/** 入力データの誤り。呼び出し元に「対処」を強制したいので検査例外にする */
class InvalidLineException extends Exception {
    InvalidLineException(String message) { super(message); }
    InvalidLineException(String message, Throwable cause) { super(message, cause); }
}

class OrderCsvImporter {
    /** ファイルが読めないのは呼び出し元では直せない異常なので、そのまま上に伝える */
    ImportResult importFile(Path path) throws IOException {
        List<OrderLine> lines = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path)) {  // 例外が起きても必ず close される
            reader.readLine();  // ヘッダ行を読み飛ばす
            String row;
            int lineNo = 1;
            while ((row = reader.readLine()) != null) {
                lineNo++;
                try {
                    lines.add(parse(row));
                } catch (InvalidLineException e) {
                    errors.add(lineNo + " 行目: " + e.getMessage());  // 1 行の誤りで全体を止めない
                }
            }
        }
        return new ImportResult(lines, errors);
    }

    static OrderLine parse(String row) throws InvalidLineException {
        String[] cols = row.split(",", -1);
        if (cols.length != 2) {
            throw new InvalidLineException("列数が 2 ではありません(" + cols.length + " 列)");
        }
        try {
            return new OrderLine(cols[0], Integer.parseInt(cols[1]));
        } catch (NumberFormatException e) {
            throw new InvalidLineException("数量が数値ではありません: " + cols[1], e);  // 元の例外を cause に渡す
        }
    }
}
