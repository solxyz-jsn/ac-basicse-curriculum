import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** スレッドダンプを読み、「同じ場所で止まっているスレッド」をまとめて数える */
public class Main {
    static final String OUR_CODE = "Hang";  // 自分たちのパッケージ名。実際は com.example など
    static final Pattern NAME = Pattern.compile("^\"([^\"]+)\"");
    static final Pattern STATE = Pattern.compile("java\\.lang\\.Thread\\.State: (\\S+)");
    static final Pattern LOCK = Pattern.compile("- (locked|waiting to lock) <(\\w+)>");

    static class ThreadInfo {
        String name;
        String state = "?";
        String place = "(自分たちのコードではない)";
        String holds;
        String waits;
    }

    public static void main(String[] args) throws IOException {
        Path dump = Path.of(args.length > 0 ? args[0] : "hang.txt");
        List<ThreadInfo> threads = parse(Files.readAllLines(dump));

        System.out.println("== どこで、何本止まっているか");
        Map<String, List<String>> places = new TreeMap<>();
        for (ThreadInfo t : threads) {
            places.computeIfAbsent(t.state + " " + t.place, key -> new ArrayList<>()).add(t.name);
        }
        places.forEach((place, names) -> System.out.println(names.size() + " 本  " + place + "  " + names));

        System.out.println("== 誰が、誰を待たせているか");
        for (ThreadInfo owner : threads) {
            if (owner.holds == null) continue;
            List<String> waiting = threads.stream()
                    .filter(t -> owner.holds.equals(t.waits)).map(t -> t.name).toList();
            if (!waiting.isEmpty()) {
                System.out.println(owner.name + " の持つ鍵を " + waiting + " が待っている");
                System.out.println("  " + owner.name + " は今: " + owner.state + " " + owner.place);
            }
        }
    }

    static List<ThreadInfo> parse(List<String> lines) {
        List<ThreadInfo> threads = new ArrayList<>();
        ThreadInfo current = null;
        boolean placed = false;
        for (String line : lines) {
            Matcher name = NAME.matcher(line);
            if (name.find()) {
                current = new ThreadInfo();
                current.name = name.group(1);
                threads.add(current);
                placed = false;
                continue;
            }
            if (current == null) continue;
            Matcher state = STATE.matcher(line);
            if (state.find()) current.state = state.group(1);
            Matcher lock = LOCK.matcher(line);
            if (lock.find()) {
                if (lock.group(1).equals("locked")) current.holds = lock.group(2);
                else current.waits = lock.group(2);
            }
            // 上から見て、最初に出てくる自分たちのコードが、止まっている場所
            if (!placed && line.strip().startsWith("at " + OUR_CODE)) {
                current.place = line.strip().substring(3);
                placed = true;
            }
        }
        return threads;
    }
}
