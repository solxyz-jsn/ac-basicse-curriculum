import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.TreeMap;
import jdk.jfr.Event;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.Recording;
import jdk.jfr.StackTrace;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;

/** 遅い一覧画面を JFR で記録し、どこで時間を使ったかを読み出す */
public class Main {
    /** 自分で決めた記録。画面の名前と件数を残せる */
    @Name("example.Screen")
    @Label("画面の処理")
    @StackTrace(false)
    static class ScreenEvent extends Event {
        @Label("画面") String name;
        @Label("件数") int rows;
    }

    static final Object printerLock = new Object();

    public static void main(String[] args) throws Exception {
        Path file = Files.createTempFile("order-list", ".jfr");
        try (Recording recording = new Recording()) {
            recording.enable("jdk.ThreadSleep").withThreshold(Duration.ofMillis(20)).withStackTrace();
            recording.enable("jdk.JavaMonitorEnter").withThreshold(Duration.ofMillis(20)).withStackTrace();
            recording.enable(ScreenEvent.class);
            recording.start();
            Thread batch = Thread.ofPlatform().name("batch").start(Main::printInvoices);
            Thread.sleep(10);  // バッチが先に鍵を取る(20 ミリ秒未満なので、記録には残らない)
            showOrderList();
            batch.join();
            recording.stop();
            recording.dump(file);
        }
        report(file);
        Files.delete(file);
    }

    static void showOrderList() {
        ScreenEvent event = new ScreenEvent();
        event.begin();
        for (int i = 0; i < 5; i++) findCustomer();  // 1 行ごとに、得意先を問い合わせている
        synchronized (printerLock) {                 // バッチが終わるのを待たされる
            event.name = "受注一覧";
            event.rows = 5;
        }
        event.commit();
    }

    /** DB への問い合わせのまね */
    static void findCustomer() { sleep(30); }

    /** 帳票の印刷。鍵を持ったまま、0.4 秒かかる */
    static void printInvoices() {
        synchronized (printerLock) { sleep(400); }
    }

    static void report(Path file) throws IOException {
        Map<String, long[]> byPlace = new TreeMap<>();  // 場所 → 回数、合計ミリ秒
        for (RecordedEvent event : RecordingFile.readAllEvents(file)) {
            if (event.getEventType().getName().equals("example.Screen")) {
                System.out.println("画面: " + event.getString("name") + " " + event.getInt("rows") + " 件");
                System.err.println("  " + event.getDuration().toMillis() + " ミリ秒");
                continue;
            }
            String place = event.getStackTrace().getFrames().stream()
                    .map(frame -> frame.getMethod())
                    .filter(method -> method.getType().getName().equals("Main") && !method.getName().equals("sleep"))
                    .map(method -> method.getName()).findFirst().orElse("?");
            String key = event.getEventType().getLabel() + " / " + event.getThread().getJavaName() + " / " + place;
            long[] total = byPlace.computeIfAbsent(key, k -> new long[2]);
            total[0]++;
            total[1] += event.getDuration().toMillis();
        }
        byPlace.forEach((place, total) -> {
            System.out.println(place + ": " + total[0] + " 回");
            System.err.println("  合計 " + total[1] + " ミリ秒");
        });
    }

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
