import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** CRUD 図を読み、作る機能のない表や、だれも読まない表を探す */
public class Main {
    public static void main(String[] args) throws Exception {
        List<String[]> rows = Files.readAllLines(Path.of("crud.csv")).stream().map(l -> l.split(",", -1)).toList();
        String[] tables = rows.getFirst();
        // #region check
        for (int col = 1; col < tables.length; col++) {
            StringBuilder all = new StringBuilder();
            for (String[] row : rows.subList(1, rows.size())) {
                all.append(row[col]);
            }
            String missing = "";
            for (String op : List.of("C", "R", "U", "D")) {
                missing += all.indexOf(op) < 0 ? op : "";
            }
            System.out.println(tables[col] + " にないもの: " + (missing.isEmpty() ? "なし" : missing));
        }
        // #endregion check
    }
}
