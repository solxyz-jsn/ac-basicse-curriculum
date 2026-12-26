import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** 課題管理表から、今日声をかけるべきものを拾い出す */
public class Main {
    public static void main(String[] args) throws IOException {
        LocalDate today = LocalDate.of(2026, 12, 8);
        System.out.println(today + " の確認");
        int open = 0;
        for (String line : Files.readAllLines(Path.of("issues.csv")).stream().skip(1).toList()) {
            String[] c = line.split(",", -1);
            if (c[4].equals("完了")) {
                continue;
            }
            open++;
            List<String> alerts = new ArrayList<>();
            if (c[2].isEmpty()) {
                alerts.add("担当がいない");
            }
            if (c[3].isEmpty()) {
                alerts.add("期限がない");
            } else if (LocalDate.parse(c[3]).isBefore(today)) {
                alerts.add("期限を " + ChronoUnit.DAYS.between(LocalDate.parse(c[3]), today) + " 日過ぎた");
            }
            long quiet = ChronoUnit.DAYS.between(LocalDate.parse(c[5]), today);
            if (quiet >= 7) {
                alerts.add(quiet + " 日間動きがない");
            }
            System.out.println(c[0] + " " + c[1] + ": " + (alerts.isEmpty() ? "予定どおり" : String.join("、", alerts)));
        }
        System.out.println("未完了 " + open + " 件");
    }
}
