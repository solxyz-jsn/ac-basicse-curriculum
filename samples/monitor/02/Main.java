import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 3 台のサーバーのログを 1 つに集め、時刻をそろえて、要求の番号で絞る */
public class Main {
    record Line(OffsetDateTime time, String server, String level, String req, String msg) {}

    static final Pattern JSON = Pattern.compile("\"(\\w+)\":\"([^\"]*)\"");
    static final Pattern TEXT = Pattern.compile("(\\S+ \\S+) (\\w+) \\[(\\S+)] (.*)");
    static final ZoneId TOKYO = ZoneId.of("Asia/Tokyo");

    public static void main(String[] args) throws IOException {
        // 在庫サーバーのログには、時差が書いていない。UTC だと知っていないと読めない
        print("在庫サーバーの時刻を、日本時間だと思い込んだとき", collect(ZoneOffset.ofHours(9)), "r-101");
        print("UTC として読み、日本時間にそろえたとき", collect(ZoneOffset.UTC), "r-101");
    }

    static List<Line> collect(ZoneOffset stockOffset) throws IOException {
        List<Line> lines = new ArrayList<>();
        for (String server : List.of("ap1", "ap2")) {
            for (String text : Files.readAllLines(Path.of(server + ".log"))) lines.add(json(server, text));
        }
        for (String text : Files.readAllLines(Path.of("stock.log"))) {
            Matcher m = TEXT.matcher(text);
            if (!m.matches()) throw new IllegalArgumentException("読めない行: " + text);
            LocalDateTime time = LocalDateTime.parse(m.group(1), DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSS"));
            lines.add(new Line(time.atOffset(stockOffset), "stock", m.group(2), m.group(3), m.group(4)));
        }
        lines.sort(Comparator.comparing(line -> line.time().toInstant()));
        return lines;
    }

    static Line json(String server, String text) {
        var fields = new java.util.HashMap<String, String>();
        Matcher m = JSON.matcher(text);
        while (m.find()) fields.put(m.group(1), m.group(2));
        return new Line(OffsetDateTime.parse(fields.get("time")), server, fields.get("level"), fields.get("req"), fields.get("msg"));
    }

    static void print(String title, List<Line> lines, String req) {
        System.out.println("== " + title);
        DateTimeFormatter clock = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
        lines.stream().filter(line -> line.req().equals(req)).forEach(line -> System.out.println(
                line.time().atZoneSameInstant(TOKYO).format(clock) + " " + "%-5s %-5s ".formatted(line.server(), line.level()) + line.msg()));
    }
}
